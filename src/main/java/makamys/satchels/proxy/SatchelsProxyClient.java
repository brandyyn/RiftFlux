package makamys.satchels.proxy;

import java.util.ArrayList;
import java.util.List;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import makamys.satchels.ConfigSatchels;
import makamys.satchels.Satchels;
import makamys.satchels.client.model.ModelPouch;
import makamys.satchels.client.model.ModelSatchel;
import makamys.satchels.compat.TConstructTabsShim;
import makamys.satchels.compat.TechgunsCompat;
import makamys.satchels.gui.GuiSatchelsInventory;
import makamys.satchels.gui.TooltippedItem;
import makamys.satchels.inventory.ContainerSatchels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

public class SatchelsProxyClient extends SatchelsProxyCommon {
    private boolean configWatcherRegistered;
    
    @Override
    public void init() {
        super.init();
        updateConfigWatcherRegistration();
    }
    
    @Override
    public void postInit() {
        super.postInit();
        if(ConfigSatchels.compatTechguns && com.voidsrift.riftflux.util.ModPresence.isLoaded("Techguns")) {
            TConstructTabsShim.postInit();
            TechgunsCompat.postInit();
        }
    }

    @Override
    public void onConfigChanged() {
        updateConfigWatcherRegistration();
        Satchels.onEquipmentChanged(Minecraft.getMinecraft().thePlayer);
    }

    private void updateConfigWatcherRegistration() {
        if (configWatcherRegistered == ConfigSatchels.hotSwap) return;
        configWatcherRegistered = ConfigSatchels.hotSwap;
        if (configWatcherRegistered) FMLCommonHandler.instance().bus().register(this);
        else FMLCommonHandler.instance().bus().unregister(this);
    }

    @Override
    public void shutdown() {
        if (configWatcherRegistered) {
            FMLCommonHandler.instance().bus().unregister(this);
            configWatcherRegistered = false;
        }
    }
    
    @SubscribeEvent
    public void postInitGui(InitGuiEvent.Post event) {
        TechgunsCompat.postInitGui(event);
    }
    
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if(ConfigSatchels.hotSwap && event.gui != null && event.gui.doesGuiPauseGame()) {
            ConfigSatchels.reloadIfChanged();
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if(event.gui != null && event.gui.getClass() == GuiInventory.class && player.inventoryContainer instanceof ContainerSatchels
                && !(event.gui instanceof GuiSatchelsInventory) && Satchels.extraSlotsEnabled(player.capabilities.isCreativeMode)){
            event.gui = new GuiSatchelsInventory(player);
        }
    }
    
    @SubscribeEvent
    public void onClientTick(ClientTickEvent event) {
        if(event.phase == TickEvent.Phase.END && ConfigSatchels.hotSwap) {
            ConfigSatchels.reloadIfChanged();
        }
    }
    
    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        if(event.itemStack.getItem() instanceof TooltippedItem) {
            List<String> linesNormal = new ArrayList<>();
            List<String> linesDetails = new ArrayList<>();
            ((TooltippedItem)event.itemStack.getItem()).getTooltips(linesNormal, linesDetails, event);
            
            event.toolTip.addAll(linesNormal);
            if (!linesDetails.isEmpty()) {
                event.toolTip.addAll(linesDetails);
            }
        }
    }
    
    // Adapted from mcft.copy.betterstorage.proxy.ClientProxy#onRenderPlayerSpecialsPre by copygirl
    @SubscribeEvent
    public void onRenderPlayerSpecialsPre(RenderPlayerEvent.Specials.Pre event) {
        if(ModelSatchel.instance == null) {
            ModelSatchel.instance = new ModelSatchel(event.renderer);
        }
        if(ModelPouch.instance == null) {
            ModelPouch.instance = new ModelPouch(event.renderer);
        }
        ModelSatchel.instance.preRender(event);
        ModelPouch.instance.preRender(event);
    }
    
}
