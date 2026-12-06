package net.torosamy.torosamyFarmerDelight.pojo.crop;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItem;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class Seed extends CustomItem {
    public Seed(ConfigurationSection config, String cropName) {
        super(config, CustomItemType.SEED, cropName);
    }
}
