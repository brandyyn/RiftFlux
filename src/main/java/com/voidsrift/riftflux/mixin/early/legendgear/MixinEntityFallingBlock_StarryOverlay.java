package com.voidsrift.riftflux.mixin.early.legendgear;

import com.voidsrift.riftflux.legendgear.StarryBlockHelper;
import com.voidsrift.riftflux.legendgear.StarryBlockData;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityFallingBlock.class)
public abstract class MixinEntityFallingBlock_StarryOverlay {
    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void riftflux$restoreStarryOverlayAfterLanding(CallbackInfo ci) {
        EntityFallingBlock falling = (EntityFallingBlock) (Object) this;
        World world = falling.worldObj;
        // Only a landed block on the server matters. Checked first, and Forge data is read without creating it: this
        // runs for every falling block every tick on both sides.
        if (world == null || world.isRemote || !falling.isDead
                || ((com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor) falling).riftflux$getCustomEntityDataOrNull() == null) {
            return;
        }
        boolean hasAppliedOverlay = falling.getEntityData()
                .getBoolean(StarryBlockHelper.NBT_STARRY_FALLING);
        boolean hasTint = falling.getEntityData()
                .hasKey(StarryBlockHelper.NBT_STARRY_FALLING_TINT, 3);
        boolean hasExpiration = falling.getEntityData()
                .hasKey(StarryBlockHelper.NBT_STARRY_FALLING_EXPIRES_AT, 4);
        boolean sparkle = falling.getEntityData().getBoolean(SparkleBlockHelper.NBT_FALLING);
        boolean sparkleTinted = falling.getEntityData().hasKey(SparkleBlockHelper.NBT_FALLING_TINT, 3);
        boolean sparkleSeeded = falling.getEntityData().hasKey(SparkleBlockHelper.NBT_FALLING_VISUAL_SEED);
        if (!hasAppliedOverlay && !hasTint && !hasExpiration
                && !sparkle && !sparkleTinted && !sparkleSeeded) {
            return;
        }

        falling.getEntityData().removeTag(StarryBlockHelper.NBT_STARRY_FALLING);
        long expiration = hasExpiration
                ? falling.getEntityData().getLong(StarryBlockHelper.NBT_STARRY_FALLING_EXPIRES_AT)
                : StarryBlockData.NO_EXPIRATION;
        falling.getEntityData().removeTag(StarryBlockHelper.NBT_STARRY_FALLING_EXPIRES_AT);
        int tint = hasTint
                ? falling.getEntityData().getInteger(StarryBlockHelper.NBT_STARRY_FALLING_TINT)
                : -1;
        falling.getEntityData().removeTag(StarryBlockHelper.NBT_STARRY_FALLING_TINT);
        Block fallenBlock = falling.func_145805_f();
        int x = MathHelper.floor_double(falling.posX);
        int y = MathHelper.floor_double(falling.posY);
        int z = MathHelper.floor_double(falling.posZ);
        int targetY = world.getBlock(x, y, z) == fallenBlock
                ? y
                : y > 0 && world.getBlock(x, y - 1, z) == fallenBlock ? y - 1 : -1;
        if (targetY < 0) {
            return;
        }
        if (hasAppliedOverlay) {
            StarryBlockHelper.restoreFallingOverlay(world, x, targetY, z, expiration);
        }
        if (hasTint) {
            StarryBlockHelper.setTint(world, x, targetY, z, tint);
        }

        if (sparkle || sparkleTinted) {
            falling.getEntityData().removeTag(SparkleBlockHelper.NBT_FALLING);
            int sparkleTint = sparkleTinted
                    ? falling.getEntityData().getInteger(SparkleBlockHelper.NBT_FALLING_TINT) : -1;
            int sparkleSeed = sparkleSeeded
                    ? falling.getEntityData().getByte(SparkleBlockHelper.NBT_FALLING_VISUAL_SEED) & 15 : -1;
            falling.getEntityData().removeTag(SparkleBlockHelper.NBT_FALLING_TINT);
            falling.getEntityData().removeTag(SparkleBlockHelper.NBT_FALLING_VISUAL_SEED);
            if (sparkle) SparkleBlockHelper.decorate(world, x, targetY, z,
                    sparkleSeed < 0 ? world.rand.nextInt(16) : sparkleSeed);
            if (sparkleTinted) SparkleBlockHelper.setTint(world, x, targetY, z, sparkleTint);
        }
    }
}
