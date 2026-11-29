package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.enchanting.RFGuiEnchantment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client side of TakeOverEnchantingTable: opens the menu matching the server's RFContainerEnchantment. The vanilla
 * method only constructs the vanilla menu, so it is replaced as a whole.
 */
@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP_EnchantTable extends EntityPlayer {
    @Shadow
    protected Minecraft mc;

    private MixinEntityPlayerSP_EnchantTable(World world) {
        super(world, null);
    }

    @Inject(method = "displayGUIEnchantment", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$openRiftFluxEnchanting(int x, int y, int z, String name, CallbackInfo ci) {
        this.mc.displayGuiScreen(new RFGuiEnchantment(this.inventory, this.worldObj, x, y, z, name));
        ci.cancel();
    }
}
