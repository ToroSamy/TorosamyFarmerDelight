package net.torosamy.torosamyFarmerDelight.pojo.catalog;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CatalogInventory {
    private final Map<Integer, List<String>> rightCommands = new HashMap<>();

    private final Map<Integer, List<String>> leftCommands = new HashMap<>();

    private final Map<Integer, Map<String, List<String>>> denyCommands = new HashMap<>();

    private final Inventory inventory;

    public CatalogInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public void addLeftCommands(Integer slot, List<String> commands) {
        this.leftCommands.put(slot, commands);
    }

    public void addRightCommands(Integer slot, List<String> commands) {
        this.rightCommands.put(slot, commands);
    }

    public void addDenyCommands(Integer slot, Map<String, List<String>> commands) {
        this.denyCommands.put(slot, commands);
    }

    public void addItem(ItemStack item, Integer slot, List<String> leftCommands, List<String> rightCommands, Map<String, List<String>> denyCommands) {
        this.inventory.setItem(slot, item);
        addLeftCommands(slot, leftCommands);
        addRightCommands(slot, rightCommands);
        addDenyCommands(slot, denyCommands);
    }

    public void open(Player player) {
        if (!player.isOnline()) {
            return;
        }

        player.openInventory(this.inventory);
    }

    public void runLeftCommands(Integer slot, Player player) {
        TorosamyCoreAPI.runCommands(player,
                this.leftCommands.getOrDefault(slot, null),
                this.denyCommands.getOrDefault(slot, Map.of())
        );
    }


    public void runRightCommands(Integer slot, Player player) {
        TorosamyCoreAPI.runCommands(player,
                this.rightCommands.getOrDefault(slot, null),
                this.denyCommands.getOrDefault(slot, Map.of())
        );
    }

    public ItemStack getItem(int slot) {
        if (slot < 0 || slot > inventory.getSize() - 1) {
            return new ItemStack(Material.AIR);
        }

        String itemKey = NbtUtil.getString(this.inventory.getItem(slot), TorosamyFurnitureAPI.TOROSAMY_FURNITURE_NBT);
        if (itemKey == null) {
            return new ItemStack(Material.AIR);
        }

        Furniture furniture = TorosamyFurnitureAPI.getFurniture(itemKey);
        if (furniture == null) {
            return new ItemStack(Material.AIR);
        }

        return furniture.getItem();
    }
}
