package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryArrowEvents;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import cpw.mods.fml.common.eventhandler.Event;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.enchantments.BaseEnchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes Battlegear's offhand/weapon-slot bow use the same ordinary-inventory
 * arrow source as a mainhand bow. Battlegear's own hook only accepts vanilla
 * arrows before it consults quivers, so its event listener never reaches the
 * registered RiftExplorer/Battlegear inventory arrows by itself.
 */
@Mixin(targets = "mods.battlegear2.BowHookContainerClass2", remap = false)
@Pseudo
public abstract class MixinBowHookContainerClass2_InventoryArrows {

    @Inject(method = "onBowUse(Lnet/minecraftforge/event/entity/player/ArrowNockEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$allowInventoryArrowDraw(ArrowNockEvent event, CallbackInfo ci) {
        if (!ModConfig.battlegearInventoryArrowsEnabled
                || event == null
                || event.result == null
                || event.entityPlayer == null
                || !BattlegearInventoryArrowEvents.hasInventoryArrow(event.entityPlayer)) {
            return;
        }
        if (event.getResult() == Event.Result.DENY) {
            return;
        }

        int usage = EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowCharge, event.result) * 20000;
        event.entityPlayer.setItemInUse(event.result, event.result.getMaxItemUseDuration() - usage);
        event.setCanceled(true);
        ci.cancel();
    }

    @Inject(method = "onBowFiring(Lnet/minecraftforge/event/entity/player/ArrowLooseEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$fireInventoryArrow(ArrowLooseEvent event, CallbackInfo ci) {
        if (BattlegearInventoryArrowEvents.tryFireInventoryArrow(event)) {
            // The centering-context mixin also pushes at this method's HEAD.
            // Cancellation skips its RETURN injector, so pop that outer
            // context before aborting Battlegear's native quiver path.
            BowCenteringHelper.clearFiringBow();
            ci.cancel();
        }
    }
}
