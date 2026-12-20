package com.voidsrift.riftflux.mixin.late.pneumaticcraft;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips PneumaticCraft AreaShowManager's per-frame glPushMatrix/glTranslated/GL_TEXTURE_2D/GL_BLEND
 * toggles when no area handlers are active and the player is neither holding a GPS Tool nor wearing
 * a Pneumatic Helmet.
 */
@Pseudo
@Mixin(targets = "pneumaticCraft.client.AreaShowManager", remap = false)
public abstract class MixinAreaShowManager_SkipEmpty {

    @Shadow(remap = false)
    private Map<?, ?> showHandlers;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_GPS_TOOL;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_PNEUMATIC_HELMET;

    @Unique
    private static final boolean RIFTFLUX$READY;

    static {
        MethodHandle gps = null, helmet = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinAreaShowManager_SkipEmpty.class.getClassLoader();
            Class<?> itemss = Class.forName("pneumaticCraft.common.item.Itemss", false, cl);
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Field fGps = itemss.getField("GPSTool");
            gps = lookup.unreflectGetter(fGps).asType(MethodType.methodType(Item.class));
            Field fHelmet = itemss.getField("pneumaticHelmet");
            helmet = lookup.unreflectGetter(fHelmet).asType(MethodType.methodType(Item.class));
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$GET_GPS_TOOL = gps;
        RIFTFLUX$GET_PNEUMATIC_HELMET = helmet;
        RIFTFLUX$READY = ok;
    }

    @Inject(
            method = "renderWorldLastEvent(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyAreaShow(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$READY) {
            return;
        }
        if (this.showHandlers != null && !this.showHandlers.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc == null ? null : mc.thePlayer;
        if (player == null) {
            return;
        }
        try {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && held.getItem() == (Item) RIFTFLUX$GET_GPS_TOOL.invokeExact()) {
                return;
            }
            ItemStack armor = player.getCurrentArmor(3);
            if (armor != null && armor.getItem() == (Item) RIFTFLUX$GET_PNEUMATIC_HELMET.invokeExact()) {
                return;
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}
