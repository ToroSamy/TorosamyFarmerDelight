package net.torosamy.torosamyFarmerDelight.utils;

import net.torosamy.torosamyCore.config.Config;
import net.torosamy.torosamyCore.config.ConfigFile;
import net.torosamy.torosamyFarmerDelight.TorosamyFarmerDelight;
import net.torosamy.torosamyFarmerDelight.config.LangConfig;
import net.torosamy.torosamyFarmerDelight.config.MainConfig;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ConfigUtil {
    private static final List<Config> configs = new ArrayList<>();

    public static final MainConfig mainConfig = new MainConfig();
    public static final LangConfig langConfig = new LangConfig();

    public static void initConfig() {
        configs.clear();
        configs.add(new Config(mainConfig, new ConfigFile(TorosamyFarmerDelight.getInstance(), "config.yml")));
        configs.add(new Config(langConfig, new ConfigFile(TorosamyFarmerDelight.getInstance(), "lang.yml")));
    }

    public static void reloadConfig() {
        for (Config config : configs) {
            config.load();
        }
    }

    public static void saveConfig() {
        for (Config config : configs) {
            config.save();
        }
    }


    public static void saveDefaultFolder(String folderName) {
        if (!mainConfig.saveDefaultConfigs) return;

        File folder = new File(TorosamyFarmerDelight.getInstance().getDataFolder(), folderName);

        String[] children = folder.list();

        if (children != null && children.length > 0) return;

        folder.mkdirs();

        for (String fileName : listBundledFiles(folderName)) {
            try {
                TorosamyFarmerDelight.getInstance().saveResource(folderName + "/" + fileName, false);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private static List<String> listBundledFiles(String folderName) {
        List<String> names = new ArrayList<>();

        try {
            URL location = TorosamyFarmerDelight.class.getProtectionDomain().getCodeSource().getLocation();
            File source = new File(location.toURI());

            if (source.isDirectory()) {
                File[] files = new File(source, folderName).listFiles();
                if (files == null) return names;

                for (File file : files) {
                    if (file.getName().endsWith(".yml")) {
                        names.add(file.getName());
                    }
                }
                return names;
            }

            try (JarFile jar = new JarFile(source)) {
                jar.stream()
                        .map(JarEntry::getName)
                        .filter(name -> name.startsWith(folderName + "/") && name.endsWith(".yml"))
                        .map(name -> name.substring(folderName.length() + 1))
                        .filter(name -> !name.contains("/"))
                        .forEach(names::add);
            }
        } catch (Exception ignored) {
        }

        return names;
    }
}
