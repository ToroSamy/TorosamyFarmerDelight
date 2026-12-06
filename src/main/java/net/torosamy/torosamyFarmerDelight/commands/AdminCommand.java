package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.Catalog;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import net.torosamy.torosamyFarmerDelight.utils.ProtectionUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminCommand {
    @Command(value = "tfd reload")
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

        sender.sendMessage(MessageUtil.format(ConfigUtil.langConfig.reloadMessage));
    }

    @Command(value = "tfd give seed <cropName> <player> [amount]")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("获取作物种子")
    public void giveSeed(CommandSender sender, @Argument(value = "cropName", suggestions = "cropName")String cropName, @Argument("player")Player player, @Argument("amount")@Default("1")int amount) {
        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        ItemStack itemStack = crop.getSeed().getItemStack().clone();
        itemStack.setAmount(amount);

        player.getInventory().addItem(itemStack);
    }

    @Command(value = "tfd give furniture <furniture> <player> [amount]")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("获取家具")
    public void giveFurniture(CommandSender sender, @Argument(value = "furniture", suggestions = "furniture")String furnitureName, @Argument("player")Player player, @Argument("amount")@Default("1")int amount) {
        Furniture furniture = TorosamyFurnitureAPI.getFurniture(furnitureName);
        if (furniture == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        ItemStack itemStack = furniture.getItemStack().clone();
        itemStack.setAmount(amount);

        player.getInventory().addItem(itemStack);
    }



    @Command(value = "tfd give fruit <cropName> <player> [amount]")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("获取作物果实")
    public void giveFruit(CommandSender sender, @Argument(value = "cropName", suggestions = "cropName")String cropName, @Argument("player")Player player, @Argument("amount")@Default("1")int amount) {
        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        ItemStack itemStack = crop.getFruit().getItemStack().clone();
        itemStack.setAmount(amount);

        player.getInventory().addItem(itemStack);
    }

    @Command(value = "tfd give stage <cropName> <player> <index> [amount]")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("获取作物生长阶段模型")
    public void giveStage(CommandSender sender, @Argument(value = "cropName", suggestions = "cropName")String cropName, @Argument("player")Player player, @Argument("amount")@Default("1")int amount, @Argument("index")int index) {
        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        if (index > crop.getMaxStageIndex()) {
            index = crop.getMaxStageIndex();
        }

        if (index < 0) {
            index = 0;
        }
        ItemStack itemStack = crop.getStageByIndex(index).getItemStack().clone();
        itemStack.setAmount(amount);

        player.getInventory().addItem(itemStack);
    }


    @Command(value = "tfd catalog <catalog> <player>")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("打开图鉴")
    public void openCatalog(CommandSender sender, @Argument(value = "catalog", suggestions = "catalog")String catalogName, @Argument("player") Player player) {
        Catalog catalog = TorosamyFurnitureAPI.getCatalog(catalogName);
        if (catalog == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        player.openInventory(catalog.getInventory());
    }

    @Suggestions("catalog")
    public List<String> catalog(CommandContext<CommandSender> context, CommandInput input) {
        return MenuHolder.getMenuNames(Catalog.class);
    }

    @Suggestions("cropName")
    public List<String> cropName(CommandContext<CommandSender> context, CommandInput input) {
        return TorosamyCropAPI.cropNames();
    }

    @Suggestions("furniture")
    public List<String> furniture(CommandContext<CommandSender> context, CommandInput input) {
        return TorosamyFurnitureAPI.furnitureNames();
    }
}
