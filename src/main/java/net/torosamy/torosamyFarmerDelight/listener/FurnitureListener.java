package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import net.torosamy.torosamyFarmerDelight.utils.ProtectionUtil;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

// 家具摆放与交互。家具本体是不可见的 ItemFrame，不占方块、不做结构校验
public class FurnitureListener implements Listener {
    private static final double DEFAULT_REMOVE_RANGE = 4.5;

    private static final double DEFAULT_REMOVE_RAY_SIZE = 0.25;

    @EventHandler(ignoreCancelled = true)
    public void onPlaceFurniture(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        ItemStack itemInHand = event.getItem();
        if (itemInHand == null) return;

        String furnitureKey = CustomItemType.FURNITURE.getTag(itemInHand);
        if (furnitureKey == null) return;

        Furniture furniture = TorosamyFurnitureAPI.getFurniture(furnitureKey);
        if (furniture == null) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;

        if (!clickedBlock.getType().isSolid()) return;

        BlockFace face = event.getBlockFace();
        Block targetBlock = clickedBlock.getRelative(face);

        if (!targetBlock.getType().isAir()) return;

        if (hasFurnitureAt(targetBlock)) return;

        int maxPerChunk = ConfigUtil.mainConfig.furnitureMaxPerChunk;

        if (maxPerChunk > 0 && countFurnitureInChunk(targetBlock) >= maxPerChunk) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(MessageUtil.component(
                    ConfigUtil.langConfig.furnitureLimit.replace("%limit%", String.valueOf(maxPerChunk))));
            return;
        }

        if (!ProtectionUtil.canBuild(event.getPlayer(), targetBlock.getLocation())) {
            event.getPlayer().sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            event.setCancelled(true);
            return;
        }

        Location spawnLoc = targetBlock.getLocation().add(0.5, 0.5, 0.5);

        targetBlock.getWorld().spawn(spawnLoc, ItemFrame.class, frame -> {
            frame.setFacingDirection(face, true);
            frame.setItem(furniture.getItemStack());
            frame.setVisible(false);
            frame.setFixed(true);
            frame.getPersistentDataContainer().set(TorosamyFurnitureAPI.TOROSAMY_FURNITURE_ENTITY,
                    PersistentDataType.STRING, furnitureKey);
        });

        targetBlock.getWorld().playSound(spawnLoc, Sound.BLOCK_WOOD_PLACE, 1.0f, 1.0f);

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            itemInHand.setAmount(itemInHand.getAmount() - 1);
        }

        event.setCancelled(true);
    }

    // 右键交互：执行家具 interaction.rightClick 配置的命令
    @EventHandler(ignoreCancelled = true)
    public void onInteractFurniture(PlayerInteractEntityEvent event) {
        if (!isEnabled(ConfigUtil.mainConfig.furnitureRightClickInteract)) return;

        if (event.getHand() != EquipmentSlot.HAND) return;

        if (!(event.getRightClicked() instanceof ItemFrame frame)) return;

        String furnitureKey = getFurnitureKey(frame);
        if (furnitureKey == null) return;

        event.setCancelled(true);

        Furniture furniture = TorosamyFurnitureAPI.getFurniture(furnitureKey);
        if (furniture == null) return;

        furniture.interaction(event.getPlayer());
    }

    // 左键收回家具。不依赖 ignoreCancelled：其他插件可能先取消事件。
    @EventHandler(priority = EventPriority.LOWEST)
    public void onHitFurniture(EntityDamageByEntityEvent event) {
        if (!isEnabled(ConfigUtil.mainConfig.furnitureLeftClickRemove)) return;

        if (!(event.getEntity() instanceof ItemFrame frame)) return;

        String furnitureKey = getFurnitureKey(frame);
        if (furnitureKey == null) return;

        event.setCancelled(true);

        if (!frame.isValid()) return;

        if (!(event.getDamager() instanceof Player player)) return;

        if (!ProtectionUtil.canDestroy(player, frame.getLocation())) {
            player.sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        removeFurniture(frame, furnitureKey, player);
    }

    // 展示框没被打到（命中框比模型小且不在视觉位置）时，用视线射线兜底
    @EventHandler(priority = EventPriority.LOWEST)
    public void onClickFurniture(PlayerInteractEvent event) {
        if (!isEnabled(ConfigUtil.mainConfig.furnitureLeftClickRemove)) return;

        if (event.getAction() != Action.LEFT_CLICK_AIR && event.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();

        ItemFrame frame = findFurnitureByRay(player);
        if (frame == null) return;

        event.setCancelled(true);

        String furnitureKey = getFurnitureKey(frame);
        if (furnitureKey == null) return;

        if (!ProtectionUtil.canDestroy(player, frame.getLocation())) {
            event.getPlayer().sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        removeFurniture(frame, furnitureKey, player);
    }

    // 展示框被破坏时的兜底（例如投掷物、支撑方块被拆后的弹出）
    @EventHandler(priority = EventPriority.LOWEST)
    public void onFurnitureHangingBreak(HangingBreakByEntityEvent event) {
        if (!(event.getEntity() instanceof ItemFrame frame)) return;

        String furnitureKey = getFurnitureKey(frame);
        if (furnitureKey == null) return;

        event.setCancelled(true);

        if (!frame.isValid()) return;

        if (!(event.getRemover() instanceof Player player)) return;

        if (!ProtectionUtil.canDestroy(player, frame.getLocation())) {
            player.sendMessage(MessageUtil.component(MessageUtil.permission(ConfigUtil.langConfig.residencePermissionMessage)));
            return;
        }

        removeFurniture(frame, furnitureKey, player);
    }

    private ItemFrame findFurnitureByRay(Player player) {
        Location eye = player.getEyeLocation();
        Vector direction = eye.getDirection();

        double range = doubleValue(ConfigUtil.mainConfig.furnitureRemoveRange, DEFAULT_REMOVE_RANGE);
        double raySize = doubleValue(ConfigUtil.mainConfig.furnitureRemoveRaySize, DEFAULT_REMOVE_RAY_SIZE);

        // 先算方块遮挡距离，避免隔着墙拆到后面的家具
        double distance = range;

        RayTraceResult blockHit = player.getWorld().rayTraceBlocks(eye, direction, range,
                FluidCollisionMode.NEVER, true);

        if (blockHit != null) {
            distance = blockHit.getHitPosition().distance(eye.toVector());
        }

        RayTraceResult entityHit = player.getWorld().rayTraceEntities(eye, direction, distance, raySize,
                entity -> entity instanceof ItemFrame frame && getFurnitureKey(frame) != null);

        if (entityHit == null) return null;

        return entityHit.getHitEntity() instanceof ItemFrame frame ? frame : null;
    }

    private void removeFurniture(ItemFrame frame, String furnitureKey, Player player) {
        Furniture furniture = TorosamyFurnitureAPI.getFurniture(furnitureKey);
        Location location = frame.getLocation();

        frame.remove();

        if (furniture != null && player.getGameMode() != GameMode.CREATIVE) {
            location.getWorld().dropItemNaturally(location, furniture.getItemStack());
        }

        location.getWorld().playSound(location, Sound.ENTITY_ITEM_FRAME_REMOVE_ITEM, 1.0f, 1.0f);
    }

    private String getFurnitureKey(Entity entity) {
        return entity.getPersistentDataContainer()
                .get(TorosamyFurnitureAPI.TOROSAMY_FURNITURE_ENTITY, PersistentDataType.STRING);
    }

    private boolean isEnabled(Boolean value) {
        return !Boolean.FALSE.equals(value);
    }

    private double doubleValue(Double value, double fallback) {
        return value == null || value <= 0 ? fallback : value;
    }

    private boolean hasFurnitureAt(Block block) {
        Location center = block.getLocation().add(0.5, 0.5, 0.5);

        return !center.getWorld().getNearbyEntities(center, 0.5, 0.5, 0.5,
                entity -> entity instanceof ItemFrame frame && getFurnitureKey(frame) != null).isEmpty();
    }

    private long countFurnitureInChunk(Block block) {
        long count = 0;

        for (Entity entity : block.getChunk().getEntities()) {
            if (entity instanceof ItemFrame frame && getFurnitureKey(frame) != null) {
                count++;
            }
        }

        return count;
    }

    // 区块加载时清理物品已被弹出、只剩空展示框的残留
    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof ItemFrame frame)) continue;
            if (getFurnitureKey(frame) == null) continue;
            if (!frame.getItem().getType().isAir()) continue;

            frame.remove();
        }
    }
}
