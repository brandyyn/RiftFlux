package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Magic Powder invisible item frames: sprinkling powder on a frame toggles the vanilla invisibility flag, which is
 * already synced through the entity flags DataWatcher entry. Vanilla does not save that flag, so it is persisted here.
 * The frame itself is hidden by MixinRenderItemFrame_InvisibleFrame while its item still renders.
 */
@Mixin(EntityItemFrame.class)
public abstract class MixinEntityItemFrame_InvisibleFrame {
    @Unique
    private static final String riftflux$INVISIBLE_TAG = "RiftFluxInvisibleFrame";

    @Inject(method = "interactFirst", at = @At("HEAD"), cancellable = true)
    private void riftflux$toggleInvisible(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (!MagicPowderBlockHelper.isMagicPowder(player.getCurrentEquippedItem())) {
            return;
        }
        EntityItemFrame self = (EntityItemFrame) (Object) this;
        cir.setReturnValue(Boolean.TRUE);
        if (self.worldObj.isRemote) {
            return;
        }
        self.setInvisible(!self.isInvisible());
        self.worldObj.playSoundAtEntity(self, "random.fizz", 0.7F, 1.2F);
        MagicPowderBlockHelper.consume(player);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$writeInvisible(NBTTagCompound tag, CallbackInfo ci) {
        if (((EntityItemFrame) (Object) this).isInvisible()) {
            tag.setBoolean(riftflux$INVISIBLE_TAG, true);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$readInvisible(NBTTagCompound tag, CallbackInfo ci) {
        if (tag.getBoolean(riftflux$INVISIBLE_TAG)) {
            ((EntityItemFrame) (Object) this).setInvisible(true);
        }
    }
}
