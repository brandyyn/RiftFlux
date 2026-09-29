package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.combat.BowCenteringHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the same release context to a vanilla bow held in Battlegear. */
@Mixin(ItemBow.class)
public abstract class MixinItemBow_CenteringContext {

    @Redirect(
            method = "onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"
            )
    )
    private boolean riftflux$centerAtFinalSpawn(
            World spawnWorld,
            Entity entity,
            ItemStack bow,
            World releaseWorld,
            EntityPlayer player,
            int timeLeft
    ) {
        if (entity instanceof EntityArrow) {
            BowCenteringHelper.centerArrowIfConfigured((EntityArrow) entity, player, bow);
        }
        return spawnWorld.spawnEntityInWorld(entity);
    }

    @Redirect(
            method = "onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At(value = "NEW", target = "Lnet/minecraft/entity/projectile/EntityArrow;"))
    private EntityArrow riftflux$centerConstructedArrow(
            net.minecraft.world.World world,
            EntityLivingBase shooter,
            float velocity,
            ItemStack bow,
            World releaseWorld,
            EntityPlayer player,
            int timeLeft
    ) {
        EntityArrow arrow = new EntityArrow(world, shooter, velocity);
        BowCenteringHelper.centerArrowIfConfigured(
                arrow,
                shooter,
                bow);
        return arrow;
    }

    @Inject(
            method = "onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("HEAD")
    )
    private void riftflux$beginBowContext(
            ItemStack bow,
            World world,
            EntityPlayer player,
            int timeLeft,
            CallbackInfo ci
    ) {
        BowCenteringHelper.setFiringBow(player, bow);
    }

    @Inject(
            method = "onPlayerStoppedUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("RETURN")
    )
    private void riftflux$endBowContext(
            ItemStack bow,
            World world,
            EntityPlayer player,
            int timeLeft,
            CallbackInfo ci
    ) {
        BowCenteringHelper.clearFiringBow();
    }
}
