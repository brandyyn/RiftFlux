package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.combat.BowCenteringHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the exact bow stack visible while Battlegear's quiver hook creates an
 * arrow.  The hook only passes the player to arrow constructors, which is not
 * enough to distinguish its offhand bow from the normal held stack.
 */
@Mixin(targets = "mods.battlegear2.BowHookContainerClass2", remap = false)
@Pseudo
public abstract class MixinBowHookContainerClass2_CenteringContext {

    @org.spongepowered.asm.mixin.injection.Redirect(
            method = "onBowFiring(Lnet/minecraftforge/event/entity/player/ArrowLooseEvent;)V",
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
            ArrowLooseEvent event
    ) {
        if (entity instanceof EntityArrow && event != null && event.entityPlayer != null) {
            BowCenteringHelper.centerArrowIfConfigured(
                    (EntityArrow) entity,
                    event.entityPlayer,
                    event.bow);
        }
        return spawnWorld.spawnEntityInWorld(entity);
    }

    @org.spongepowered.asm.mixin.injection.Redirect(
            method = "onBowFiring(Lnet/minecraftforge/event/entity/player/ArrowLooseEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/api/quiver/IArrowContainer2;getArrowType("
                            + "Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;"
                            + "Lnet/minecraft/entity/player/EntityPlayer;F)"
                            + "Lnet/minecraft/entity/projectile/EntityArrow;"
            ),
            remap = false
    )
    private EntityArrow riftflux$centerQuiverArrow(
            mods.battlegear2.api.quiver.IArrowContainer2 container,
            ItemStack quiver,
            World world,
            EntityPlayer player,
            float charge,
            ArrowLooseEvent event
    ) {
        EntityArrow arrow = container.getArrowType(quiver, world, player, charge);
        BowCenteringHelper.centerArrowIfConfigured(
                arrow,
                player,
                event == null ? null : event.bow);
        return arrow;
    }

    @Inject(
            method = "onBowFiring(Lnet/minecraftforge/event/entity/player/ArrowLooseEvent;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void riftflux$beginBowContext(ArrowLooseEvent event, CallbackInfo ci) {
        if (event != null) {
            EntityPlayer player = event.entityPlayer;
            ItemStack bow = event.bow;
            BowCenteringHelper.setFiringBow(player, bow);
        }
    }

    @Inject(
            method = "onBowFiring(Lnet/minecraftforge/event/entity/player/ArrowLooseEvent;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void riftflux$endBowContext(ArrowLooseEvent event, CallbackInfo ci) {
        BowCenteringHelper.clearFiringBow();
    }
}
