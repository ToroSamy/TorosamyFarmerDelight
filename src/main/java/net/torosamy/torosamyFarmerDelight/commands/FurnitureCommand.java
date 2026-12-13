package net.torosamy.torosamyFarmerDelight.commands;

import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyCore.utils.MessageUtil;
import net.torosamy.torosamyFarmerDelight.api.TorosamyFurnitureAPI;
import net.torosamy.torosamyFarmerDelight.pojo.furniture.Furniture;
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

public class FurnitureCommand {
    @Command(value = "furniture catalog <catalog> <player>")
    @Permission("torosamyfarmerdelight.admin")
    @CommandDescription("打开家具图鉴")
    public void openFurnitureCatalogOther(CommandSender sender, @Argument(value = "catalog", suggestions = "furnitureCatalog")String catalogName, @Argument("player") Player player) {
        FurnitureCatalog catalog = MenuHolder.getMenu(catalogName, FurnitureCatalog.class);
        if (catalog == null) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.customNotFound));
            return;
        }

        player.openInventory(catalog.getInventory());
    }

    @Command(value = "furniture catalog <catalog>")
    @Permission("torosamyfarmerdelight.player")
    @CommandDescription("打开家具图鉴")
    public void openFurnitureCatalog(Player player, @Argument(value = "catalog", suggestions = "furnitureCatalog")String catalogName) {
        openFurnitureCatalogOther(player, catalogName, player);
    }

    @Command(value = "furniture give <furniture> <player> [amount]")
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

    @Suggestions("furnitureCatalog")
    public List<String> furnitureCatalog(CommandContext<CommandSender> context, CommandInput input) {
        return MenuHolder.getMenuNames(FurnitureCatalog.class);
    }


    @Suggestions("furniture")
    public List<String> furniture(CommandContext<CommandSender> context, CommandInput input) {
        return TorosamyFurnitureAPI.furnitureNames();
    }
}
