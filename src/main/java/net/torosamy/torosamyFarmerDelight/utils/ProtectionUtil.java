package net.torosamy.torosamyFarmerDelight.utils;

import com.bekvon.bukkit.residence.api.ResidenceApi;
import com.bekvon.bukkit.residence.api.ResidenceInterface;
import com.bekvon.bukkit.residence.containers.Flags;
import com.bekvon.bukkit.residence.protection.ClaimedResidence;
import net.torosamy.torosamyCore.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;


public final class ProtectionUtil {
    private static ResidenceInterface residenceManager;

    private ProtectionUtil() {
    }

    public static void init() {
        residenceManager = null;

        if (!ConfigUtil.mainConfig.protectResidence) return;
        if (!Bukkit.getPluginManager().isPluginEnabled("Residence")) return;

        try {
            residenceManager = ResidenceApi.getResidenceManager();
        } catch (Throwable throwable) {
            Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件&e TorosamyFarmerDelight &c检测到 &eResidence &c未开启"));
        }
    }

    // 判断玩家能否在指定位置种植、收获或破坏农作物
    public static boolean canBuild(Player player, Location location) {
        // 未接入 Residence 时必须先返回，避免触发 Residence 类的加载
        if (residenceManager == null) return true;

        return hasFlag(player, location, Flags.build);
    }

    // 判断玩家能否破坏指定位置的方块或实体（如家具）
    public static boolean canDestroy(Player player, Location location) {
        if (residenceManager == null) return true;

        return hasFlag(player, location, Flags.destroy);
    }

    private static boolean hasFlag(Player player, Location location, Flags flag) {
        if (player.isOp()) return true;

        try {
            ClaimedResidence residence = residenceManager.getByLoc(location);
            if (residence == null) return true;

            return residence.getPermissions().playerHas(player, flag, true);
        } catch (Throwable throwable) {
            return true;
        }
    }
}

