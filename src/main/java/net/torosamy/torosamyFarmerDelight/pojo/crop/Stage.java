package net.torosamy.torosamyFarmerDelight.pojo.crop;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public class Stage {
    private final ItemStack item;

    private final int growTime;

    private final int hashCode;

    private final int stageIndex;

    private final int minFruitAmount;

    private final int maxFruitAmount;

    private final int minSeedAmount;

    private final int maxSeedAmount;

    private final int reGrowthStageIndex;

    public Stage(ConfigurationSection config, Integer index, String cropName) {
        this.stageIndex = index;

        ItemStack itemStack = TorosamyCoreAPI.generateItem(config);
        NbtUtil.setString(itemStack, TorosamyCropAPI.TOROSAMY_CROP_STAGE_NBT, cropName);

        this.hashCode =  TorosamyCoreAPI.saveString(config).hashCode();
        NbtUtil.setInteger(itemStack, TorosamyCropAPI.TOROSAMY_FARMER_DELIGHT_HASH_CODE, this.hashCode);
        this.item = itemStack;

        this.growTime = config.getInt("growTime", ConfigUtil.mainConfig.defaultGrowTime);

        this.minFruitAmount = config.getInt("minFruitAmount", ConfigUtil.mainConfig.defaultMinFruitAmount);

        this.maxFruitAmount = config.getInt("maxFruitAmount", ConfigUtil.mainConfig.defaultMaxFruitAmount);

        this.minSeedAmount = config.getInt("minSeedAmount", ConfigUtil.mainConfig.defaultMinSeedAmount);

        this.maxSeedAmount = config.getInt("maxSeedAmount", ConfigUtil.mainConfig.defaultMaxSeedAmount);

        this.reGrowthStageIndex = config.getInt("reGrowthStageIndex", config.getInt("nextStageIndex", -1));
    }

    public ItemStack getItemStack() {
        return this.item;
    }

    public int reGrowthStageIndex() {
        return reGrowthStageIndex;
    }

    public int getGrowTime() {
        return this.growTime;
    }

    public int getStageIndex() {
        return stageIndex;
    }

    public int getOnceSeedDropAmount() {
        if (minSeedAmount >= maxSeedAmount) {
            return minSeedAmount;
        }

        return ThreadLocalRandom.current().nextInt(minSeedAmount, maxSeedAmount + 1);
    }

    public int getOnceFruitDropAmount() {
        if (minFruitAmount >= maxFruitAmount) {
            return minFruitAmount;
        }

        return ThreadLocalRandom.current().nextInt(minFruitAmount, maxFruitAmount + 1);
    }

    public boolean equal(ItemStack itemStack) {
        return TorosamyCropAPI.getHashCode(itemStack) == this.hashCode;
    }
}