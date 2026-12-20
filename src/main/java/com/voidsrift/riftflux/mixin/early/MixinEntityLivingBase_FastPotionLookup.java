package com.voidsrift.riftflux.mixin.early;

import java.util.HashMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Short-circuits EntityLivingBase potion checks when activePotionsMap is empty, avoiding
 * Integer.valueOf(id) boxing (which allocates on the heap for modded potion IDs >= 128) and
 * HashMap hashing/probing on every rendered entity and living tick.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_FastPotionLookup {
    @Shadow
    @Final
    private HashMap activePotionsMap;

    /**
     * @author RiftFlux
     * @reason Skip Integer boxing and HashMap probing when the entity has no active potions.
     */
    @Overwrite
    public boolean isPotionActive(int potionId) {
        return !this.activePotionsMap.isEmpty()
                && this.activePotionsMap.containsKey(Integer.valueOf(potionId));
    }

    /**
     * @author RiftFlux
     * @reason Skip Integer boxing and HashMap probing when the entity has no active potions.
     */
    @Overwrite
    public boolean isPotionActive(Potion potion) {
        return !this.activePotionsMap.isEmpty()
                && this.activePotionsMap.containsKey(Integer.valueOf(potion.id));
    }

    /**
     * @author RiftFlux
     * @reason Skip Integer boxing and HashMap probing when the entity has no active potions.
     */
    @Overwrite
    public PotionEffect getActivePotionEffect(Potion potion) {
        return this.activePotionsMap.isEmpty()
                ? null
                : (PotionEffect) this.activePotionsMap.get(Integer.valueOf(potion.id));
    }
}
