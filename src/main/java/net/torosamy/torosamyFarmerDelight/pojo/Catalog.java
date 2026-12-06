package net.torosamy.torosamyFarmerDelight.pojo;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class Catalog extends MenuHolder {
    public Catalog(ConfigurationSection config, String catalogName) {
        super(catalogName, config.getString("title", ConfigUtil.langConfig.defaultCatalogTitle), MenuHolder.formatSize(config.getInt("size", 54)), true);
        register(false);
    }


    @Override
    protected void handleClick(InventoryClickEvent event, Player player) {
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
}
