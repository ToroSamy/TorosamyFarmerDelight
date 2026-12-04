package net.torosamy.torosamyFarmerDelight.scheduler;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Collection;

public class CropGrowTask extends BukkitRunnable {
    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Collection<Entity> nearbyEntities = player.getNearbyEntities(32.0, 32.0, 32.0);

            for (Entity entity : nearbyEntities) {
                if (entity instanceof Interaction && entity.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING)) {
                    TorosamyCropAPI.tryNaturalGrowth((Interaction) entity);
                }
            }
        }
    }
}
