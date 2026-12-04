package net.torosamy.torosamyFarmerDelight.pojo.furniture;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public class Furniture {
    private final ItemStack item;

    private final String itemKey;

    private final int hashCode;

    private final List<String> rightClickCommands;

    private final Map<String, List<String>> denyCommands;

    public Furniture(ItemStack item, String itemKey, int hashCode, List<String> rightClickCommands, Map<String, List<String>> denyCommands) {
        this.item = item;
        this.itemKey = itemKey;
        this.hashCode = hashCode;
        this.rightClickCommands = rightClickCommands;
        this.denyCommands = denyCommands;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public String getItemKey() {
        return itemKey;
    }

    public List<String> getRightClickCommands() {
        return rightClickCommands;
    }

    public Map<String, List<String>> getDenyCommands() {
        return denyCommands;
    }
}
