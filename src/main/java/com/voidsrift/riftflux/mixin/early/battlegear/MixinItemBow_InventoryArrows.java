package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryArrowEvents;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.enchantments.BaseEnchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Opens the vanilla bow's draw path for registered special arrows in the
 * normal inventory. ItemBow rejects anything that is not Items.arrow after it
 * posts ArrowNockEvent, so the event listener cannot repair that gate alone.
 */
@Mixin(ItemBow.class)
public abstract class MixinItemBow_InventoryArrows {

    @Inject(
            method = "onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$fireInventoryArrowOnRelease(
            ItemStack bow,
            World world,
            EntityPlayer player,
            int timeLeft,
            CallbackInfo ci
    ) {
        if (!ModConfig.battlegearInventoryArrowsEnabled
                || player == null
                || !BattlegearInventoryArrowEvents.hasInventoryArrow(player)) {
            return;
        }

        ArrowLooseEvent event = new ArrowLooseEvent(
                player,
                bow,
                bow.getItem().getMaxItemUseDuration(bow) - timeLeft);
        // Fire the selected inventory arrow before publishing the parent
        // ArrowLooseEvent. Battlegear's listener can cancel that parent while
        // it evaluates quiver state; doing the shared inventory path first
        // avoids that cancellation swallowing a valid main-inventory arrow.
        boolean handled = BattlegearInventoryArrowEvents.tryFireInventoryArrow(event);
        if (!handled && !event.isCanceled()) {
            handled = MinecraftForge.EVENT_BUS.post(event) || event.isCanceled();
        }
        if (handled) {
            // A cancelled release exits before ItemBow's RETURN injection;
            // do not leave the thread-local source selected for later shots.
            BowCenteringHelper.clearFiringBow();
            ci.cancel();
        }
    }

    @Inject(
            method = "onItemRightClick(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$allowInventoryArrowDraw(
            ItemStack bow,
            World world,
            EntityPlayer player,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (!ModConfig.battlegearInventoryArrowsEnabled
                || player == null
                || !BattlegearInventoryArrowEvents.hasInventoryArrow(player)) {
            return;
        }

        ArrowNockEvent event = new ArrowNockEvent(player, bow);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            // Forge listeners may cancel without replacing result. Preserve
            // the bow stack so a canceled probe does not make the client
            // appear to have no usable bow.
            cir.setReturnValue(event.result == null ? bow : event.result);
            return;
        }
        if (event.getResult() == cpw.mods.fml.common.eventhandler.Event.Result.DENY) {
            cir.setReturnValue(event.result);
            return;
        }

        int usage = EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowCharge, bow) * 20000;
        player.setItemInUse(bow, bow.getMaxItemUseDuration() - usage);
        cir.setReturnValue(bow);
    }
}
