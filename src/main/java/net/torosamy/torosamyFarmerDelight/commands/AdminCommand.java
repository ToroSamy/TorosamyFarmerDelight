package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import net.torosamy.torosamyFarmerDelight.utils.ProtectionUtil;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.*;

public class AdminCommand {
    @Command(value = "farmer reload")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("重载TorosamyFarmerDelight配置文件")
    public void reloadConfig(CommandSender sender) {
        ConfigUtil.reloadConfig();

        ConfigUtil.saveDefaultFolder("Crops");
        ConfigUtil.saveDefaultFolder("Furniture");

        TorosamyCropAPI.loadCrops();
        TorosamyCropAPI.loadDropRate();
        TorosamyFurnitureAPI.loadFurniture();

        ProtectionUtil.init();

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage));
    }
}
