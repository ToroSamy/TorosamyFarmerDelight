package net.torosamy.torosamyFarmerDelight.pojo;

import net.torosamy.torosamyCore.utils.NbtUtil;
import org.bukkit.inventory.ItemStack;

public class CustomItemType {
    public static final CustomItemType FURNITURE = new CustomItemType("TOROSAMY_FURNITURE_NBT", "TOROSAMY_FURNITURE_HASH_CODE");

    public static final CustomItemType STAGE = new CustomItemType("TOROSAMY_CROP_STAGE_NBT", "TOROSAMY_CROP_HASH_CODE");

    public static final CustomItemType SEED = new CustomItemType("TOROSAMY_CROP_SEED_NBT", "TOROSAMY_CROP_HASH_CODE");

    public static final CustomItemType FRUIT = new CustomItemType("TOROSAMY_CROP_FRUIT_NBT", "TOROSAMY_CROP_HASH_CODE");

    private final String tagKey;

    private final String hashCodeKey;

    private CustomItemType(String tagKey, String hashCodeKey) {
        this.tagKey = tagKey;
        this.hashCodeKey = hashCodeKey;
    }

    public String getTag(ItemStack item) {
        return NbtUtil.getString(item, this.tagKey);
    }

    public int getHashCode(ItemStack item) {
        return NbtUtil.getInteger(item, this.hashCodeKey);
    }

    public void setItem(ItemStack item, int hashCodeNBT) {
        if (item == null) {
            return;
        }

        NbtUtil.setInteger(item, this.hashCodeKey, hashCodeNBT);
    }

    public void setItem(ItemStack item, String tagNBT) {
        if (item == null || tagNBT == null) {
            return;
        }

        NbtUtil.setString(item, this.tagKey, tagNBT);
    }

    public void setItem(ItemStack item, String tagNBT, int hashCodeNBT) {
        if (item == null || tagNBT == null) {
            return;
        }

        NbtUtil.setString(item, this.tagKey, tagNBT);
        NbtUtil.setInteger(item, this.hashCodeKey, hashCodeNBT);
    }

    public static boolean isCustomItem(ItemStack item) {
        if (FURNITURE.getTag(item) != null) {
            return true;
        }

        if (STAGE.getTag(item) != null) {
            return true;
        }

        if (SEED.getTag(item) != null) {
            return true;
        }

        if (FRUIT.getTag(item) != null) {
            return true;
        }

        return false;
    }
}
