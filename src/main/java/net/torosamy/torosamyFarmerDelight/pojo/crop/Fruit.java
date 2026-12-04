package net.torosamy.torosamyFarmerDelight.pojo.crop;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class Fruit {
    private final ItemStack item;

    private final int hashCode;

    public Fruit(ConfigurationSection config, String cropName) {
        ItemStack itemStack = TorosamyCoreAPI.generateItem(config);

        this.hashCode = TorosamyCoreAPI.saveString(config).hashCode();

        NbtUtil.setInteger(itemStack, TorosamyCropAPI.TOROSAMY_FARMER_DELIGHT_HASH_CODE, this.hashCode);

        NbtUtil.setString(itemStack, TorosamyCropAPI.TOROSAMY_CROP_FRUIT_NBT, cropName);

        this.item = itemStack;
    }

    public ItemStack getItem() {
        return item;
    }

    public boolean updateItem(ItemStack itemStack) {
        if (TorosamyCropAPI.getHashCode(itemStack) != this.hashCode) {
            NbtUtil.setInteger(itemStack, TorosamyCropAPI.TOROSAMY_FARMER_DELIGHT_HASH_CODE, this.hashCode);

            itemStack.setType(this.item.getType());
            itemStack.setItemMeta(this.item.getItemMeta());

            return true;
        }

        return false;
    }
}
