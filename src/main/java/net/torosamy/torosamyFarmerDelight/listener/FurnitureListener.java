package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyItem.api.TorosamyItemAPI;
import net.torosamy.torosamyItem.pojo.CustomItem;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class FurnitureListener implements Listener {
//    @EventHandler
//    public void onPlaceCustomModel(PlayerInteractEvent event) {
//        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
//            return;
//        }
//
//        ItemStack itemInHand = event.getItem();
//
//        if (itemInHand == null) {
//            return;
//        }
//
//        if (!itemInHand.hasItemMeta() || !itemInHand.getItemMeta().hasCustomModelData()) {
//            return;
//        }
//
//        CustomItem customItem = TorosamyItemAPI.INSTANCE.getCustomItem(itemInHand);
//
//        if (customItem == null) {
//            return;
//        }
//
//        if (!customItem.isBlock()) {
//            return;
//        }
//
//        Block clickedBlock = event.getClickedBlock();
//
//        if (clickedBlock == null) {
//            return;
//        }
//
//        if (clickedBlock.getType() == Material.BARRIER) {
//            event.setCancelled(true);
//            return;
//        }
//
//        BlockFace face = event.getBlockFace();
//
//        Block targetBlock = clickedBlock.getRelative(face);
//
//        if (!targetBlock.getType().isAir() && targetBlock.getType() != Material.WATER) {
//            return;
//        }
//
//        clickedBlock.getWorld().spawn(clickedBlock.getRelative(face).getLocation(), ItemFrame.class, entity -> {
//            entity.setFacingDirection(face, true);
//            entity.setItem(itemInHand.clone());
//            entity.setVisible(false);
//            entity.setFixed(true);
//            entity.addScoreboardTag(TorosamyItemAPI.INSTANCE.GET_TOROSAMY_BLOCK_KEY());
//        });
//
//        //展示框所在的方块
//
//        targetBlock.setType(Material.BARRIER, false);
//
//        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
//            itemInHand.setAmount(itemInHand.getAmount() - 1);
//        }
//
//        event.setCancelled(true);
//    }
//
//
//    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
//    public void onInteractFurniture(PlayerInteractEvent event) {
//        if (event.getAction() != Action.LEFT_CLICK_BLOCK) return;
//
//        Block block = event.getClickedBlock();
//
//        if (block == null) return;
//
//        if (block.getType() != Material.BARRIER) return;
//
//        BlockBreakEvent breakEvent = new BlockBreakEvent(block, event.getPlayer());
//
//        Bukkit.getPluginManager().callEvent(breakEvent);
//
//        if (breakEvent.isCancelled()) {
//            event.setCancelled(true);
//            return;
//        }
//
//        ItemFrame furnitureFrame = null;
//
//        for (Entity entity : block.getWorld().getNearbyEntities(block.getLocation().add(0.5, 0.5, 0.5), 0.5, 0.5, 0.5)) {
//            if (entity instanceof ItemFrame && entity.getScoreboardTags().contains(TorosamyItemAPI.INSTANCE.GET_TOROSAMY_BLOCK_KEY())) {
//                furnitureFrame = (ItemFrame) entity;
//                break;
//            }
//        }
//
//        if (furnitureFrame == null) return;
//
//        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
//            block.getWorld().dropItemNaturally(block.getLocation(), furnitureFrame.getItem());
//        }
//
//        furnitureFrame.remove();
//
//        block.setType(Material.AIR);
//    }
}