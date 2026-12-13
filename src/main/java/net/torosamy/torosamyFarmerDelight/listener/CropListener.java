package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Stage;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import net.torosamy.torosamyFarmerDelight.utils.ProtectionUtil;
import net.torosamy.torosamyCore.utils.MessageUtil;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;


public class CropListener implements Listener {
    @EventHandler(ignoreCancelled = true)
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

        String cropName = CustomItemType.SEED.getTag(itemInHand);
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

        if (hasCropAt(cropBlock)) return;

        if (!ProtectionUtil.canBuild(event.getPlayer(), cropBlock.getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        Location spawnLoc = cropBlock.getLocation().add(0.5, 0.0, 0.5);

        ItemDisplay display = TorosamyCropAPI.spawnCropDisplay(spawnLoc, crop.getStartStage().getItemStack(), cropName);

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
        Set<UUID> referencedDisplays = new HashSet<>();

        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof Interaction interaction)) continue;
            if (!interaction.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING)) continue;

            if (interaction.getLocation().getBlock().getRelative(BlockFace.DOWN).getType() != Material.FARMLAND) {
                removeCrop(interaction);
                continue;
            }

            TorosamyCropAPI.tryNaturalGrowth(interaction);

            // 生长过程中可能重建模型并写入新的 UUID，因此要在处理后重新读取
            if (!interaction.isValid()) continue;

            String uuid = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING);
            if (uuid != null) {
                try {
                    referencedDisplays.add(UUID.fromString(uuid));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        // 清理没有对应农作物实体的模型，避免区块反复加载后堆积孤儿实体
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof ItemDisplay display)) continue;
            if (!display.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING)) continue;
            if (referencedDisplays.contains(display.getUniqueId())) continue;

            display.remove();
        }
    }

    @EventHandler(ignoreCancelled = true)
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

        if (stageIndex < 0 || stageIndex > crop.getMaxStageIndex()) {
            return;
        }

        Stage stage = crop.getStageByIndex(stageIndex);
        if (stage == null) {
            return;
        }

        if (!ProtectionUtil.canBuild(event.getPlayer(), interaction.getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        ItemStack itemInHand = event.getPlayer().getInventory().getItem(event.getHand());

        Location cropModelLocation = interaction.getLocation();

        // 催熟
        if (itemInHand.getType() == Material.BONE_MEAL && !crop.isEndStage(stage)) {
            if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
                itemInHand.setAmount(itemInHand.getAmount() - 1);
            }

            int newStageIndex = stageIndex + 1;

            TorosamyCropAPI.changeCropDisplayModel(crop, newStageIndex, interaction);

            Stage newStage = crop.getStageByIndex(newStageIndex);

            if (crop.isEndStage(newStage)) {
                TorosamyCropAPI.clearNextGrowTime(interaction);
            } else {
                TorosamyCropAPI.updateNextGrowTime(interaction, newStage);
            }

            Location loc = cropModelLocation.clone().add(0.0, 0.5, 0.0);
            cropModelLocation.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 15, 0.4, 0.4, 0.4);
            cropModelLocation.getWorld().playSound(loc, Sound.ITEM_BONE_MEAL_USE, 1.0f, 1.0f);
            cropModelLocation.getWorld().playSound(loc, Sound.BLOCK_CROP_BREAK, 1.0f, 1.5f);

            event.setCancelled(true);
            return;
        }


        // 收获
        int reGrowthStageIndex = stage.reGrowthStageIndex();
        if (reGrowthStageIndex == -1 || reGrowthStageIndex > crop.getMaxStageIndex()) {
            return;
        }

        if (reGrowthStageIndex > crop.getMaxStageIndex()) {
            return;
        }

        Stage reGrowthStage = crop.getStageByIndex(reGrowthStageIndex);

        TorosamyCropAPI.changeCropDisplayModel(crop, reGrowthStageIndex, interaction);
        TorosamyCropAPI.updateNextGrowTime(interaction, reGrowthStage);

        TorosamyCropAPI.dropSeed(cropModelLocation, crop, stage.getOnceSeedDropAmount());
        TorosamyCropAPI.dropFruit(cropModelLocation, crop, stage.getOnceFruitDropAmount());

        cropModelLocation.getWorld().playSound(cropModelLocation, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);

        event.setCancelled(true);
    }

    // 左键挖掘逻辑
    @EventHandler(ignoreCancelled = true)
    public void onHitCropEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Interaction interaction)) return;

        if (!(event.getDamager() instanceof Player player)) return;

        Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
        if (stageIndex == null) return;

        if (!ProtectionUtil.canBuild(player, interaction.getLocation())) {
            event.setCancelled(true);
            player.sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
        if (cropName == null) return;

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) return;

        if (stageIndex < 0 || stageIndex > crop.getMaxStageIndex()) return;

        Stage stage = crop.getStageByIndex(stageIndex);
        if (stage == null)  return;

        TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());
        Location location = interaction.getLocation();

        TorosamyCropAPI.dropSeed(location, crop, stage.getOnceSeedDropAmount());
        TorosamyCropAPI.dropFruit(location, crop, stage.getOnceFruitDropAmount());

        location.getWorld().playSound(location, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);

        event.setCancelled(true);
    }


    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBreakFarmland(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.FARMLAND) return;

        Location cropLoc = block.getRelative(BlockFace.UP).getLocation().add(0.5, 0.5, 0.5);

        for (Interaction interaction : getCropsAt(block.getRelative(BlockFace.UP))) {
            String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
            if (cropName == null) continue;

            Crop crop = TorosamyCropAPI.getCrop(cropName);
            if (crop == null) continue;

            Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
            if (stageIndex == null || stageIndex < 0 || stageIndex > crop.getMaxStageIndex()) continue;

            Stage stage = crop.getStageByIndex(stageIndex);

            TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());

            TorosamyCropAPI.dropSeed(cropLoc, crop, stage.getOnceSeedDropAmount());
            TorosamyCropAPI.dropFruit(cropLoc, crop, stage.getOnceFruitDropAmount());

            cropLoc.getWorld().playSound(cropLoc, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.2f);
        }
    }


    // 耕地干涸成泥土时，移除上面的农作物
    @EventHandler(ignoreCancelled = true)
    public void onFarmlandDry(BlockFadeEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.FARMLAND) return;
        if (event.getNewState().getType() != Material.DIRT) return;

        removeCropsAt(block.getRelative(BlockFace.UP));
    }


    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        removeCropsAboveExplodedFarmland(event.blockList());
    }


    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        removeCropsAboveExplodedFarmland(event.blockList());
    }


    @EventHandler(ignoreCancelled = true)
    public void onFarmlandTrample(EntityChangeBlockEvent event) {
        if (event.getBlock().getType() != Material.FARMLAND) return;
        if (event.getTo() == Material.FARMLAND) return;

        removeCropsAt(event.getBlock().getRelative(BlockFace.UP));
    }


    @EventHandler(ignoreCancelled = true)
    public void onLiquidFlow(BlockFromToEvent event) {
        if (!event.getToBlock().getType().isAir()) return;

        removeCropsAt(event.getToBlock());
    }


    @EventHandler(ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        handlePistonMove(event.getBlocks(), event.getDirection());
    }


    @EventHandler(ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        // 缩回时方块朝活塞方向移动，与 getDirection() 相反
        handlePistonMove(event.getBlocks(), event.getDirection().getOppositeFace());
    }


    private void removeCropsAboveExplodedFarmland(List<Block> blocks) {
        for (Block block : blocks) {
            if (block.getType() == Material.FARMLAND) {
                removeCropsAt(block.getRelative(BlockFace.UP));
            }
        }
    }


    private void handlePistonMove(List<Block> movedBlocks, BlockFace moveDirection) {
        for (Block block : movedBlocks) {
            if (block.getType() == Material.FARMLAND) {
                removeCropsAt(block.getRelative(BlockFace.UP));
            }

            Block destination = block.getRelative(moveDirection);
            if (destination.getType().isAir()) {
                removeCropsAt(destination);
            }
        }
    }


    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (hasCropAt(event.getBlock())) {
            event.setCancelled(true);
        }
    }

    private boolean hasCropAt(Block block) {
        return !getCropsAt(block).isEmpty();
    }

    private Collection<Interaction> getCropsAt(Block block) {
        Location center = block.getLocation().add(0.5, 0.5, 0.5);

        List<Interaction> crops = new ArrayList<>();

        for (Entity entity : block.getWorld().getNearbyEntities(center, 0.4, 0.4, 0.4,
                entity -> entity instanceof Interaction interaction
                        && interaction.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING))) {
            crops.add((Interaction) entity);
        }

        return crops;
    }


    private void removeCropsAt(Block block) {
        for (Interaction interaction : getCropsAt(block)) {
            removeCrop(interaction);
        }
    }


    private void removeCrop(Interaction interaction) {
        Stage stage = getCropStage(interaction);
        if (stage != null) {
            TorosamyCropAPI.breakCrop(interaction, stage.getItemStack());
            return;
        }

        String uuid = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING);
        if (uuid != null) {
            try {
                Entity display = interaction.getWorld().getEntity(UUID.fromString(uuid));
                if (display != null) display.remove();
            } catch (IllegalArgumentException ignored) {
            }
        }

        interaction.remove();
    }


    private Stage getCropStage(Interaction interaction) {
        String cropName = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
        if (cropName == null) return null;

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) return null;

        Integer stageIndex = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
        if (stageIndex == null || stageIndex < 0 || stageIndex > crop.getMaxStageIndex()) return null;

        return crop.getStageByIndex(stageIndex);
    }
}