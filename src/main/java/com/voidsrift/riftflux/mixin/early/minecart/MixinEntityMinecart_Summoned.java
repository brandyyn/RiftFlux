package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.CartBaubles;
import com.voidsrift.riftflux.minecart.CartLooks;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Summoned carts vanish without drops once nobody rides them, and break into nothing. The item they came from stays
 * equipped, so dropping anything would duplicate it.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_Summoned extends Entity implements ISummonedCart {
    @Unique
    private static final String RIFTFLUX$SUMMONED_TAG = "RiftFluxSummoned";

    @Unique
    private boolean riftflux$summoned;

    /** Not saved: after a reload the cart is gone with its rider anyway. Dies with the cart, so it never leaks. */
    @Unique
    private EntityPlayer riftflux$owner;

    protected MixinEntityMinecart_Summoned(World world) {
        super(world);
    }

    @Override
    public boolean riftflux$isSummoned() {
        return riftflux$summoned;
    }

    @Override
    public void riftflux$setSummoned(boolean summoned) {
        riftflux$summoned = summoned;
    }

    @Override
    public void riftflux$setOwner(EntityPlayer owner) {
        riftflux$owner = owner;
    }

    /** The equipped cart remembers this cart's pattern and shader for the next summon. */
    @Unique
    private void riftflux$saveLooksToOwner() {
        if (riftflux$owner != null) {
            ItemStack equipped = CartBaubles.equippedCart(riftflux$owner);
            if (equipped != null) {
                CartLooks.store(equipped, CartLooks.capture((EntityMinecart) (Object) this));
            }
            riftflux$owner = null;
        }
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void riftflux$vanishWhenEmpty(CallbackInfo ci) {
        if (riftflux$summoned && riddenByEntity == null && !worldObj.isRemote) {
            riftflux$saveLooksToOwner();
            setDead();
            ci.cancel();
        }
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void riftflux$breakIntoNothing(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!riftflux$summoned) {
            return;
        }
        if (!worldObj.isRemote && !isDead && !isEntityInvulnerable()) {
            if (riddenByEntity != null) {
                riddenByEntity.mountEntity(null);
            }
            riftflux$saveLooksToOwner();
            setDead();
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "killMinecart", at = @At("HEAD"), cancellable = true)
    private void riftflux$noDrops(DamageSource source, CallbackInfo ci) {
        if (riftflux$summoned) {
            setDead();
            ci.cancel();
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$saveSummoned(NBTTagCompound tag, CallbackInfo ci) {
        if (riftflux$summoned) {
            tag.setBoolean(RIFTFLUX$SUMMONED_TAG, true);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$loadSummoned(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$summoned = tag.getBoolean(RIFTFLUX$SUMMONED_TAG);
    }
}
