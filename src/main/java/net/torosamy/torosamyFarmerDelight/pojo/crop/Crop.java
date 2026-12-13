package net.torosamy.torosamyFarmerDelight.pojo.crop;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.CustomItemType;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class Crop {
    private final List<Stage> stagesChain;

    private final Seed seed;

    private final Fruit fruit;

    private final String name;

    public Crop(List<Stage> stagesChain, Seed seed, Fruit fruit, String name) {
        this.stagesChain = stagesChain;
        this.seed = seed;
        this.fruit = fruit;
        this.name = name;
    }

    public int getMaxStageIndex() {
        return stagesChain.size() - 1;
    }

    public Stage getStageByIndex(int stageIndex) {
        return stagesChain.get(stageIndex);
    }

    public Stage getStartStage() {
        return this.stagesChain.getFirst();
    }

    public Stage getEndStage() {
        return this.stagesChain.get(stagesChain.size() - 1);
    }

    public boolean isEndStage(Stage stage) {
        return stage.getStageIndex() == (stagesChain.size() - 1);
    }

    public Fruit getFruit() {
        return fruit;
    }

    public Seed getSeed() {
        return seed;
    }

    public String getName() {
        return name;
    }

    public int getTotalTime() {
        int time = 0;
        for (Stage stage : stagesChain) {
            time += stage.getGrowTime();
        }
        return time;
    }

    public boolean repeatable() {
        for (Stage stage : stagesChain) {
            if (stage.reGrowthStageIndex() != -1) {
                return true;
            }
        }
        return false;
    }

    public int getMinFruitAmount() {
        int amount = Integer.MAX_VALUE;
        for (Stage stage : stagesChain) {
            if (stage.getMinFruitAmount() < amount) {
                amount = stage.getMinFruitAmount();
            }
        }
        return amount;
    }

    public int getMaxFruitAmount() {
        int amount = 0;
        for (Stage stage : stagesChain) {
            if (stage.getMaxFruitAmount() > amount) {
                amount = stage.getMaxFruitAmount();
            }
        }
        return amount;
    }

    public boolean updateItem(ItemStack itemStack) {
        String cropNameBySeedNBT = CustomItemType.SEED.getTag(itemStack);

        if (cropNameBySeedNBT != null && cropNameBySeedNBT.equals(this.name)) {
            return this.seed.updateItem(itemStack);
        }

        String cropNameByFruitNBT = CustomItemType.FRUIT.getTag(itemStack);

        if (cropNameByFruitNBT != null && cropNameByFruitNBT.equals(this.name)) {
            return this.fruit.updateItem(itemStack);
        }


        if (CustomItemType.STAGE.getTag(itemStack) != null) {
            for (Stage stage : this.stagesChain) {
                if (stage.updateItem(itemStack)) {
                    return false;
                }
            }
        }

        itemStack.setAmount(0);
        return true;
    }
}