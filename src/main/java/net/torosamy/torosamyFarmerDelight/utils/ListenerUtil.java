package net.torosamy.torosamyFarmerDelight.utils;


import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.listener.*;

public class ListenerUtil {
    public static void registerListener() {
        TorosamyFarmerDelight.getInstance().getServer().getPluginManager().registerEvents(new ItemListener(), TorosamyFarmerDelight.getInstance());
        TorosamyFarmerDelight.getInstance().getServer().getPluginManager().registerEvents(new CropListener(), TorosamyFarmerDelight.getInstance());
        TorosamyFarmerDelight.getInstance().getServer().getPluginManager().registerEvents(new GrassDropListener(), TorosamyFarmerDelight.getInstance());
        TorosamyFarmerDelight.getInstance().getServer().getPluginManager().registerEvents(new FurnitureListener(), TorosamyFarmerDelight.getInstance());
        TorosamyFarmerDelight.getInstance().getServer().getPluginManager().registerEvents(new CatalogClickListener(), TorosamyFarmerDelight.getInstance());
    }
}
