package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Stage;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collection;


public class CropListener implements Listener {
    @EventHandler
    public void onPlantCrop(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack itemInHand = event.getItem();
        if (itemInHand == null) {
            return;
        }

        if (!itemInHand.hasItemMeta() || !itemInHand.getItemMeta().hasCustomModelData()) {
            return;
        }

        String cropName = TorosamyCropAPI.getCropNameBySeedNBT(itemInHand);
        if (cropName == null) {
            return;
        }

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();

        if (clickedBlock == null) {
            return;
        }

        if (clickedBlock.getType() != Material.FARMLAND || event.getBlockFace() != BlockFace.UP) return;

        Block cropBlock = clickedBlock.getRelative(BlockFace.UP);

        if (!cropBlock.getType().isAir()) return;

        Location spawnLoc = cropBlock.getLocation().add(0.5, 0.0, 0.5);

        ItemDisplay display = cropBlock.getWorld().spawn(spawnLoc, ItemDisplay.class, entity -> {
            entity.setItemStack(crop.getStartStage().getItemStack());
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
        });

        cropBlock.getWorld().spawn(spawnLoc, Interaction.class, interaction -> {
            interaction.setInteractionWidth(0.8f);
            interaction.setInteractionHeight(1.0f);
            interaction.setResponsive(true);

            PersistentDataContainer pdc = interaction.getPersistentDataContainer();
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING, cropName);
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER, 0);
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING, display.getUniqueId().toString());
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG, System.currentTimeMillis() + crop.getStartStage().getGrowTime() * 1000L);
        });


        cropBlock.getWorld().playSound(cropBlock.getLocation(), Sound.ITEM_CROP_PLANT, 1.0f, 1.0f);

        event.setCancelled(true);

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            itemInHand.setAmount(itemInHand.getAmount() - 1);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (entity instanceof Interaction && entity.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING)) {
                TorosamyCropAPI.tryNaturalGrowth((Interaction) entity);
            }
        }
    }

    @EventHandler
    public void onInteractCropEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        if (!(event.getRightClicked() instanceof Interaction interaction)) return;

//        tryNaturalGrowth(interaction);

        PersistentDataContainer pdc = interaction.getPersistentDataContainer();
        String cropName = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);

        if (cropName == null) return;

        Integer stageIndex = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);

        if (stageIndex == null) return;

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            return;
        }

        Stage stage = crop.getStageByIndex(stageIndex);
        if (stage == null) {
            return;
        }

        ItemStack itemInHand = event.getPlayer().getInventory().getItem(event.getHand());

        Location cropModelLocation = interaction.getLocation();

        // 催熟
        if (itemInHand != null && itemInHand.getType() == Material.BONE_MEAL && !crop.isEndStage(stage)) {
            if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
                itemInHand.setAmount(itemInHand.getAmount() - 1);
            }

            TorosamyCropAPI.changeCropDisplayModel(crop, stageIndex + 1, interaction);
            TorosamyCropAPI.updateNextGrowTime(interaction, crop.getStageByIndex(stageIndex + 1));

            Location loc = cropModelLocation.clone().add(0.0, 0.5, 0.0);
            cropModelLocation.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 15, 0.4, 0.4, 0.4);
            cropModelLocation.getWorld().playSound(loc, Sound.ITEM_BONE_MEAL_USE, 1.0f, 1.0f);
            cropModelLocation.getWorld().playSound(loc, Sound.BLOCK_CROP_BREAK, 1.0f, 1.5f);

            event.setCancelled(true);
            return;
        }


        // 收获
        Integer reGrowthStageIndex = stage.reGrowthStageIndex();
        if (reGrowthStageIndex == -1 || reGrowthStageIndex > crop.getMaxStageIndex()) {
            return;
        }

        Stage reGrowthStage = crop.getStageByIndex(reGrowthStageIndex);

        TorosamyCropAPI.changeCropDisplayModel(crop, reGrowthStageIndex, interaction);
        TorosamyCropAPI.updateNextGrowTime(interaction, reGrowthStage);

        TorosamyCropAPI.dropSeed(cropModelLocation, crop, stage.getOnceSeedDropAmount());
        TorosamyCropAPI.dropFruit(cropModelLocation, crop, stage.getOnceFruitDropAmount());

        cropModelLocation.getWorld().playSound(cropModelLocation, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);
    }

    // 左键挖掘逻辑
    @EventHandler
    public void onHitCropEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Interaction interaction)) return;

        if (!(event.getDamager() instanceof Player)) return;

        Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
        if (stageIndex == null) return;

        String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
        if (cropName == null) return;

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) return;

        Stage stage = crop.getStageByIndex(stageIndex);
        if (stage == null)  return;

        TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());
        Location location = interaction.getLocation();

        TorosamyCropAPI.dropSeed(location, crop, stage.getOnceSeedDropAmount());
        TorosamyCropAPI.dropFruit(location, crop, stage.getOnceFruitDropAmount());

        location.getWorld().playSound(location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);

        event.setCancelled(true);
    }


    @EventHandler
    public void onBreakFarmland(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.FARMLAND) return;

        Location cropLoc = block.getRelative(BlockFace.UP).getLocation().add(0.5, 0.5, 0.5);
        Collection<Entity> nearbyCrops = block.getWorld().getNearbyEntities(cropLoc, 0.4, 0.4, 0.4, entity -> entity instanceof Interaction);

        for (Entity entity : nearbyCrops) {
            Interaction interaction = (Interaction) entity;

            String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
            if (cropName == null) continue;

            Crop crop = TorosamyCropAPI.getCrop(cropName);
            if (crop == null) continue;

            Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
            if (stageIndex == null) return;

            Stage stage = crop.getStageByIndex(stageIndex);
            if (stage == null) return;

            TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());

            TorosamyCropAPI.dropSeed(cropLoc, crop, stage.getOnceSeedDropAmount());
            TorosamyCropAPI.dropFruit(cropLoc, crop, stage.getOnceFruitDropAmount());

            cropLoc.getWorld().playSound(cropLoc, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);
        }
    }


    // 耕地干涸成泥土时，移除上面的农作物
    @EventHandler
    public void onFarmlandDry(BlockFadeEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.FARMLAND) return;

        if (event.getNewState().getType() != Material.DIRT) return;

        Location cropLoc = block.getRelative(BlockFace.UP).getLocation().add(0.5, 0.5, 0.5);
        Collection<Entity> nearbyCrops = block.getWorld().getNearbyEntities(cropLoc, 0.4, 0.4, 0.4, entity -> entity instanceof Interaction);

        for (Entity entity : nearbyCrops) {
            Interaction interaction = (Interaction) entity;

            String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
            if (cropName == null) continue;

            Crop crop = TorosamyCropAPI.getCrop(cropName);
            if (crop == null) continue;

            Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
            if (stageIndex == null) continue;

            Stage stage = crop.getStageByIndex(stageIndex);
            if (stage == null) continue;

            TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());
        }
    }


    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Location blockLoc = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
        Collection<Entity> nearbyCrops = event.getBlock().getWorld().getNearbyEntities(blockLoc, 0.4, 0.4, 0.4, entity -> entity instanceof Interaction);

        for (Entity entity : nearbyCrops) {
            if (entity.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING)) {
                event.setCancelled(true);
                return;
            }
        }
    }
}