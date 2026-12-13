package net.torosamy.torosamyFarmerDelight.utils;


import net.torosamy.torosamyCore.commands.CommandManager;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.commands.AdminCommand;
import net.torosamy.torosamyFarmerDelight.commands.CropCommand;
import net.torosamy.torosamyFarmerDelight.commands.FurnitureCommand;
import net.torosamy.torosamyFarmerDelight.commands.PlayerCommand;

public class CommandUtil {
    private static final CommandManager commandManager = new CommandManager(TorosamyFarmerDelight.getInstance());

    public static final AdminCommand ADMIN_COMMAND = new AdminCommand();
    public static final PlayerCommand PLAYER_COMMAND = new PlayerCommand();
    public static final CropCommand CROP_COMMAND = new CropCommand();
    public static final FurnitureCommand FURNITURE_COMMAND = new FurnitureCommand();

    public static void registerCommand() {
        commandManager.annotationParser.parse(PLAYER_COMMAND);
        commandManager.annotationParser.parse(ADMIN_COMMAND);
        commandManager.annotationParser.parse(CROP_COMMAND);
        commandManager.annotationParser.parse(FURNITURE_COMMAND);
    }
}
