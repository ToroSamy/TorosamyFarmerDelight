package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.pojo.crop.Crop;
import net.torosamy.torosamyFarmerDelight.pojo.crop.CropCatalog;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.FurnitureCatalog;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.incendo.cloud.annotations.*;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.context.CommandInput;

import java.util.List;

public class CropCommand {
    @Command(value = "crop catalog <catalog> <player>")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("打开作物图鉴")
    public void openCropCatalogOther(CommandSender sender, @Argument(value = "catalog", suggestions = "cropCatalog")String catalogName, @Argument("player") Player player) {
        CropCatalog catalog = MenuHolder.getMenu(catalogName, CropCatalog.class);;
        if (catalog == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        player.openInventory(catalog.getInventory());
    }

    @Command(value = "crop catalog <catalog>")
    @Permission("torosamyfarmerdelight.player")
    @CommandDescription("打开作物图鉴")
    public void openCropCatalog(Player player, @Argument(value = "catalog", suggestions = "cropCatalog")String catalogName) {
        openCropCatalogOther(player, catalogName, player);
    }

    @Command(value = "crop give seed <cropName> <player> [amount]")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("获取作物种子")
    public void giveSeed(CommandSender sender, @Argument(value = "cropName", suggestions = "cropName")String cropName, @Argument("player") Player player, @Argument("amount")@Default("1")int amount) {
        Crop crop = TorosamyCropAPI.getCrop(cropName);
        if (crop == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        ItemStack itemStack = crop.getSeed().getItemStack().clone();
        itemStack.setAmount(amount);

        player.getInventory().addItem(itemStack);
    }


    @Command(value = "crop give fruit <cropName> <player> [amount]")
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

    @Command(value = "crop give stage <cropName> <player> <index> [amount]")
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

    @Suggestions("cropCatalog")
    public List<String> cropCatalog(CommandContext<CommandSender> context, CommandInput input) {
        return MenuHolder.getMenuNames(CropCatalog.class);
    }


    @Suggestions("cropName")
    public List<String> cropName(CommandContext<CommandSender> context, CommandInput input) {
        return TorosamyCropAPI.cropNames();
    }
}
