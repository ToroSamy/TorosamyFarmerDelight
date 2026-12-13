package net.torosamy.torosamyFarmerDelight.pojo.furniture;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

public class FurnitureCatalog extends MenuHolder {
    public FurnitureCatalog(ConfigurationSection config, String catalogName) {
        super(catalogName, config.getString("title", ConfigUtil.langConfig.defaultCatalogTitle), MenuHolder.formatSize(config.getInt("size", 54)), true);
        register(false);
    }


    @Override
    protected void handleClick(@NonNull InventoryClickEvent event, @NonNull Player player) {
        if (player.isOp()) {
            ItemStack item = inventory.getItem(event.getSlot());
            if (item != null && CustomItemType.isCustomItem(item)) {
                player.getInventory().addItem(item);
            }
        }

        if (event.getClick() == ClickType.LEFT) {
            runLeftScript(player, event.getSlot());
            return;
        }

        runRightScript(player, event.getSlot());
    }

    @Override
    protected void handleCloseGUI(@NonNull InventoryCloseEvent event, @NonNull Player player) {
        return;
    }
}
