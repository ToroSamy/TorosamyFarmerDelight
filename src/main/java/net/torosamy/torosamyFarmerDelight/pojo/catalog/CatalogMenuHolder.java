package net.torosamy.torosamyFarmerDelight.pojo.catalog;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class CatalogMenuHolder implements InventoryHolder {
    private final String catalogName;

    private Inventory inventory;

    public CatalogMenuHolder(String catalogName) {
        this.catalogName = catalogName;
    }

    public String getCatalogName() {
        return catalogName;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public static Boolean isCatalogInventory(Inventory inventory) {
        return inventory.getHolder() instanceof CatalogMenuHolder;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
