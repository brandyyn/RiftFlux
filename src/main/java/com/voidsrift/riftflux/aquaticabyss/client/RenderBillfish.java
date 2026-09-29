package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntityBillfish;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySwordfish;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Billfish renderer; banner and stripe markings are layered over the species texture. */
@SideOnly(Side.CLIENT)
public class RenderBillfish extends RenderAquaticCreature {
    private static final String[] BASE_TEXTURES = {
            "aquaticabyss:textures/entity/sailfish.png",
            "aquaticabyss:textures/entity/swordfish.png",
            "aquaticabyss:textures/entity/swordfish_blue.png"
    };
    private static final String BANNER_TEXTURE = "aquaticabyss:textures/entity/billfish_banner.png";
    private static final String STRIPES_TEXTURE = "aquaticabyss:textures/entity/billfish_stripes.png";
    /** Index: species * 4 + (banner ? 2 : 0) + (stripes ? 1 : 0); built on first use. */
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[BASE_TEXTURES.length * 4];

    public RenderBillfish() {
        super(new ModelBillfish());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityBillfish billfish = (EntityBillfish)entity;
        int species = billfish instanceof EntitySwordfish ? (billfish.blue ? 2 : 1) : 0;
        int index = species * 4 + (billfish.banner ? 2 : 0) + (billfish.stripes ? 1 : 0);
        ResourceLocation texture = TEXTURES[index];
        if (texture == null) {
            texture = createTexture(species, billfish.banner, billfish.stripes, index);
            TEXTURES[index] = texture;
        }
        return texture;
    }

    private static ResourceLocation createTexture(int species, boolean banner, boolean stripes, int index) {
        if (!banner && !stripes) {
            return new ResourceLocation(BASE_TEXTURES[species]);
        }
        ResourceLocation layered = new ResourceLocation("aquaticabyss", "layered/billfish_" + index);
        String[] layers = banner && stripes
                ? new String[]{BASE_TEXTURES[species], BANNER_TEXTURE, STRIPES_TEXTURE}
                : new String[]{BASE_TEXTURES[species], banner ? BANNER_TEXTURE : STRIPES_TEXTURE};
        Minecraft.getMinecraft().getTextureManager().loadTexture(layered, new LayeredTexture(layers));
        return layered;
    }
}
