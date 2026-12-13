package net.torosamy.torosamyFarmerDelight.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class MainConfig implements IConfigManage {
    public Integer defaultGrowTime = 600;

    public Integer defaultMinFruitAmount = 0;

    public Integer defaultMaxFruitAmount = 0;

    public Integer defaultMinSeedAmount = 0;

    public Integer defaultMaxSeedAmount = 0;

    public Boolean removeUnloadItem = true;

    public Boolean grassDrop = true;

    public Boolean saveDefaultConfigs = true;

    public Integer furnitureMaxPerChunk = 32;

    public Boolean furnitureLeftClickRemove = true;

    public Boolean furnitureRightClickInteract = true;

    public Double furnitureRemoveRange = 4.5;

    public Double furnitureRemoveRaySize = 0.25;

    public Boolean protectResidence = true;

    public Integer growCheckInterval = 100;

    public List<String> blackContainer;

    public ItemStack previousPage;

    public ItemStack nextPage;

    public List<String> cropCatalogLore;

    public String harvestTypeRepeatable;
    public String harvestTypeOneTime;
}
