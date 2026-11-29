package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.enchanting.AreaEnchantPower;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Area enchanting power for the vanilla table. The area is scanned once per open container and the result replaces the
 * vanilla ring count in MixinEnchantmentHelper_EnchantPower.
 */
@Mixin(ContainerEnchantment.class)
public abstract class MixinContainerEnchantment_AreaPower {
    @Shadow
    public IInventory tableInventory;
    @Shadow
    private World worldPointer;
    @Shadow
    private int posX;
    @Shadow
    private int posY;
    @Shadow
    private int posZ;

    @Unique
    private float riftflux$areaPower = AreaEnchantPower.NOT_SCANNED;

    @Inject(method = "onCraftMatrixChanged", at = @At("HEAD"))
    private void riftflux$beginAreaPower(IInventory inventory, CallbackInfo ci) {
        if (inventory == this.tableInventory) {
            this.riftflux$areaPower = AreaEnchantPower.begin(this.worldPointer, this.posX, this.posY, this.posZ,
                    inventory.getStackInSlot(0), this.riftflux$areaPower);
        }
    }

    @Inject(method = "onCraftMatrixChanged", at = @At("RETURN"))
    private void riftflux$endAreaPower(IInventory inventory, CallbackInfo ci) {
        AreaEnchantPower.end();
    }
}
