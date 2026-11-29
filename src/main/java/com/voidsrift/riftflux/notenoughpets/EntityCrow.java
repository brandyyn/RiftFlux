package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigItemRules;
import net.minecraft.world.World;

/** Crow: the parrot model with Parrot2Crow textures and calls, found in forests and snowy woods. */
public class EntityCrow extends EntityRiftBird {
    public static final int KIND = 2;

    public EntityCrow(World world) {
        super(world);
    }

    @Override
    public int birdKind() {
        return KIND;
    }

    @Override
    protected ConfigItemRules tamingItems() {
        return NepRules.crowTaming;
    }

    @Override
    protected ConfigItemRules healingItems() {
        return NepRules.crowHealing;
    }

    @Override
    protected float defaultHealAmount() {
        return ModConfig.nepCrowHealDefault;
    }

    @Override
    protected int randomVariant() {
        return PetBreeds.randomCrow(rand);
    }

    @Override
    protected EntityRiftBird createBird(World world) {
        return new EntityCrow(world);
    }

    @Override
    protected String idleSound() {
        return "riftflux:pets.crow.idle";
    }
}
