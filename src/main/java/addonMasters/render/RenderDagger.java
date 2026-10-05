/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  org.lwjgl.opengl.GL11
 */
package addonMasters.render;

import addonMasters.RogueDaggerLunge;
import addonMasters.models.ModelDaggerR;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Timer;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.RpgItemRenderer;

public class RenderDagger
extends RpgItemRenderer {
    private static final ResourceLocation TEXTURE_DAY = new ResourceLocation("subaraki:weapons/dagger.png");
    private static final ResourceLocation TEXTURE_NIGHT = new ResourceLocation("subaraki:weapons/daggerNight.png");
    // This model-space axis maps to camera Z after the first-person rest pose.
    private static final float SWING_AXIS_X = 0.632f;
    private static final float SWING_AXIS_Y = -0.631f;
    private static final float SWING_AXIS_Z = 0.450f;
    ModelDaggerR daggerModel = new ModelDaggerR();

    @Override
    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED: {
                Entity entity = findEntity(data);
                GL11.glPushMatrix();
                this.scale = 0.9f;
                GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
                if (entity == null || entity.worldObj.isDaytime()) {
                    RenderDagger.mc.renderEngine.bindTexture(TEXTURE_DAY);
                } else {
                    RenderDagger.mc.renderEngine.bindTexture(TEXTURE_NIGHT);
                }
                GL11.glRotatef((float)-150.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)-100.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)160.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.2f, (float)-0.2f, (float)-0.45f);
                this.daggerModel.render(entity, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                Entity entity = findEntity(data);
                this.renderFirstPerson(entity, item);
                break;
            }
            case ENTITY: {
                Entity entity = findEntity(data);
                GL11.glPushMatrix();
                float scale = 1.0f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                if (entity == null || entity.worldObj.isDaytime()) {
                    RenderDagger.mc.renderEngine.bindTexture(TEXTURE_DAY);
                } else {
                    RenderDagger.mc.renderEngine.bindTexture(TEXTURE_NIGHT);
                }
                GL11.glRotatef((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.0f);
                this.daggerModel.render(entity, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
            case INVENTORY: {
                GL11.glPushMatrix();
                RenderDagger.mc.renderEngine.bindTexture(TEXTURE_DAY);
                float scale = 0.8f;
                GL11.glScalef((float)scale, (float)scale, (float)scale);
                GL11.glRotatef((float)160.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GL11.glRotatef((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GL11.glRotatef((float)0.0f, (float)0.0f, (float)1.0f, (float)1.0f);
                GL11.glTranslatef((float)-0.5f, (float)0.4f, (float)-0.1f);
                this.daggerModel.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
                GL11.glPopMatrix();
                break;
            }
        }
    }

    /** Normalize the model to Battlegear's unit-sized sheathed-item space, not its hand pose. */
    public void renderSheathed(Entity entity) {
        GL11.glPushMatrix();
        mc.renderEngine.bindTexture(entity == null || entity.worldObj.isDaytime() ? TEXTURE_DAY : TEXTURE_NIGHT);
        GL11.glRotatef(135.0F, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(0.30F, 0.30F, 0.30F);
        daggerModel.renderDaggerR(0.0625F);
        GL11.glPopMatrix();
    }


    /** Locate the living entity supplied by Forge's item-render dispatch. */
    private static Entity findEntity(Object[] data) {
        if (data == null) {
            return null;
        }
        for (Object value : data) {
            if (value instanceof Entity) {
                return (Entity)value;
            }
        }
        return null;
    }

    private void renderFirstPerson(Entity entity, ItemStack item) {
        GL11.glPushMatrix();
        this.scale = 0.9f;
        GL11.glScalef((float)this.scale, (float)this.scale, (float)this.scale);
        GL11.glTranslatef(0.0f, 0.0f, 0.25f);
        float attackOffsetX = 0.0f;
        float attackOffsetY = 0.0f;
        float attackOffsetZ = 0.0f;
        float attackRoll = 0.0f;
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)entity;
            Timer timer = ((MinecraftAccessor)RenderDagger.mc).riftflux$getTimer();
            float partialTicks = timer == null ? 0.0f : timer.renderPartialTicks;
            boolean offhand = BackhandCompat.isOffhandStack(player, item);
            float handSide = offhand ? -1.0f : 1.0f;
            float dualAttackPhase = RogueDaggerLunge.getClientDualDaggerAttackPhase(
                    player, partialTicks);
            if (dualAttackPhase >= 0.0f) {
                float slash = (float)Math.sin(dualAttackPhase * Math.PI);
                // Keep the tested inward offset and synchronized slash.
                attackOffsetX = -0.92f * slash;
                // Curve the inward sweep upward, with its highest point at center.
                attackOffsetY = 0.50f * slash * slash;
                // Keep the tested shared swing angle for both daggers.
                attackRoll = 92.0f * slash;
            } else if (!offhand) {
                // Vanilla swing progress belongs to the main hand. The paired
                // crouch slash above is the only animation shared by both daggers.
                float swingProgress = player.getSwingProgress(partialTicks);
                float vanillaSwipe = (float)Math.sin(swingProgress * Math.PI);
                float clickSwipe = RogueDaggerLunge.getClientLeftClickAttackProgress(
                        player, partialTicks);
                float swipe = Math.max(vanillaSwipe, clickSwipe);
                if (swipe > 0.0f) {
                    float inward = -handSide;
                    attackOffsetX = inward * 0.42f * swipe;
                    attackOffsetY = 0.0f;
                    attackRoll = handSide * 52.0f * swipe;
                }
            }
        }
        if (entity == null || entity.worldObj.isDaytime()) {
            RenderDagger.mc.renderEngine.bindTexture(TEXTURE_DAY);
        } else {
            RenderDagger.mc.renderEngine.bindTexture(TEXTURE_NIGHT);
        }
        // This translation precedes the pose rotations, so X stays screen-right/left.
        GL11.glTranslatef(attackOffsetX, attackOffsetY, attackOffsetZ);
        GL11.glRotatef((float)-234.0f, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glRotatef((float)-140.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)160.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        GL11.glTranslatef((float)0.82f, (float)0.76f, (float)-0.66f);
        if (attackRoll != 0.0f) {
            GL11.glRotatef(attackRoll, SWING_AXIS_X, SWING_AXIS_Y, SWING_AXIS_Z);
        }
        this.daggerModel.render(entity, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        GL11.glPopMatrix();
    }
}
