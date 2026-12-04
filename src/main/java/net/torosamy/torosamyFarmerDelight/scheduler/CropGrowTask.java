package net.torosamy.torosamyFarmerDelight.scheduler;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CropGrowTask extends BukkitRunnable {
    @Override
    public void run() {
        long now = System.currentTimeMillis();

        // 多个玩家的检测范围会重叠，同一株作物每次只处理一次
        Set<UUID> processed = new HashSet<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            // 只取作物实体，避免把展示框等无关实体装进列表再逐个判断
            for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), 32.0, 32.0, 32.0,
                    entity -> entity instanceof Interaction interaction
                            && interaction.getPersistentDataContainer().has(TorosamyCropAPI.TOROSAMY_CROP_TYPE, PersistentDataType.STRING))) {

                if (!processed.add(entity.getUniqueId())) continue;

                Interaction interaction = (Interaction) entity;

                // 未到生长时间的作物直接跳过，避免每次全量计算
                Long nextGrow = interaction.getPersistentDataContainer().get(TorosamyCropAPI.TOROSAMY_CROP_NEXT_GROW, PersistentDataType.LONG);
                if (nextGrow == null || nextGrow > now) continue;

                TorosamyCropAPI.tryNaturalGrowth(interaction);
            }
        }
    }
}
