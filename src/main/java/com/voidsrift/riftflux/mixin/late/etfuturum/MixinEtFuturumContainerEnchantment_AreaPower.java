package com.voidsrift.riftflux.mixin.late.etfuturum;

import com.voidsrift.riftflux.enchanting.AreaEnchantPower;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Area enchanting power for Et Futurum's table, which has its own container. Its fields are mod names; the handler is a
 * vanilla override, named by MCP in development and SRG in production, so both names are listed.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.inventory.ContainerEnchantment", remap = false)
public abstract class MixinEtFuturumContainerEnchantment_AreaPower {
    @Shadow
    public IInventory tableInventory;
    @Shadow
    private World world;
    @Shadow
    private int posX;
    @Shadow
    private int posY;
    @Shadow
    private int posZ;

    @Unique
    private float riftflux$areaPower = AreaEnchantPower.NOT_SCANNED;

    @Inject(method = {"onCraftMatrixChanged", "func_75130_a"}, at = @At("HEAD"), require = 1)
    private void riftflux$beginAreaPower(IInventory inventory, CallbackInfo ci) {
        if (inventory == this.tableInventory) {
            this.riftflux$areaPower = AreaEnchantPower.begin(this.world, this.posX, this.posY, this.posZ,
                    inventory.getStackInSlot(0), this.riftflux$areaPower);
        }
    }

    @Inject(method = {"onCraftMatrixChanged", "func_75130_a"}, at = @At("RETURN"), require = 1)
    private void riftflux$endAreaPower(IInventory inventory, CallbackInfo ci) {
        AreaEnchantPower.end();
    }
}
