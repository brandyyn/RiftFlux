package com.voidsrift.riftflux.mixin.late.erebus;

import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Avoids Erebus GogglesClientTickHandler.onRenderTick's per-frame Potion.nightVision map lookup
 * on RenderTickEvent.END and double helmet checks on START when the player is not wearing
 * Compound Goggles or Reinforced Compound Goggles.
 */
@Pseudo
@Mixin(targets = "erebus.core.handler.GogglesClientTickHandler", remap = false)
public abstract class MixinErebusGogglesClientTickHandler_SkipIdle {

    @Unique
    private static boolean riftflux$resolved;

    @Unique
    private static Item riftflux$compoundGoggles;

    @Unique
    private static Item riftflux$reinCompoundGoggles;

    @Unique
    private boolean riftflux$appliedOnStart;

    @Unique
    private static void riftflux$ensureResolved() {
        if (riftflux$resolved) {
            return;
        }
        try {
            Class<?> modItems = Class.forName("erebus.ModItems");
            Field f1 = modItems.getField("compoundGoggles");
            Field f2 = modItems.getField("reinCompoundGoggles");
            Object i1 = f1.get(null);
            Object i2 = f2.get(null);
            if (i1 instanceof Item && i2 instanceof Item) {
                riftflux$compoundGoggles = (Item) i1;
                riftflux$reinCompoundGoggles = (Item) i2;
                riftflux$resolved = true;
            }
        } catch (Throwable ignored) {
            riftflux$resolved = true;
        }
    }

    @Inject(
            method = "onRenderTick(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$fastGogglesTick(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        if (event == null) {
            return;
        }
        if (event.phase == TickEvent.Phase.END) {
            if (!this.riftflux$appliedOnStart) {
                ci.cancel();
            } else {
                this.riftflux$appliedOnStart = false;
            }
            return;
        }
        if (event.phase != TickEvent.Phase.START) {
            ci.cancel();
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        if (player == null || player.inventory == null || player.inventory.armorInventory == null) {
            this.riftflux$appliedOnStart = false;
            ci.cancel();
            return;
        }
        ItemStack helmet = player.inventory.armorInventory[3];
        if (helmet == null) {
            this.riftflux$appliedOnStart = false;
            ci.cancel();
            return;
        }
        if (!riftflux$resolved) {
            riftflux$ensureResolved();
        }
        Item cg = riftflux$compoundGoggles;
        Item rcg = riftflux$reinCompoundGoggles;
        if (cg == null || rcg == null) {
            this.riftflux$appliedOnStart = true;
            return;
        }
        Item held = helmet.getItem();
        if (held != cg && held != rcg) {
            this.riftflux$appliedOnStart = false;
            ci.cancel();
            return;
        }
        this.riftflux$appliedOnStart = true;
    }
}
