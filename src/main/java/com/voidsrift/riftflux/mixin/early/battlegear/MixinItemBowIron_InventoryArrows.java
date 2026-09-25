package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryArrowEvents;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.enchantments.BaseEnchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Same entry-point repair for Battlegear's overridden iron bow. */
@Mixin(targets = {
        "mods.battlegear2.items.ItemBowIron",
        "mods.battlegear2.items.ItemBowDiamond"
}, remap = false)
@Pseudo
public abstract class MixinItemBowIron_InventoryArrows {

    @Inject(
            method = "func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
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
            method = "func_77659_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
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
