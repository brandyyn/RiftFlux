package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.OcelotKittens;
import com.voidsrift.riftflux.notenoughpets.OcelotRules;
import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wild ocelot and stray cat options (OcelotBehaviour): configurable kittens on spawn, configurable prey, wild
 * breeding and fighting back. Registered only when OcelotBehaviour is on.
 */
@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot_WildBehaviour extends EntityTameable implements OcelotKittens {
    /** Set on spawn; the kittens are spawned on the next AI tick so they copy a breed set after onSpawnWithEgg. */
    @Unique
    private boolean riftflux$pendingKittens;

    private MixinEntityOcelot_WildBehaviour(World world) {
        super(world);
    }

    @Redirect(method = "<init>", at = @At(value = "NEW", target = "net/minecraft/entity/ai/EntityAIAvoidEntity"))
    private EntityAIAvoidEntity riftflux$waryAvoid(EntityCreature creature, Class<?> avoid, float distance, double far, double near) {
        return new OcelotRules.WaryAvoid(creature, avoid, distance, far, near);
    }

    @Redirect(method = "<init>", at = @At(value = "NEW", target = "net/minecraft/entity/ai/EntityAITargetNonTamed"))
    private EntityAITargetNonTamed riftflux$preyTarget(EntityTameable tameable, Class<?> prey, int chance, boolean visible) {
        return new OcelotRules.PreyTarget((EntityOcelot) tameable);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$fightBack(World world, CallbackInfo ci) {
        targetTasks.addTask(2, new OcelotRules.WildRetaliate((EntityOcelot) (Object) this));
    }

    /** Replaces the vanilla 1-in-7 pair of kittens with the configured chance and count. */
    @Redirect(method = "onSpawnWithEgg", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"))
    private int riftflux$noVanillaKittens(Random random, int bound) {
        return 1;
    }

    @Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
    private void riftflux$queueKittens(IEntityLivingData data, CallbackInfoReturnable<IEntityLivingData> cir) {
        riftflux$scheduleKittens();
    }

    @Override
    public void riftflux$scheduleKittens() {
        if (!worldObj.isRemote && !isChild()) riftflux$pendingKittens = true;
    }

    @Inject(method = "updateAITick", at = @At("HEAD"))
    private void riftflux$spawnKittens(CallbackInfo ci) {
        if (!riftflux$pendingKittens) return;
        riftflux$pendingKittens = false;
        EntityOcelot self = (EntityOcelot) (Object) this;
        if (self.isTamed()) return;
        int kittens = OcelotRules.rollKittens(self);
        for (int i = 0; i < kittens; i++) {
            EntityOcelot kitten = new EntityOcelot(worldObj);
            kitten.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
            kitten.setGrowingAge(-24000);
            kitten.setTameSkin(self.getTameSkin());
            if (isNoDespawnRequired()) kitten.func_110163_bv();
            worldObj.spawnEntityInWorld(kitten);
        }
    }

    @Inject(method = "canMateWith", at = @At("HEAD"), cancellable = true)
    private void riftflux$wildBreeding(EntityAnimal other, CallbackInfoReturnable<Boolean> cir) {
        if (isTamed() || other == (Object) this || !(other instanceof EntityOcelot)) return;
        EntityOcelot self = (EntityOcelot) (Object) this;
        EntityOcelot mate = (EntityOcelot) other;
        if (!mate.isTamed() && OcelotRules.breedsWild(self) && isInLove() && mate.isInLove()) {
            cir.setReturnValue(true);
        }
    }
}
