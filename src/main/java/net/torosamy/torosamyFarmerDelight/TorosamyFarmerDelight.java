package net.torosamy.torosamyFarmerDelight;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.api.CropPlaceholder;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.scheduler.CropGrowTask;
import net.torosamy.torosamyFarmerDelight.utils.CommandUtil;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import net.torosamy.torosamyFarmerDelight.utils.ListenerUtil;
import net.torosamy.torosamyFarmerDelight.utils.ProtectionUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class TorosamyFarmerDelight extends JavaPlugin {
    private static final CropPlaceholder cropPlaceholder = new CropPlaceholder();
    private static TorosamyFarmerDelight instance;


    @Override
    public void onEnable() {
        instance = this;
        ConfigUtil.initConfig();
        ConfigUtil.reloadConfig();

        ProtectionUtil.init();

        CommandUtil.registerCommand();
        ListenerUtil.registerListener();

        cropPlaceholder.register();

        ConfigUtil.saveDefaultFolder("Crops");
        ConfigUtil.saveDefaultFolder("Furniture");

        TorosamyCropAPI.loadCrops();
        TorosamyCropAPI.loadDropRate();
        TorosamyFurnitureAPI.loadFurniture();

        int growCheckInterval = Math.max(20, ConfigUtil.mainConfig.growCheckInterval);
        new CropGrowTask().runTaskTimer(this, growCheckInterval, growCheckInterval);

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eTorosamyFarmerDelight &a成功开启喵~"));
    }

    @Override
    public void onDisable() {
        cropPlaceholder.unregister();
        instance = null;
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eTorosamyFarmerDelight &c成功关闭喵~"));
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"));
    }

    public static TorosamyFarmerDelight getInstance() {
        return instance;
    }
}
