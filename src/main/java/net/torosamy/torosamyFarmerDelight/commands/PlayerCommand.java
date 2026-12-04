package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;

public class PlayerCommand {
    @Command(value = "tfd help")
    @Permission("torosamyfarmerdelight.help")
    @CommandDescription("获取插件帮助")
    public void help(CommandSender sender) {
        ConfigUtil.langConfig.help.forEach(
                it-> sender.sendMessage(MessageUtil.component(it))
        );
    }


}
