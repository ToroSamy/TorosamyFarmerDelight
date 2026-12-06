package net.torosamy.torosamyFarmerDelight.pojo.furniture;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.menu.MenuItemOption;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItem;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Furniture extends CustomItem {
    private final List<String> rightInteractionScript = new ArrayList<>();

    private final Map<String, List<String>> denyInteractionScript = new HashMap<>();

    public Furniture(ConfigurationSection config, String furnitureName) {
        super(config, CustomItemType.FURNITURE, furnitureName);

        MenuItemOption itemOption = new MenuItemOption(config.getConfigurationSection("interaction"));

        this.rightInteractionScript.addAll(itemOption.getRightScript());
        this.denyInteractionScript.putAll(itemOption.getDenyScript());
    }

    public void interaction(Player player) {
        TorosamyCoreAPI.runScripts(player, rightInteractionScript, denyInteractionScript);
    }
}
