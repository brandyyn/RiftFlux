package makamys.satchels.client.model;

import makamys.satchels.ConfigSatchels;
import makamys.satchels.EntityPropertiesSatchels;
import makamys.satchels.Satchels;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;

public class ModelPouch extends ModelAccessory {
    
    public static ModelAccessory instance;
    
    private AccessoryModelRenderer pouchLeft;
    private AccessoryModelRenderer pouchRight;
    
    private ResourceLocation TEXTURE = new ResourceLocation(Satchels.MODID, "textures/models/pouch.png");
    private ResourceLocation OVERLAY_TEXTURE = new ResourceLocation(Satchels.MODID, "textures/models/pouch_overlay.png");
    
    public ModelPouch(RenderPlayer rp){
        super(rp);
        {
            pouchLeft = new AccessoryModelRenderer(rp.modelBipedMain).setTexture(TEXTURE).setOverlayTexture(OVERLAY_TEXTURE).setScaleMod(DEFAULT_SCALE_MOD);
            pouchLeft.textureWidth = pouchLeft.textureHeight = 16;
            float x0 = 8f;
            float y0 = 15;
            float z0 = -3;
            int dx = 5;
            int dy = 5;
            int dz = 2;
            
            pouchLeft.addBox(0, 0, 0, dx, dy, dz);
            pouchLeft.setRotationPoint(x0, y0, z0);
            attach(rp.modelBipedMain.bipedBody, pouchLeft);
            pouchLeft.rotateAngleY = -(float)(Math.PI / 2f);
        }
        {
            pouchRight = new AccessoryModelRenderer(rp.modelBipedMain).setTexture(TEXTURE).setOverlayTexture(OVERLAY_TEXTURE).setScaleMod(DEFAULT_SCALE_MOD);
            pouchRight.textureWidth = pouchRight.textureHeight = 16;
            float x0 = -1.5f;
            float y0 = 15;
            float z0 = 5f;
            int dx = 5;
            int dy = 5;
            int dz = 2;
            
            pouchRight.addBox(0, 0, 0, dx, dy, dz);
            pouchRight.setRotationPoint(x0, y0, z0);
            attach(rp.modelBipedMain.bipedBody, pouchRight);
            pouchRight.rotateAngleY = (float)(Math.PI);
        }
    }
    
    @Override
    public void preRender(RenderPlayerEvent.Specials.Pre event) {
        EntityPropertiesSatchels props = EntityPropertiesSatchels.fromPlayer(event.entityPlayer);
        ItemStack left = props.getLeftPouchStack();
        ItemStack right = props.getRightPouchStack();
        pouchLeft.setColor(left != null ? left.getItem().getColorFromItemStack(left, 0) : 0xFFFFFF);
        pouchRight.setColor(right != null ? right.getItem().getColorFromItemStack(right, 0) : 0xFFFFFF);
        pouchLeft.isHidden = !props.hasLeftPouch() || !ConfigSatchels.drawLeftPouch;
        pouchRight.isHidden = !props.hasRightPouch() || !ConfigSatchels.drawRightPouch;
        renderDetached();
    }
    
}
