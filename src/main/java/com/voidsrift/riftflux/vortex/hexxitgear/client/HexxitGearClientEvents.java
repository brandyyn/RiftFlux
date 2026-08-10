package com.voidsrift.riftflux.vortex.hexxitgear.client;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import com.voidsrift.riftflux.vortex.hexxitgear.network.PacketActivateHexxitArmor;
import com.voidsrift.riftflux.vortex.network.ModPackets;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.lwjgl.input.Keyboard;

import java.util.Map;
import java.util.WeakHashMap;

public final class HexxitGearClientEvents {
    private static final KeyBinding ACTIVATE_ARMOR = new KeyBinding(
            "key.hexxitgear.activate", Keyboard.KEY_X, "key.categories.hexxitgear");
    private static final HexxitGearClientEvents INSTANCE = new HexxitGearClientEvents();

    private final Map<AbstractClientPlayer, HexxitGearSet> appliedCapes =
            new WeakHashMap<AbstractClientPlayer, HexxitGearSet>();

    private HexxitGearClientEvents() {
    }

    public static void init() {
        ClientRegistry.registerKeyBinding(ACTIVATE_ARMOR);
        FMLCommonHandler.instance().bus().register(INSTANCE);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!(minecraft.currentScreen instanceof GuiChat)
                && ACTIVATE_ARMOR.isPressed()
                && HexxitGearSet.find(minecraft.thePlayer) != null) {
            ModPackets.instance.sendToServer(new PacketActivateHexxitArmor());
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof AbstractClientPlayer) || event.entityLiving.ticksExisted % 20 != 0) {
            return;
        }
        AbstractClientPlayer player = (AbstractClientPlayer) event.entityLiving;
        HexxitGearSet set = HexxitGearSet.find(player);
        HexxitGearSet previous = appliedCapes.get(player);
        if (set != null) {
            player.func_152121_a(
                    MinecraftProfileTexture.Type.CAPE,
                    new ResourceLocation("riftflux", "hexxitgear/cloaks/" + set.getCapeFile())
            );
            appliedCapes.put(player, set);
        } else if (previous != null) {
            appliedCapes.remove(player);
            player.func_152121_a(MinecraftProfileTexture.Type.CAPE, null);
            Minecraft.getMinecraft().func_152342_ad().func_152790_a(
                    player.getGameProfile(), player, true);
        }
    }
}
