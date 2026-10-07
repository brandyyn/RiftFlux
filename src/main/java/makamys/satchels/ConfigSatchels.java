package makamys.satchels;

import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_DELETE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Arrays;
import java.util.regex.Pattern;

import codechicken.lib.colour.Colour;
import codechicken.lib.colour.ColourRGBA;
import com.voidsrift.riftflux.ModConfig;
import makamys.mclib.config.item.RucksackConfigHelper;

public class ConfigSatchels {
    
    private static File configFile;
    private static WatchService watcher;
    private static long lastConfigModified;
    

    public static Colour pouchBgColor;
    public static Colour satchelBgColor;
    public static int pouchBgColorRgb;
    public static int satchelBgColorRgb;
    public static SidebarTextureSource sidebarTextureSource;
    public static int topLeftCornerColor;
    public static int topRightCornerColor;
    public static int bottomLeftCornerColor;
    public static int bottomRightCornerColor;
    
    public static boolean hotSwap;
    
    public static int pouchUpgradeWeight;
    public static boolean enablePouchUpgrades;
    public static boolean enablePouchUpgradeLoot;
    
    public static boolean drawSatchel;
    public static boolean drawSatchelStrap;
    public static boolean drawLeftPouch;
    public static boolean drawRightPouch;
    
    public static boolean compatTechguns;

    public static String satchelIngredient1;
    public static String satchelIngredient2;

    public static RucksackConfigHelper rucksackHelper;
    
    public static void init() {
        configFile = new File("config/riftflux.cfg");
        reparse();
    }

    public static void shutdown() {
        closeWatchService();
        hotSwap = false;
    }
    
    public static void reload() {
        if(ModConfig.reload()) {
            reparse();
        }
    }
    
    public static void reloadIfChanged() {
        if (!hotSwap || watcher == null || configFile == null) {
            return;
        }

        {
            WatchKey key = watcher.poll();
            
            if(key != null) {
                for(WatchEvent<?> event: key.pollEvents()) {
                    if(event.context().toString().equals(configFile.getName())) {
                        long modified = configFile.lastModified();
                        if (modified != lastConfigModified) {
                            reload();
                            lastConfigModified = configFile.lastModified();
                        }
                    }
                }
                if (!key.reset()) {
                    closeWatchService();
                }
            }
        }
    }

    public static void reparse() {
        boolean enableHotSwap = ModConfig.satchelsHotSwap
                && !ModConfig.enableConfigHotReload
                && !ModConfig.postProcessConfigHotSwap;

        if (enableHotSwap) {
            hotSwap = ensureWatchService();
        } else {
            closeWatchService();
            hotSwap = false;
        }

        pouchBgColor = getColor(ModConfig.satchelsPouchBgColor, "A06540");
        satchelBgColor = getColor(ModConfig.satchelsSatchelBgColor, "A06540");
        pouchBgColorRgb = getColorInt(ModConfig.satchelsPouchBgColor, "A06540");
        satchelBgColorRgb = getColorInt(ModConfig.satchelsSatchelBgColor, "A06540");
        sidebarTextureSource = SidebarTextureSource.parse(ModConfig.satchelsSidebarTextureSource);
        topLeftCornerColor = getOptionalColor(ModConfig.satchelsTopLeftCornerColor);
        topRightCornerColor = getOptionalColor(ModConfig.satchelsTopRightCornerColor);
        bottomLeftCornerColor = getOptionalColor(ModConfig.satchelsBottomLeftCornerColor);
        bottomRightCornerColor = getOptionalColor(ModConfig.satchelsBottomRightCornerColor);
        
        pouchUpgradeWeight = ModConfig.satchelsPouchUpgradeWeight;
        enablePouchUpgrades = ModConfig.satchelsEnablePouchUpgrades;
        enablePouchUpgradeLoot = ModConfig.satchelsEnablePouchUpgradeLoot;
        
        drawSatchel = ModConfig.satchelsDrawSatchel;
        drawSatchelStrap = ModConfig.satchelsDrawSatchelStrap;
        drawLeftPouch = ModConfig.satchelsDrawLeftPouch;
        drawRightPouch = ModConfig.satchelsDrawRightPouch;
        
        satchelIngredient1 = ModConfig.satchelsIngredient1;
        satchelIngredient2 = ModConfig.satchelsIngredient2;
        
        compatTechguns = ModConfig.satchelsCompatTechguns;
        
        rucksackHelper = new RucksackConfigHelper(Arrays.asList(ModConfig.satchelsItemBlacklist));
        if (Satchels.proxy != null) Satchels.proxy.onConfigChanged();
    }
    
    private static Colour getColor(String value, String defaultValue) {
        int rgb = getColorInt(value, defaultValue);
        return new ColourRGBA((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, 0xFF);
    }

    private static int getColorInt(String value, String defaultValue) {
        Pattern colorPattern = Pattern.compile("(0x)?[0-9a-fA-F]{6}");
        String str = value == null ? defaultValue : value.trim();
        if(!colorPattern.matcher(str).matches()) {
            str = defaultValue;
        }
        str = str.replace("0x", "");
        return Integer.valueOf(str, 16);
    }

    private static int getOptionalColor(String value) {
        if (value == null || "inherit".equalsIgnoreCase(value.trim())) return -1;
        String color = value.trim();
        if (!Pattern.compile("(0x)?[0-9a-fA-F]{6}").matcher(color).matches()) return -1;
        return Integer.parseInt(color.replace("0x", ""), 16);
    }

    public enum SidebarTextureSource {
        INVENTORY,
        CHEST,
        CUSTOM;

        private static SidebarTextureSource parse(String value) {
            if ("inventory".equalsIgnoreCase(value)) {
                return INVENTORY;
            }
            if ("chest".equalsIgnoreCase(value)) {
                return CHEST;
            }
            return CUSTOM;
        }
    }
    
    private static boolean ensureWatchService() {
        if (watcher != null) {
            return true;
        }

        try {
            watcher = FileSystems.getDefault().newWatchService();
            configFile.toPath().getParent().register(watcher, ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY);
            lastConfigModified = configFile.lastModified();
            return true;
        } catch (IOException e) {
            closeWatchService();
            System.out.println("Failed to register watch service: " + e + " (" + e.getMessage() + "). Changes to the config file will not be reflected");
            return false;
        }
    }

    private static void closeWatchService() {
        WatchService current = watcher;
        watcher = null;
        if (current == null) {
            return;
        }

        try {
            current.close();
        } catch (IOException e) {
            System.out.println("Failed to close config watch service: " + e.getMessage());
        }
    }
}
