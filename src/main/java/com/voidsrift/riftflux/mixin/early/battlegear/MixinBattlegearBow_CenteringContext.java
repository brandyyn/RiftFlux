package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.combat.BowCenteringHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the release context to Battlegear's iron and diamond bows. */
@Mixin(targets = {
        "mods.battlegear2.items.ItemBowIron",
        "mods.battlegear2.items.ItemBowDiamond"
}, remap = false)
@Pseudo
public abstract class MixinBattlegearBow_CenteringContext {

    @Redirect(
            method = "func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;func_72838_d(Lnet/minecraft/entity/Entity;)Z",
                    remap = false
            ),
            remap = false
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
            method = "func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At(value = "NEW", target = "Lnet/minecraft/entity/projectile/EntityArrow;"),
            remap = false)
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
            method = "func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("HEAD"),
            remap = false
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
            method = "func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                    + "Lnet/minecraft/entity/player/EntityPlayer;I)V",
            at = @At("RETURN"),
            remap = false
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
