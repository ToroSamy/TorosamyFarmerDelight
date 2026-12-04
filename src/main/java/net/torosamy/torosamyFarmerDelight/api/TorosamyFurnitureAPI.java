package net.torosamy.torosamyFarmerDelight.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.pojo.catalog.CatalogInventory;
import net.torosamy.torosamyFarmerDelight.pojo.catalog.CatalogMenuHolder;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TorosamyFurnitureAPI {
    private static final Map<String, Furniture> FURNITURE = new HashMap<>();

    private static final Map<String, CatalogInventory> CATALOG = new HashMap<>();

    public static final String TOROSAMY_FURNITURE_NBT = "TOROSAMY_FURNITURE_NBT";

    public static final String TOROSAMY_FURNITURE_HASH_CODE = "TOROSAMY_FURNITURE_HASH_CODE";

    public static final NamespacedKey TOROSAMY_FURNITURE_ENTITY = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyFurniture");

    public static void loadFurniture() {
        FURNITURE.clear();
        CATALOG.clear();

        YamlConfiguration config = new ConfigFile(TorosamyFarmerDelight.getInstance(), "config.yml").getConfig();
        ItemStack defaultItem = TorosamyCoreAPI.generateItem(config.getConfigurationSection("catalog-default-item"));

        TorosamyCoreAPI.getConfigs(TorosamyFarmerDelight.getInstance(), List.of("Furniture")).values().forEach(configFile-> {
            String catalogName = configFile.getString("catalog-name", null);
            if (catalogName == null) {
                return;
            }

            int size = configFile.getInt("size", -1);
            if (size <= 0 || size % 9 != 0) {
                return;
            }

            ConfigurationSection itemListSection = configFile.getConfigurationSection("items");
            if (itemListSection == null) {
                return;
            }

            CatalogMenuHolder holder = new CatalogMenuHolder(catalogName);
            Inventory inventory = Bukkit.createInventory(holder, size, ConfigUtil.langConfig.furnitureCatalogTitle);
            holder.setInventory(inventory);

            for (int i = 0; i < size; i++) {
                inventory.setItem(i, defaultItem);
            }

            CatalogInventory catalogInventory = new CatalogInventory(inventory);


            for (String itemKey : itemListSection.getKeys(false)) {
                ConfigurationSection itemConfig = itemListSection.getConfigurationSection(itemKey);
                if (itemConfig == null) {
                    continue;
                }

                int slot = itemConfig.getInt("catalog.slot", -1);
                if (slot < 0 || slot >= size) {
                    continue;
                }

                ItemStack item = TorosamyCoreAPI.generateItem(itemConfig);
                int hashCode = TorosamyCoreAPI.saveString(itemConfig).hashCode();
                NbtUtil.setInteger(item, TOROSAMY_FURNITURE_HASH_CODE, hashCode);
                NbtUtil.setString(item, TOROSAMY_FURNITURE_NBT, itemKey);

                Map<String, List<String>> denyCommands = new HashMap<>();
                ConfigurationSection denySection = itemConfig.getConfigurationSection("interaction.denyCommands");
                if (denySection != null) {
                    denySection.getKeys(false).forEach(it-> denyCommands.put(it, denySection.getStringList(it)));
                }

                Furniture furniture = new Furniture(item, itemKey, hashCode,
                        itemConfig.getStringList("interaction.rightClick"), denyCommands);

                catalogInventory.addItem(furniture.getItem(), slot,
                        itemConfig.getStringList("catalog.leftClick"),
                        itemConfig.getStringList("catalog.rightClick"),
                        denyCommands
                );

                FURNITURE.put(itemKey, furniture);
            }

            CATALOG.put(catalogName, catalogInventory);
        });
    }

    public static CatalogInventory getCatalog(String catalogName) {
        return CATALOG.get(catalogName);
    }

    public static Furniture getFurniture(String furnitureName) {
        return FURNITURE.get(furnitureName);
    }

    public static List<String> furnitureNames() {
        return FURNITURE.keySet().stream().toList();
    }

    public static List<String> catalogNames() {
        return CATALOG.keySet().stream().toList();
    }
}
