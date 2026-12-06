package net.torosamy.torosamyFarmerDelight.pojo;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public abstract class CustomItem {
    protected final CustomItemType type;

    protected final int hashCode;

    protected final String key;

    protected final ItemStack item;

    protected CustomItem(ConfigurationSection config, CustomItemType type, String key) {
        this.type = type;
        this.hashCode = TorosamyCoreAPI.saveString(config).hashCode();
        this.key = key;

        ItemStack item = TorosamyCoreAPI.generateItem(config);

        type.setItem(item, this.key, this.hashCode);

        this.item = item;
    }

    public ItemStack getItemStack() {
        return this.item;
    }

    public boolean updateItem(ItemStack itemStack) {
        if (this.type.getHashCode(itemStack) != this.hashCode) {
            this.type.setItem(itemStack, this.hashCode);
            return true;
        }

        itemStack.setType(this.item.getType());
        itemStack.setItemMeta(this.item.getItemMeta());

        return false;
    }
}
