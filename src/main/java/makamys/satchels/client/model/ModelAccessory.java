package makamys.satchels.client.model;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

public abstract class ModelAccessory {
    
    protected final float DEFAULT_SCALE_MOD = 16f/24f;
    private static final float MODEL_SCALE = 0.0625F;
    
    protected final RenderPlayer rp;
    /** Accessories whose body part belongs to a foreign renderer hierarchy; drawn from the specials hook instead. */
    private final List<AccessoryModelRenderer> detached = new ArrayList<>();
    private final List<ModelRenderer> detachedParents = new ArrayList<>();
    
    public ModelAccessory(RenderPlayer rp){
        this.rp = rp;
    }

    /**
     * Attaches an accessory to a body part. Only plain vanilla parts receive it as a child: mods such as
     * Even Mo' Bends replace the biped parts with their own subclasses and cast every child to that type
     * (ClassCastException in RenderRig#children). Those parts get the accessory drawn separately in
     * {@link #renderDetached} using the part's current transform.
     */
    protected void attach(ModelRenderer parent, AccessoryModelRenderer accessory) {
        if (parent.getClass() == ModelRenderer.class) {
            parent.addChild(accessory);
        } else {
            detached.add(accessory);
            detachedParents.add(parent);
        }
    }
    
    public void preRender(RenderPlayerEvent.Specials.Pre event) {
        
    }

    protected void renderDetached() {
        for (int i = 0, n = detached.size(); i < n; i++) {
            AccessoryModelRenderer accessory = detached.get(i);
            if (accessory.isHidden || !accessory.showModel) continue;
            GL11.glPushMatrix();
            detachedParents.get(i).postRender(MODEL_SCALE);
            accessory.render(MODEL_SCALE);
            GL11.glPopMatrix();
        }
    }
    
}
