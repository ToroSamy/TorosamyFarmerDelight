package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.catalog.CatalogInventory;
import net.torosamy.torosamyFarmerDelight.pojo.catalog.CatalogMenuHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public class CatalogClickListener implements Listener {
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory inventory = event.getView().getTopInventory();

        if (!CatalogMenuHolder.isCatalogInventory(inventory)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        // 只处理图鉴界面内的普通左右键，玩家的背包点击不触发
        if (!inventory.equals(event.getClickedInventory())) {
            return;
        }

        if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) {
            return;
        }

        CatalogMenuHolder holder = (CatalogMenuHolder) inventory.getHolder();

        CatalogInventory catalogInventory = TorosamyFurnitureAPI.getCatalog(holder.getCatalogName());

        if (catalogInventory == null) {
            return;
        }

        if (player.hasPermission("torosamyfarmerdelight.admin")) {
            player.getInventory().addItem(catalogInventory.getItem(event.getSlot()));
        }

        if (event.getClick() == ClickType.LEFT) {
            catalogInventory.runLeftCommands(event.getSlot(), player);
            return;
        }

        catalogInventory.runRightCommands(event.getSlot(), player);
    }
}
