package net.torosamy.torosamyFarmerDelight.listener;

import net.torosamy.torosamyFarmerDelight.api.TorosamyCropAPI;
import net.torosamy.torosamyFarmerDelight.utils.ConfigUtil;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.EnumSet;
import java.util.Set;

/**
 * 打草掉种子。只监听玩家破坏方块，水流、活塞等自动化方式不会触发。
 */
public class GrassDropListener implements Listener {
    private static final Set<Material> GRASS = EnumSet.of(
            Material.SHORT_GRASS,
            Material.TALL_GRASS,
            Material.FERN,
            Material.LARGE_FERN
    );

    @EventHandler(ignoreCancelled = true)
    public void onBreakGrass(BlockBreakEvent event) {
        if (!ConfigUtil.mainConfig.grassDrop) return;

        Block block = event.getBlock();

        if (!GRASS.contains(block.getType())) return;

        // 原版创造模式破坏草不掉落
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        // 原版用剪刀掉落草本身而不是种子
        if (event.getPlayer().getInventory().getItemInMainHand().getType() == Material.SHEARS) return;

        TorosamyCropAPI.rollSeedDrop(block.getLocation());
    }
}
