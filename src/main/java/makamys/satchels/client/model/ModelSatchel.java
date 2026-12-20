package makamys.satchels.client.model;

import java.util.Arrays;

import makamys.satchels.ConfigSatchels;
import makamys.satchels.EntityPropertiesSatchels;
import makamys.satchels.Satchels;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;

public class ModelSatchel extends ModelAccessory {
    
    public static ModelAccessory instance;
    AccessoryModelRenderer satchel;
    AccessoryModelRenderer strap;
    AccessoryModelRenderer satchelChestplate;
    AccessoryModelRenderer strapChestplate;
    
    private static final ResourceLocation TEXTURE = new ResourceLocation(Satchels.MODID, "textures/models/satchel.png");
    private static final ResourceLocation OVERLAY_TEXTURE = new ResourceLocation(Satchels.MODID, "textures/models/satchel_overlay.png");
    
    public ModelSatchel(RenderPlayer rp){
        super(rp);
        
        for(AccessoryModelRenderer amr : Arrays.asList(
                satchel = new AccessoryModelRenderer(rp.modelBipedMain),
                satchelChestplate = new AccessoryModelRenderer(rp.modelArmorChestplate)))
        {
            amr.setTexture(TEXTURE)
                    .setOverlayTexture(OVERLAY_TEXTURE)
                    .setScaleMod(DEFAULT_SCALE_MOD * (amr == satchelChestplate ? 1.2f : 1f));
            amr.textureWidth = amr.textureHeight = 32;
            float x0 = -7.5f;
            float y0 = 13;
            float z0 = 4;
            int dx = 8;
            int dy = 7;
            int dz = 2;
            
            amr.addBox(0, 0, 0, dx, dy, dz);
            amr.setRotationPoint(x0, y0, z0);
            attach((amr == satchelChestplate ? rp.modelArmorChestplate : rp.modelBipedMain).bipedBody, amr);
            amr.rotateAngleZ = 0.05f;
            amr.rotateAngleY = (float)(Math.PI / 2f);
        }
        for(AccessoryModelRenderer amr : Arrays.asList(
                strap = new AccessoryModelRenderer(rp.modelBipedMain, 0, 9),
                strapChestplate = new AccessoryModelRenderer(rp.modelArmorChestplate, 0, 9)))
        {
            amr.setTexture(TEXTURE)
                    .setOverlayTexture(OVERLAY_TEXTURE)
                    .setScaleMod(DEFAULT_SCALE_MOD * (amr == strapChestplate ? 1.2f : 1f) * 1.001f);
            amr.textureWidth = amr.textureHeight = 32;
            float x0 = 7.5f;
            float y0 = -0.1f;
            float z0 = -4;
            int dx = 8;
            int dy = 19;
            int dz = 1;
            
            amr.addBox(0, 0, 0, dx, dy, dz);
            amr.setRotationPoint(x0-0.2f, y0+0.4f, z0);
            attach((amr == strapChestplate ? rp.modelArmorChestplate : rp.modelBipedMain).bipedBody, amr);
            amr.rotateAngleY = -(float)(Math.PI / 2f);
            amr.rotateAngleZ = 0.75f;
        }
    }

    @Override
    public void preRender(RenderPlayerEvent.Specials.Pre event) {
        boolean hasChestplate = event.entityPlayer.getCurrentArmor(2) != null;
        EntityPropertiesSatchels props = EntityPropertiesSatchels.fromPlayer(event.entityPlayer);
        ItemStack stack = props.getSatchelStack();
        boolean draw = stack != null;
        int color = stack != null ? stack.getItem().getColorFromItemStack(stack, 0) : 0xFFFFFF;
        for(ModelRenderer amr : Arrays.asList(satchel, strap, satchelChestplate, strapChestplate)) {
            ((AccessoryModelRenderer)amr).setColor(color);
            boolean sizeOk = (!hasChestplate && (amr == satchel || amr == strap)) || (hasChestplate && (amr == satchelChestplate || amr == strapChestplate));
            amr.showModel = draw && sizeOk && (amr == satchel ? ConfigSatchels.drawSatchel : (ConfigSatchels.drawSatchel && ConfigSatchels.drawSatchelStrap));
            amr.offsetY = hasChestplate ? -0.08f : 0f;
        }
        renderDetached();
    }
    
}
