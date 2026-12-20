package makamys.satchels;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import makamys.satchels.Packets.HandlerOpenContainer;
import makamys.satchels.Packets.HandlerSyncEquipment;
import makamys.satchels.Packets.MessageOpenContainer;
import makamys.satchels.Packets.MessageSyncEquipment;
import makamys.satchels.inventory.ContainerSatchels;
import makamys.satchels.proxy.SatchelsProxyClient;
import makamys.satchels.proxy.SatchelsProxyCommon;

public class Satchels
{   
    public static final String MODID = "satchels";
    public static final String VERSION = "@VERSION@";
    
    public static SatchelsProxyCommon proxy;
    
    public static SimpleNetworkWrapper networkWrapper;
    
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public static void preInit(FMLPreInitializationEvent event) {
        SatchelsItems.init();
        ConfigSatchels.init();
        makamys.satchels.compat.BaublesCompat.registerSlots();
    }
    
    public static void init(FMLInitializationEvent event)
    {
        proxy = createProxy();
        MinecraftForge.EVENT_BUS.register(proxy);
        proxy.init();
        
        networkWrapper = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        networkWrapper.registerMessage(HandlerOpenContainer.class, MessageOpenContainer.class, 0, Side.SERVER);
        networkWrapper.registerMessage(HandlerSyncEquipment.class, MessageSyncEquipment.class, 1, Side.CLIENT);
    }
    
    public static void postInit(FMLPostInitializationEvent event) {
        SatchelsItems.postInit();
        ConfigSatchels.reparse();
        proxy.postInit();
    }

    public static void shutdown() {
        if (proxy != null) proxy.shutdown();
        ConfigSatchels.shutdown();
    }

    private static SatchelsProxyCommon createProxy() {
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            return new SatchelsProxyClient();
        }
        return new SatchelsProxyCommon();
    }
    
    public static void postPlayerConstructor(EntityPlayer player) {
        player.openContainer = player.inventoryContainer = new ContainerSatchels(player); 
        onEquipmentChanged(player);
    }

    /** Called after equipment setters, inventory replacement, and synchronization finish. */
    public static void onEquipmentChanged(EntityPlayer player) {
        if (player == null || !(player.inventoryContainer instanceof ContainerSatchels)) {
            return;
        }
        EntityPropertiesSatchels props = EntityPropertiesSatchels.fromPlayer(player);
        if (props == null) {
            return; // Extended properties are registered after the player constructor.
        }
        ContainerSatchels container = (ContainerSatchels) player.inventoryContainer;
        boolean carriersChanged = props.refreshEquipmentCache();
        boolean rucksackChanged = container.refreshRucksack();
        if (carriersChanged || rucksackChanged) {
            container.redoSlots();
        }
    }

    public static void onGameTypeChanged(WorldSettings.GameType gameType, EntityPlayer player) {
        ((ContainerSatchels)player.inventoryContainer).redoSlots(extraSlotsEnabled(gameType.isCreative()));
    }

    /**
     * Satchel, pouch and rucksack slots exist outside creative, and in creative too when RiftFlux's
     * CreativeUsesSurvivalInventory gives creative players the survival inventory screen. Server and client must agree,
     * because the slot list defines the container's slot indices.
     */
    public static boolean extraSlotsEnabled(boolean creative) {
        return !creative || com.voidsrift.riftflux.ModConfig.creativeUsesSurvivalInventory;
    }
}
