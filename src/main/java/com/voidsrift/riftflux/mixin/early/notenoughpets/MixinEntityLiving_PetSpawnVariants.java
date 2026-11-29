package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.notenoughpets.MooshroomVariant;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import com.voidsrift.riftflux.notenoughpets.WolfBreed;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Random wild wolf colours and brown mooshrooms for newly spawned (natural, egg, spawner) wolves and mooshrooms.
 * Wolves and mooshrooms inherit onSpawnWithEgg from EntityLiving without overriding it, so the hook is here; it runs
 * once per spawn and rejects other mobs with one type check.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_PetSpawnVariants {
    @Inject(method = "onSpawnWithEgg", at = @At("RETURN"))
    private void riftflux$spawnVariant(IEntityLivingData data, CallbackInfoReturnable<IEntityLivingData> cir) {
        Object self = this;
        if (self instanceof EntityWolf) {
            EntityWolf wolf = (EntityWolf) self;
            if (ModConfig.nepDogBreeds && ModConfig.nepWildWolfColours && !wolf.worldObj.isRemote
                    && WolfBreed.get(wolf) == PetBreeds.Dog.PALE_WOLF.ordinal()) {
                WolfBreed.set(wolf, PetBreeds.randomWildWolf(wolf.getRNG(), ModConfig.nepWildWolfNormalChance));
            }
        } else if (self instanceof EntityMooshroom) {
            EntityMooshroom mooshroom = (EntityMooshroom) self;
            if (ModConfig.nepBrownMooshrooms && !mooshroom.worldObj.isRemote
                    && mooshroom.getRNG().nextInt(100) < ModConfig.nepBrownMooshroomChance) {
                MooshroomVariant.set(mooshroom, MooshroomVariant.BROWN);
            }
        }
    }
}
