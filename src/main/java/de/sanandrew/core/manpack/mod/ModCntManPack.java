/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.eventbus.EventBus
 *  com.google.common.eventbus.Subscribe
 *  cpw.mods.fml.client.FMLFileResourcePack
 *  cpw.mods.fml.client.FMLFolderResourcePack
 *  cpw.mods.fml.common.DummyModContainer
 *  cpw.mods.fml.common.LoadController
 *  cpw.mods.fml.common.ModContainer
 *  cpw.mods.fml.common.ModMetadata
 *  cpw.mods.fml.common.event.FMLConstructionEvent
 *  cpw.mods.fml.common.event.FMLInitializationEvent
 *  cpw.mods.fml.common.event.FMLInterModComms$IMCEvent
 *  cpw.mods.fml.common.event.FMLInterModComms$IMCMessage
 *  cpw.mods.fml.common.event.FMLPostInitializationEvent
 *  cpw.mods.fml.common.event.FMLPreInitializationEvent
 *  cpw.mods.fml.common.event.FMLServerStartingEvent
 *  cpw.mods.fml.common.network.NetworkRegistry
 *  cpw.mods.fml.relauncher.FMLInjectionData
 *  org.apache.commons.lang3.mutable.MutableBoolean
 *  org.apache.logging.log4j.Level
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package de.sanandrew.core.manpack.mod;

import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import cpw.mods.fml.client.FMLFileResourcePack;
import cpw.mods.fml.client.FMLFolderResourcePack;
import cpw.mods.fml.common.DummyModContainer;
import cpw.mods.fml.common.LoadController;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.ModMetadata;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.relauncher.FMLInjectionData;
import de.sanandrew.core.manpack.init.ManPackLoadingPlugin;
import java.io.File;
import java.util.Collections;
import org.apache.logging.log4j.Level;

public class ModCntManPack
extends DummyModContainer {
    public static final String MOD_CHANNEL = "sapmanpack";
    public static final int FORGE_BULD_MIN = 1448;

    public ModCntManPack() {
        super(new ModMetadata());
        ModMetadata meta = super.getMetadata();
        meta.modId = MOD_CHANNEL;
        meta.name = "SanAndreasPs Manager Pack CORE edition";
        meta.version = "2.7.2";
        meta.authorList = Collections.singletonList("SanAndreasP");
        meta.description = "A helper coremod which is needed for all my mods.";
        meta.url = "http://www.minecraftforge.net/forum/index.php/topic,2828.0.html";
        meta.screenshots = new String[0];
        meta.logoFile = "";
    }

    public boolean registerBus(EventBus bus, LoadController controller) {
        bus.register((Object)this);
        return true;
    }

    @Subscribe
    public void modConstruction(FMLConstructionEvent event) {
        if (Integer.parseInt(FMLInjectionData.data()[3].toString()) < 1448) {
            ManPackLoadingPlugin.MOD_LOG.log(Level.FATAL, "The installed version of Forge is outdated! Minimum build required is %d, installed is build %s. Either update Forge or remove this mod, it will cause problems otherwise!", new Object[]{1448, FMLInjectionData.data()[3]});
        }
        NetworkRegistry.INSTANCE.register((ModContainer)this, ((Object)((Object)this)).getClass(), null, event.getASMHarvestedData());
    }

    public File getSource() {
        return ManPackLoadingPlugin.source;
    }

    public Class<?> getCustomResourcePackClass() {
        return this.getSource().isDirectory() ? FMLFolderResourcePack.class : FMLFileResourcePack.class;
    }

}
