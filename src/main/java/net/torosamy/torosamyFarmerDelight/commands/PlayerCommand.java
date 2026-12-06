package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.Catalog;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class PlayerCommand {
    @Command(value = "tfd help")
    @Permission("torosamyfarmerdelight.player")
    @CommandDescription("获取插件帮助")
    public void help(CommandSender sender) {
        ConfigUtil.langConfig.help.forEach(
                it-> sender.sendMessage(MessageUtil.component(it))
        );
    }
}
