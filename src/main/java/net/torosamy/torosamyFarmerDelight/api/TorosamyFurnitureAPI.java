package net.torosamy.torosamyFarmerDelight.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.pojo.Catalog;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TorosamyFurnitureAPI {
    private static final Map<String, Furniture> FURNITURE = new HashMap<>();

    public static final NamespacedKey TOROSAMY_FURNITURE_ENTITY = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyFurniture");

    public static void loadFurniture() {
        FURNITURE.clear();
        MenuHolder.clearMenus(Catalog.class);

        TorosamyCoreAPI.getConfigs(TorosamyFarmerDelight.getInstance(), List.of("Furniture")).values().forEach(configFile-> {
            String catalogName = configFile.getString("catalog-name", null);
            if (catalogName == null) {
                return;
            }

            Catalog catalog = new Catalog(configFile, catalogName);

            ConfigurationSection itemListSection = configFile.getConfigurationSection("items");
            if (itemListSection == null) {
                return;
            }

            for (String itemKey : itemListSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemListSection.getConfigurationSection(itemKey);
                if (itemConfig == null) {
                    continue;
                }

                ConfigurationSection catalogSection = itemConfig.getConfigurationSection("catalog");

                if (itemConfig.getBoolean("ignore", false)) {
                    catalog.addItem(TorosamyCoreAPI.generateItem(itemConfig), catalogSection);
                    continue;
                }

                Furniture furniture = new Furniture(itemConfig, itemKey);

                catalog.addItem(furniture.getItemStack(), catalogSection);

                FURNITURE.put(itemKey, furniture);
            }
        });

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
                ConfigUtil.langConfig.loadFurnitureMessage.replace("%amount%", String.valueOf(FURNITURE.size()))
        ));
    }

    public static Catalog getCatalog(String catalogName) {
        return MenuHolder.getMenu(catalogName, Catalog.class);
    }

    public static Furniture getFurniture(String furnitureName) {
        return FURNITURE.get(furnitureName);
    }

    public static List<String> furnitureNames() {
        return FURNITURE.keySet().stream().toList();
    }
}
