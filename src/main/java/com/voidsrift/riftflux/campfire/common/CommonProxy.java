package com.voidsrift.riftflux.campfire.common;

import org.apache.logging.log4j.Logger;

import org.apache.logging.log4j.LogManager;
import com.voidsrift.riftflux.campfire.common.blocks.CampfireBackportBlocks;
import com.voidsrift.riftflux.campfire.common.compat.CampfireBackportCompat;
import com.voidsrift.riftflux.campfire.common.recipes.CampfireBackportRecipes;
import com.voidsrift.riftflux.campfire.common.tileentity.TileEntityCampfire;
import com.voidsrift.riftflux.campfire.config.CampfireBackportConfig;
import com.voidsrift.riftflux.campfire.config.ConfigNetworkManager;
import com.voidsrift.riftflux.campfire.config.ConfigNetworkManager.SendConfigMessage;
import com.voidsrift.riftflux.campfire.config.ConfigNetworkManager.SendMixinConfigMessage;
import com.voidsrift.riftflux.campfire.util.CampfireBackportEventHandler;
import com.voidsrift.riftflux.campfire.util.Reference;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

public class CommonProxy
{

    public static Logger modlog;

    public static CampfireBackportEventHandler handler = new CampfireBackportEventHandler();

    public static SimpleNetworkWrapper simpleNetwork;

    public void preInit()
    {
        modlog = LogManager.getLogger("RiftFlux Campfires");

        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance().bus().register(handler);

        ConfigNetworkManager.getMixinsHere();
        simpleNetwork = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.CHANNEL);
        simpleNetwork.registerMessage(SendConfigMessage.Handler.class, SendConfigMessage.class, 1, Side.CLIENT);
        simpleNetwork.registerMessage(SendMixinConfigMessage.Handler.class, SendMixinConfigMessage.class, 2, Side.CLIENT);

        CampfireBackportCompat.preInit();

        CampfireBackportConfig.prepareConfig();
        CampfireBackportConfig.doConfig(10, true, true);

        CampfireBackportBlocks.preInit();

        GameRegistry.registerTileEntity(TileEntityCampfire.class, Reference.REGISTRY_DOMAIN + ":" + "campfire");
    }

    public void init()
    {
        FMLInterModComms.sendMessage("Waila", "register", Reference.MOD_PACKAGE + ".client.compat.waila.CampfireBackportWailaDataProvider.register");

        sendNEIGTNHHandler(Reference.NEI_RECIPE_ID, Reference.REGISTRY_DOMAIN + ":campfire", 65, 166, 5);
        sendNEIGTNHHandler(Reference.NEI_STATECHANGER_ID, Reference.REGISTRY_DOMAIN + ":campfire_base", 65, 166, 5);
        sendNEIGTNHHandler(Reference.NEI_SIGNALBLOCKS_ID, "minecraft:hay_block", 130, 166, 5);

        boolean extra = CampfireBackportCompat.isNetherliciousLoaded || CampfireBackportConfig.enableExtraCampfires;
        for (String neiID : new String[] { Reference.NEI_RECIPE_ID, Reference.NEI_STATECHANGER_ID, Reference.NEI_SIGNALBLOCKS_ID })
        {
            sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":campfire", 0);
            sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":campfire_base", -1);
            sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":soul_campfire", 0);
            sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":soul_campfire_base", -1);

            if (extra)
            {
                sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":foxfire_campfire", 0);
                sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":foxfire_campfire_base", -1);
                sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":shadow_campfire", 0);
                sendNEIGTNHCatalyst(neiID, Reference.REGISTRY_DOMAIN + ":shadow_campfire_base", -1);
            }
        }
    }

    public void postInit()
    {
        CampfireBackportCompat.postInit();

        CampfireBackportRecipes.postInit();
    }

    public void loadComplete()
    {
        CampfireBackportConfig.doConfig(4, true, false);
    }

    //

    /**
     * Makes campfire smoke particles.
     */
    public void generateBigSmokeParticles(World world, int x, int y, int z, int typeIndex, boolean signalFire)
    {
        ;
    }

    /**
     * Makes vanilla smoke particles above items in the campfire.
     */
    public void generateSmokeOverItems(World world, int x, int y, int z, int meta, ItemStack[] items)
    {
        ;
    }

    // NEI-GTNH compatibility

    public void sendNEIGTNHHandler(String id, String item, int height, int width, int maxRecipesPerPage)
    {
        NBTTagCompound handler = new NBTTagCompound();
        handler.setString("handler", id);
        handler.setString("handlerID", id);
        handler.setString("modId", Reference.REGISTRY_DOMAIN);
        handler.setString("modName", Reference.NAME);
        handler.setBoolean("modRequired", true);
        handler.setString("itemName", item);
        handler.setInteger("handlerHeight", height);
        handler.setInteger("handlerWidth", width);
        handler.setInteger("maxRecipesPerPage", maxRecipesPerPage);
        FMLInterModComms.sendMessage("NotEnoughItems", "registerHandlerInfo", handler);
    }

    public void sendNEIGTNHCatalyst(String id, String item, int priority)
    {
        NBTTagCompound catalyst = new NBTTagCompound();
        catalyst.setString("handler", id);
        catalyst.setString("handlerID", id);
        catalyst.setString("catalystHandlerID", id);
        catalyst.setString("modId", Reference.REGISTRY_DOMAIN);
        catalyst.setString("modName", Reference.NAME);
        catalyst.setBoolean("modRequired", true);
        catalyst.setString("itemName", item);
        catalyst.setInteger("priority", priority);
        FMLInterModComms.sendMessage("NotEnoughItems", "registerCatalystInfo", catalyst);
    }

}
