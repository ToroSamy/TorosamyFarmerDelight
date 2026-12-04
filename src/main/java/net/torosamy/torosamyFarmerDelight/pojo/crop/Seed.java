package net.torosamy.torosamyFarmerDelight.pojo.crop;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class Seed {
    private final ItemStack item;

    private final int hashCode;

    public Seed(ConfigurationSection config, String cropName) {
        ItemStack itemStack = TorosamyCoreAPI.generateItem(config);

        this.hashCode = TorosamyCoreAPI.saveString(config).hashCode();

        NbtUtil.setInteger(itemStack, TorosamyCropAPI.TOROSAMY_FARMER_DELIGHT_HASH_CODE, this.hashCode);

        NbtUtil.setString(itemStack, TorosamyCropAPI.TOROSAMY_CROP_SEED_NBT, cropName);

        this.item = itemStack;
    }
    public ItemStack getItem() {
        return item;
    }

    public boolean updateItem(ItemStack itemStack) {
        if (TorosamyCropAPI.getHashCode(itemStack) != this.hashCode) {
            NbtUtil.setInteger(itemStack, TorosamyCropAPI.TOROSAMY_FARMER_DELIGHT_HASH_CODE, this.hashCode);
            return true;
        }

        itemStack.setType(this.item.getType());
        itemStack.setItemMeta(this.item.getItemMeta());

        return false;
    }
}
