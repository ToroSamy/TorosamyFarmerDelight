package net.torosamy.torosamyFarmerDelight.config;

import net.torosamy.torosamyCore.config.IConfigManage;

import java.util.List;

public class MainConfig implements IConfigManage {
    public Integer defaultGrowTime = 600;

    public Integer defaultMinFruitAmount = 0;

    public Integer defaultMaxFruitAmount = 0;

    public Integer defaultMinSeedAmount = 0;

    public Integer defaultMaxSeedAmount = 0;

    public Boolean removeUnloadItem = true;

    public Boolean grassDrop = true;

    public Boolean protectResidence = true;

    public Integer growCheckInterval = 100;

    public List<String> blackContainer;
}
