package com.voidsrift.riftflux.mixin.late.pneumaticcraft;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips PneumaticCraft HUDHandler.renderWorldLastEvent's per-frame HashMap lookup, glPushMatrix,
 * glTranslated, and glPopMatrix when the player is not wearing the Pneumatic Helmet, and caches
 * ScaledResolution inside render2D when the helmet HUD is active.
 */
@Pseudo
@Mixin(targets = "pneumaticCraft.client.render.pneumaticArmor.HUDHandler", remap = false)
public abstract class MixinHUDHandler_SkipNoHelmet {

    @Unique
    private static boolean riftflux$resolved;

    @Unique
    private static Item riftflux$pneumaticHelmet;

    @Unique
    private static Item riftflux$getHelmetItem() {
        if (!riftflux$resolved) {
            try {
                Class<?> itemss = Class.forName("pneumaticCraft.common.item.Itemss");
                Field f = itemss.getField("pneumaticHelmet");
                Object val = f.get(null);
                if (val instanceof Item) {
                    riftflux$pneumaticHelmet = (Item) val;
                    riftflux$resolved = true;
                }
            } catch (Throwable ignored) {
                riftflux$resolved = true;
            }
        }
        return riftflux$pneumaticHelmet;
    }

    @Inject(
            method = "renderWorldLastEvent(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipWithoutPneumaticHelmet(RenderWorldLastEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        if (player == null || player.inventory == null || player.inventory.armorInventory == null) {
            ci.cancel();
            return;
        }
        ItemStack helmet = player.inventory.armorInventory[3];
        if (helmet == null) {
            ci.cancel();
            return;
        }
        Item pncHelmet = riftflux$getHelmetItem();
        if (pncHelmet != null && helmet.getItem() != pncHelmet) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "render2D(F)V",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/client/Minecraft;II)Lnet/minecraft/client/gui/ScaledResolution;"
            ),
            require = 0
    )
    private ScaledResolution riftflux$cacheScaledResolution(Minecraft mc, int width, int height) {
        return ScaledResolutionCache.get(mc, width, height);
    }
}
