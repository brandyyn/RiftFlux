package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.spawning.CurseCapHolder;
import gravestone.core.GSPotion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mirrors Curse for spawners, natural mob caps and client fog.
 * NBT load and the client removal packet bypass the usual potion callbacks.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_CurseCapFlag implements CurseCapHolder {
    @Unique private boolean riftflux$cursed;

    @Shadow
    public abstract boolean isPotionActive(Potion potion);

    @Override
    public boolean riftflux$isCursed() {
        return this.riftflux$cursed;
    }

    @Inject(method = "onNewPotionEffect", at = @At("TAIL"))
    private void riftflux$curseAdded(PotionEffect effect, CallbackInfo ci) {
        Potion curse = GSPotion.curse;
        if ((Object) this instanceof EntityPlayer && curse != null && effect.getPotionID() == curse.id) {
            this.riftflux$cursed = true;
        }
    }

    @Inject(method = "onFinishedPotionEffect", at = @At("TAIL"))
    private void riftflux$curseEnded(PotionEffect effect, CallbackInfo ci) {
        Potion curse = GSPotion.curse;
        if (curse != null && effect.getPotionID() == curse.id) {
            this.riftflux$cursed = false;
        }
    }

    // Forge strips this packet-only method from the dedicated-server class.
    @Inject(method = "removePotionEffectClient", at = @At("TAIL"), require = 0)
    private void riftflux$curseRemovedByPacket(int potionId, CallbackInfo ci) {
        if (this.riftflux$cursed && potionId == GSPotion.curse.id) {
            this.riftflux$cursed = false;
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$curseLoaded(NBTTagCompound tag, CallbackInfo ci) {
        Potion curse = GSPotion.curse;
        this.riftflux$cursed = (Object) this instanceof EntityPlayer && curse != null && this.isPotionActive(curse);
    }
}
