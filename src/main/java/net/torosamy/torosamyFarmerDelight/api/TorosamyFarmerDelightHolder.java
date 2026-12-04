package net.torosamy.torosamyFarmerDelight.api;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import org.bukkit.OfflinePlayer;
import org.jspecify.annotations.NonNull;

public class TorosamyFarmerDelightHolder extends PlaceholderExpansion {
    @Override
    public String getIdentifier() {
        return "farmer_delight";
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
        if (params.isEmpty()) {
            return null;
        }
        return null;
    }


}

