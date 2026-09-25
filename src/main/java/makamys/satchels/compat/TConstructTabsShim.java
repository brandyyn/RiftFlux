package makamys.satchels.compat;

import cpw.mods.fml.common.Loader;
import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.MinecraftForge;
import tconstruct.client.tabs.InventoryTabVanilla;
import tconstruct.client.tabs.TabRegistry;

public class TConstructTabsShim {
    
    /** Ensures TConstruct tab API is set up. */
    public static void postInit() {
        if(!com.voidsrift.riftflux.util.ModPresence.isLoaded("TConstruct") && TabRegistry.getTabList().isEmpty()) {
            TabRegistry.registerTab(new InventoryTabVanilla());
        }
        
        // These two mods unconditionally register TabRegistry at startup
        if(!com.voidsrift.riftflux.util.ModPresence.isLoaded("TConstruct") && !com.voidsrift.riftflux.util.ModPresence.isLoaded("GalacticraftCore") && !Launch.blackboard.containsKey("tconstruct.tabRegistryRegistered")) {
            MinecraftForge.EVENT_BUS.register(new TabRegistry());
            Launch.blackboard.put("tconstruct.tabRegistryRegistered", true);
        }
    }
    
}
