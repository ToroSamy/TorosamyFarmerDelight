package net.torosamy.torosamyFarmerDelight.pojo.crop;

import me.clip.placeholderapi.PlaceholderAPI;
import net.torosamy.torosamyCore.item.meta.ItemLore;
import net.torosamy.torosamyCore.menu.MenuHolder;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class CropCatalog extends MenuHolder {
    private final int page;

    private static final List<Integer> fillItemSlots = List.of(
            0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17, 18, 26, 27, 35, 36, 44,
            45, 46, 47, 48, 49, 50, 51, 52, 53
    );

    public CropCatalog(int page) {
        super(CropCatalog.class.getName() + page, ConfigUtil.langConfig.defaultCatalogTitle, 54, true, fillItemSlots);
        this.page = page;
        inventory.setItem(52, ConfigUtil.mainConfig.previousPage);
        inventory.setItem(53, ConfigUtil.mainConfig.nextPage);

        register(false);
    }

    public void addCrop(Crop crop) {
        List<String> list = ConfigUtil.mainConfig.cropCatalogLore.stream()
                .map(it -> PlaceholderAPI.setPlaceholders(null, it.replace("<crop>", crop.getName())))
                .toList();

        ItemStack itemStack = crop.getFruit().getItemStack().clone();
        ItemLore.getInstance().setValue(itemStack, list);
        inventory.addItem(itemStack);
    }


    @Override
    protected void handleClick(@NonNull InventoryClickEvent event, @NonNull Player player) {
        int slot = event.getSlot();

        if (slot == 52) {
            CropCatalog menu = MenuHolder.getMenu(CropCatalog.class.getName() + (page - 1), CropCatalog.class);
            if (menu == null) {
                return;
            }
            player.openInventory(menu.inventory);
            return;
        }

        if (slot == 53) {
            CropCatalog menu = MenuHolder.getMenu(CropCatalog.class.getName() + (page + 1), CropCatalog.class);
            if (menu == null) {
                return;
            }
            player.openInventory(menu.inventory);
            return;
        }
    }

    @Override
    protected void handleCloseGUI(@NonNull InventoryCloseEvent event, @NonNull Player player) {
        return;
    }
}
