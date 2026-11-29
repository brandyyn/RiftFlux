package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A black cat moves into each newly generated swamp hut together with its witch (NotEnoughPets). The witch spawn is
 * the one point where vanilla knows the hut's interior is inside the chunk being populated.
 */
@Mixin(targets = "net.minecraft.world.gen.structure.ComponentScatteredFeaturePieces$SwampHut")
public abstract class MixinSwampHut_BlackCat {
    @WrapOperation(method = "addComponentParts",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean riftflux$spawnWitchAndCat(World world, Entity witch, Operation<Boolean> original) {
        boolean spawned = original.call(world, witch);
        EntityOcelot cat = new EntityOcelot(world);
        cat.setTameSkin(PetBreeds.Cat.BLACK.ordinal());
        cat.setLocationAndAngles(witch.posX, witch.posY, witch.posZ, world.rand.nextFloat() * 360.0F, 0.0F);
        // Untamed ocelots despawn; this one belongs to the hut.
        cat.func_110163_bv();
        String[] names = ModConfig.nepSwampHutCatNames;
        if (names != null && names.length > 0) {
            String name = names[world.rand.nextInt(names.length)];
            if (name != null && !name.trim().isEmpty()) cat.setCustomNameTag(name.trim());
        }
        world.spawnEntityInWorld(cat);
        return spawned;
    }
}
