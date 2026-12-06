package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;


public class ItemListener implements Listener {
    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        ItemStack oldItem = event.getPlayer().getInventory().getItem(event.getNewSlot());

        if (oldItem == null) {
            return;
        }

        String cropName = TorosamyCropAPI.getCropName(oldItem);
        if (cropName == null) {
            return;
        }

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            if (ConfigUtil.mainConfig.removeUnloadItem) {
                Bukkit.getConsoleSender().sendMessage(MessageUtil.component(ConfigUtil.langConfig.removeItem
                        .replace("%player_name%", event.getPlayer().getName())
                        .replace("%item%", cropName)
                ));
                oldItem.setAmount(0);
            }
            return;
        }

        crop.updateItem(oldItem);
    }

    // 判断当前打开的容器是否属于黑名单容器
    // CRAFTING 表示玩家自己的背包界面(含 2x2 合成格)
    private boolean isBlackContainer(InventoryType inventoryType) {
        if (inventoryType == InventoryType.CRAFTING) {
            return false;
        }
        return ConfigUtil.mainConfig.blackContainer.contains(inventoryType.name());
    }

    // 阻止玩家在黑名单容器中
    @EventHandler
    public void onClickCurrent(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item != null && item.getType() == Material.AIR) {
            return;
        }
        if (TorosamyCropAPI.getCropName(item) == null) {
            return;
        }

        if (isBlackContainer(event.getInventory().getType())) {
            event.setCancelled(true);
        }
    }

    // 阻止玩家把自定义物品放进黑名单容器
    @EventHandler
    public void preventPutItem(InventoryClickEvent event) {
        ItemStack item = event.getCursor();
        if (item.getType() == Material.AIR) {
            return;
        }
        if (TorosamyCropAPI.getCropName(item) == null) {
            return;
        }

        if (isBlackContainer(event.getInventory().getType())) {
            event.setCancelled(true);
        }
    }

    // 阻止漏斗吸取葡萄作物
    @EventHandler
    public void onHopperGetItem(InventoryPickupItemEvent event) {
        ItemStack itemStack = event.getItem().getItemStack();
        if (TorosamyCropAPI.getCropName(itemStack) == null) {
            return;
        }

        if (ConfigUtil.mainConfig.blackContainer.contains("HOPPER")) {
            event.setCancelled(true);
        }
    }
}
