package com.voidsrift.riftflux.notenoughpets.client;

import com.voidsrift.riftflux.notenoughpets.EntityCrow;
import com.voidsrift.riftflux.notenoughpets.EntityRiftBird;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

/** Renders parrots and crows with the 1.12 parrot model and wing flapping. */
@SideOnly(Side.CLIENT)
public class RenderRiftBird extends RenderLiving {
    public RenderRiftBird() {
        super(new ModelParrot(), 0.3F);
    }

    /** Texture of a bird kind and variant; unknown variants fall back to the first one. */
    public static ResourceLocation texture(int kind, int variant) {
        PetBreeds.Bird bird = PetBreeds.Bird.byId(variant);
        if (kind == EntityCrow.KIND) {
            return bird.crow != null ? bird.crow : PetBreeds.Bird.byId(0).crow;
        }
        return bird.parrot;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityRiftBird bird = (EntityRiftBird) entity;
        return texture(bird.birdKind(), bird.getVariant());
    }

    @Override
    protected float handleRotationFloat(EntityLivingBase living, float partialTicks) {
        EntityRiftBird bird = (EntityRiftBird) living;
        float flap = bird.oFlap + (bird.flap - bird.oFlap) * partialTicks;
        float flapSpeed = bird.oFlapSpeed + (bird.flapSpeed - bird.oFlapSpeed) * partialTicks;
        return (MathHelper.sin(flap) + 1.0F) * flapSpeed;
    }
}
