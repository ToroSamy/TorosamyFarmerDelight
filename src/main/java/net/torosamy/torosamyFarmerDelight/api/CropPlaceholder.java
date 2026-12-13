package net.torosamy.torosamyFarmerDelight.api;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.OfflinePlayer;
import org.jspecify.annotations.NonNull;

public class CropPlaceholder extends PlaceholderExpansion {
    @Override
    public String getIdentifier() {
        return "crop";
    }

    @Override
    public String getAuthor() {
        return "Torosamy";
    }

    @Override
    public String getVersion() {
        return TorosamyFarmerDelight.getInstance().getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NonNull String params) {
        String cropName = getCropName(params);
        if (cropName == null) {
            return null;
        }

        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            return null;
        }

        if (params.contains("stage_amount_")) {
            return String.valueOf(crop.getMaxStageIndex() + 1);
        }

        if (params.contains("total_time_minutes_")) {
            return String.valueOf(crop.getTotalTime() / 60);
        }

        if (params.contains("total_time_seconds_")) {
            return String.valueOf(crop.getTotalTime());
        }

        if (params.contains("total_time_hours_")) {
            return String.valueOf(crop.getTotalTime() / 3600);
        }

        if (params.contains("name_")) {
            return crop.getName();
        }

        if (params.contains("fruit_min_")) {
            return String.valueOf(crop.getMinFruitAmount());
        }

        if (params.contains("fruit_max_")) {
            return String.valueOf(crop.getMaxFruitAmount());
        }

        if (params.contains("harvest_type_")) {
            return crop.repeatable() ? ConfigUtil.mainConfig.harvestTypeRepeatable : ConfigUtil.mainConfig.harvestTypeOneTime;
        }

        return null;
    }

    private String getCropName(String params) {
        String[] split = params.split("_");
        return split[split.length - 1];
    }
}
