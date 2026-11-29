package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.minecart.MinecartInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Modern furnace cart refuelling: coal is refused once another 3600 ticks would pass 32000. Vanilla 1.7.10 keeps
 * adding fuel, and the value is saved as a short, so an overfilled cart loads back with negative fuel.
 */
@Mixin(EntityMinecartFurnace.class)
public abstract class MixinEntityMinecartFurnace_FuelCap {
    private static final int FUEL_PER_COAL = 3600;
    private static final int MAX_FUEL = 32000;

    @Shadow
    private int fuel;

    @Shadow
    public double pushX;

    @Shadow
    public double pushZ;

    @Inject(method = "interactFirst", at = @At("HEAD"), cancellable = true)
    private void riftflux$refuseOverfill(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held == null || held.getItem() != Items.coal || fuel + FUEL_PER_COAL <= MAX_FUEL) {
            return;
        }
        // Full: keep the vanilla push and event, but leave the coal in hand.
        EntityMinecartFurnace self = (EntityMinecartFurnace) (Object) this;
        if (!MinecraftForge.EVENT_BUS.post(new MinecartInteractEvent(self, player))) {
            pushX = self.posX - player.posX;
            pushZ = self.posZ - player.posZ;
        }
        cir.setReturnValue(true);
    }
}
