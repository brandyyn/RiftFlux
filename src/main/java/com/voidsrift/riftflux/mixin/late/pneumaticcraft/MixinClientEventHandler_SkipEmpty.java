package com.voidsrift.riftflux.mixin.late.pneumaticcraft;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips PneumaticCraft ClientEventHandler.onWorldRender's glPushMatrix/glTranslated/iterator setup
 * when no visible player is holding a PneumaticCraft Minigun.
 */
@Pseudo
@Mixin(targets = "pneumaticCraft.client.ClientEventHandler", remap = false)
public abstract class MixinClientEventHandler_SkipEmpty {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_MINIGUN;

    static {
        MethodHandle h = null;
        try {
            ClassLoader cl = MixinClientEventHandler_SkipEmpty.class.getClassLoader();
            Class<?> itemss = Class.forName("pneumaticCraft.common.item.Itemss", false, cl);
            Field f = itemss.getField("minigun");
            h = MethodHandles.lookup().unreflectGetter(f).asType(MethodType.methodType(Item.class));
        } catch (Throwable ignored) {
        }
        RIFTFLUX$GET_MINIGUN = h;
    }

    @Inject(
            method = "onWorldRender(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipIdleMinigunRender(RenderWorldLastEvent event, CallbackInfo ci) {
        if (RIFTFLUX$GET_MINIGUN == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        try {
            Item minigun = (Item) RIFTFLUX$GET_MINIGUN.invokeExact();
            if (minigun == null) {
                return;
            }
            EntityPlayer self = mc.thePlayer;
            boolean firstPerson = mc.gameSettings != null && mc.gameSettings.thirdPersonView == 0;
            List<?> players = mc.theWorld.playerEntities;
            for (int i = 0, n = players.size(); i < n; i++) {
                Object obj = players.get(i);
                if (!(obj instanceof EntityPlayer)) {
                    continue;
                }
                EntityPlayer p = (EntityPlayer) obj;
                if (p == self && firstPerson) {
                    continue;
                }
                ItemStack held = p.getCurrentEquippedItem();
                if (held != null && held.getItem() == minigun) {
                    return;
                }
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}
