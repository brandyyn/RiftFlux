package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fire charge tweaks: a configurable max stack size, and (when ThrowableFireCharges is on) right-clicking in the air
 * throws a ghast fireball along the look vector with a per-player cooldown. Block clicks keep vanilla ignition through
 * onItemUse. Only registered when either tweak differs from vanilla.
 */
@Mixin(ItemFireball.class)
public abstract class MixinItemFireball_Throwable extends Item {
    /**
     * Server-side throw deadlines in total world ticks. Weak keys so logged-out players are released; the long[1]
     * holder avoids boxing since no weak primitive-valued map exists.
     */
    @Unique
    private static final Map<EntityPlayer, long[]> riftflux$nextThrowTick = new WeakHashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$setStackSize(CallbackInfo ci) {
        setMaxStackSize(ModConfig.fireChargeMaxStackSize);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!ModConfig.throwableFireCharges || world.isRemote) {
            return stack;
        }
        long now = world.getTotalWorldTime();
        long[] next = riftflux$nextThrowTick.get(player);
        if (next == null) {
            next = new long[] {Long.MIN_VALUE};
            riftflux$nextThrowTick.put(player, next);
        }
        if (now < next[0]) {
            return stack;
        }
        next[0] = now + ModConfig.fireChargeThrowCooldownTicks;

        world.playAuxSFXAtEntity(null, 1008, (int) player.posX, (int) player.posY, (int) player.posZ, 0);
        Vec3 look = player.getLookVec();
        EntityLargeFireball fireball = new EntityLargeFireball(world, player, look.xCoord, look.yCoord, look.zCoord);
        fireball.posX = player.posX + look.xCoord;
        fireball.posY = player.posY + player.getEyeHeight() + look.yCoord - 0.1D;
        fireball.posZ = player.posZ + look.zCoord;
        fireball.accelerationX = look.xCoord * 0.1D;
        fireball.accelerationY = look.yCoord * 0.1D;
        fireball.accelerationZ = look.zCoord * 0.1D;
        world.spawnEntityInWorld(fireball);
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        return stack;
    }
}
