package net.torosamy.torosamyFarmerDelight.api;

import net.torosamy.torosamyCore.api.TorosamyCoreAPI;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyCore.utils.NbtUtil;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Fruit;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Seed;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Stage;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.*;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import javax.print.attribute.standard.MediaSize;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class TorosamyCropAPI {
    public static final NamespacedKey TOROSAMY_CROP_TYPE = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyCropType");

    public static final NamespacedKey TOROSAMY_CROP_STAGE_INDEX = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyCropStage");

    public static final NamespacedKey TOROSAMY_CROP_UUID = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyCropUUID");

    public static final NamespacedKey TOROSAMY_CROP_NEXT_GROW = new NamespacedKey(TorosamyFarmerDelight.getInstance(), "TorosamyCropNextGrow");

    public static final String TOROSAMY_CROP_STAGE_NBT = "TOROSAMY_CROP_STAGE_NBT";

    public static final String TOROSAMY_CROP_SEED_NBT = "TOROSAMY_CROP_SEED_NBT";

    public static final String TOROSAMY_CROP_FRUIT_NBT = "TOROSAMY_CROP_FRUIT_NBT";

    public static final String TOROSAMY_CROP_HASH_CODE = "TOROSAMY_CROP_HASH_CODE";

    private static final Map<String, Crop> CROPS = new HashMap<>();

    private static final Map<String, Double> DROP_RATE = new HashMap<>();

    public static Crop getCrop(String cropName) {
        return CROPS.get(cropName);
    }

    public static int getHashCode(ItemStack item) {
        return NbtUtil.getInteger(item, TOROSAMY_CROP_HASH_CODE);
    }

    public static String getCropName(ItemStack item) {
        return getCropName(item, TOROSAMY_CROP_SEED_NBT, TOROSAMY_CROP_STAGE_NBT, TOROSAMY_CROP_FRUIT_NBT);
    }

    public static String getCropNameBySeedNBT(ItemStack item) {
        return getCropName(item, TOROSAMY_CROP_SEED_NBT);
    }

    public static String getCropNameByStageNBT(ItemStack item) {
        return getCropName(item, TOROSAMY_CROP_STAGE_NBT);
    }

    public static String getCropNameByFruitNBT(ItemStack item) {
        return getCropName(item, TOROSAMY_CROP_FRUIT_NBT);
    }

    private static String getCropName(ItemStack item, String... keys) {
        for (String key : keys) {
            String value = NbtUtil.getString(item, key);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    public static void loadDropRate() {
        DROP_RATE.clear();

        ConfigFile file = new ConfigFile(TorosamyFarmerDelight.getInstance(), "rate.yml");

        YamlConfiguration config = file.getConfig();

        for (String cropName : config.getKeys(false)) {
            double rate = config.getDouble(cropName, -1);

            if (rate <= 0 || rate > 1) {

                continue;
            }

            if (getCrop(cropName) == null) {

                continue;
            }

            DROP_RATE.put(cropName, rate);
        }

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
                ConfigUtil.langConfig.loadCropDropMessage.replace("%amount%", String.valueOf(DROP_RATE.size()))
        ));
    }

    public static void rollSeedDrop(Location location) {
        if (DROP_RATE.isEmpty()) return;

        List<String> hits = new ArrayList<>();

        for (Map.Entry<String, Double> entry : DROP_RATE.entrySet()) {
            if (ThreadLocalRandom.current().nextDouble() < entry.getValue()) {
                hits.add(entry.getKey());
            }
        }

        // 一次打草最多掉一种种子
        if (hits.isEmpty()) return;

        Crop crop = getCrop(hits.get(ThreadLocalRandom.current().nextInt(hits.size())));

        if (crop == null) return;

        dropSeed(location.clone().add(0.5, 0.5, 0.5), crop, 1);
    }

    public static void loadCrops() {
        CROPS.clear();

        TorosamyCoreAPI.getConfigs(TorosamyFarmerDelight.getInstance(), List.of("Crops")).forEach((name, configFile)-> {
            ConfigurationSection seedSection = configFile.getConfigurationSection("seed");
            ConfigurationSection fruitSection = configFile.getConfigurationSection("fruit");

            List<Stage> stages = loadCropStages(configFile, name);

            if (seedSection == null || fruitSection == null || stages.isEmpty()) {
                return;
            }

            CROPS.put(name, new Crop(stages, new Seed(seedSection, name), new Fruit(fruitSection, name), name));
        });

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component(
                ConfigUtil.langConfig.loadCropsMessage.replace("%amount%", String.valueOf(CROPS.size()))
        ));
    }

    private static List<Stage> loadCropStages(ConfigurationSection configFile, String cropName) {
        ConfigurationSection stagesSection = configFile.getConfigurationSection("stages");

        if (stagesSection == null) {
            return List.of();
        }

        List<Stage> stages = new ArrayList<>();

        for (String stageName : stagesSection.getKeys(false)) {
            ConfigurationSection section = stagesSection.getConfigurationSection(stageName);
            if (section == null) {
                continue;
            }
            stages.add(new Stage(section, stages.size(), cropName));
        }

        return stages;
    }

    public static void breakCrop(Interaction interaction, ItemStack item) {
        PersistentDataContainer pdc = interaction.getPersistentDataContainer();
        Location loc = interaction.getLocation();

        String uuid = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING);

        if (uuid != null) {
            Entity displayEntity = interaction.getWorld().getEntity(UUID.fromString(uuid));

            if (displayEntity != null) {
                displayEntity.remove();
            }
        }

        interaction.remove();

        loc.getWorld().spawnParticle(Particle.ITEM, loc.clone().add(0.0, 0.3, 0.0), 20, 0.2, 0.2, 0.2, 0.05, item);
        loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0.0, 0.2, 0.0), 5, 0.2, 0.2, 0.2, 0.01);
        loc.getWorld().playSound(loc, Sound.BLOCK_CROP_BREAK, 1.0f, 1.0f);
    }

    public static ItemDisplay spawnCropDisplay(Location location, ItemStack item, String cropName) {
        return location.getWorld().spawn(location, ItemDisplay.class, entity -> {
            entity.setItemStack(item);
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            entity.getPersistentDataContainer().set(TOROSAMY_CROP_TYPE, PersistentDataType.STRING, cropName);
        });
    }

    public static void dropSeed(Location location, Crop crop, Integer amount) {
        if (amount == null || amount <= 0) return;

        ItemStack item = crop.getSeed().getItem().clone();

        item.setAmount(amount);

        location.getWorld().dropItemNaturally(location, item);
    }

    public static void dropFruit(Location location, Crop crop, Integer amount) {
        if (amount == null || amount <= 0) return;

        ItemStack item = crop.getFruit().getItem().clone();

        item.setAmount(amount);

        location.getWorld().dropItemNaturally(location, item);
    }


    public static  void changeCropDisplayModel(Crop crop, Integer stageIndex, Interaction interaction) {
        PersistentDataContainer pdc = interaction.getPersistentDataContainer();

        ItemStack stageItem = crop.getStageByIndex(stageIndex).getItemStack();

        String uuid = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING);

        Entity displayEntity = null;

        if (uuid != null) {
            displayEntity = interaction.getWorld().getEntity(UUID.fromString(uuid));
        }

        if (displayEntity instanceof ItemDisplay) {
            ((ItemDisplay) displayEntity).setItemStack(stageItem);
        } else {
            // 模型实体丢失时重建 避免农作物变成隐形实体
            String cropName = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
            ItemDisplay display = spawnCropDisplay(interaction.getLocation(), stageItem, cropName == null ? "" : cropName);
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_UUID, PersistentDataType.STRING, display.getUniqueId().toString());
        }

        pdc.set(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER, stageIndex);
    }


    public static void updateNextGrowTime(Interaction interaction, Stage stage) {
        interaction.getPersistentDataContainer().set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG,
                System.currentTimeMillis() + stage.getGrowTime() * 1000L);
    }


    public static void clearNextGrowTime(Interaction interaction) {
        interaction.getPersistentDataContainer().set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG, Long.MAX_VALUE);
    }


    public static void tryNaturalGrowth(Interaction interaction) {
        PersistentDataContainer pdc = interaction.getPersistentDataContainer();

        Integer stageIndex = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_STAGE_INDEX, PersistentDataType.INTEGER);
        if (stageIndex == null) return;

        String cropName = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING);
        if (cropName == null) return;

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) return;

        if (stageIndex < 0 || stageIndex > crop.getMaxStageIndex()) return;

        Stage stage = crop.getStageByIndex(stageIndex);
        if (stage == null)  return;

        // 耕地已消失 农作物一并消失
        if (interaction.getLocation().getBlock().getRelative(BlockFace.DOWN).getType() != Material.FARMLAND) {
            breakCrop(interaction, stage.getItemStack());
            return;
        }

        if (crop.isEndStage(stage)) {
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG, Long.MAX_VALUE);
            return;
        }

        Long nextGrowTime = pdc.get(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG);

        if (nextGrowTime == null) return;

        long now = System.currentTimeMillis();

        // 时间还没到
        if (now < nextGrowTime) return;

        // 计算跨越几个阶段
        long growDelayMs = Math.max(1L, stage.getGrowTime() * 1000L);
        long overdueMs = now - nextGrowTime;
        int stagesToGrow = 1 + (int) (overdueMs / growDelayMs);

        int newStage = stageIndex + stagesToGrow;
        int maxStage = crop.getMaxStageIndex();

        if (newStage > maxStage) {
            newStage = maxStage;
        }

        changeCropDisplayModel(crop, newStage, interaction);

        // 如果还没完全成熟 计算下一个阶段的精准时间戳
        if (newStage < crop.getMaxStageIndex()) {
            long remainingMs = overdueMs % growDelayMs;
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG, now + growDelayMs - remainingMs);
        } else {
            pdc.set(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG, Long.MAX_VALUE);
        }


        Location loc = interaction.getLocation().clone().add(0.0, 0.5, 0.0);
        interaction.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc, 5, 0.3, 0.3, 0.3);
    }

    public static List<String> cropNames() {
        return CROPS.keySet().stream().toList();
    }
}
