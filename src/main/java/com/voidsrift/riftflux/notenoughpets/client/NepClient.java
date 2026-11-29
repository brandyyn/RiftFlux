package com.voidsrift.riftflux.notenoughpets.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.notenoughpets.EntityCrow;
import com.voidsrift.riftflux.notenoughpets.EntityParrot;
import com.voidsrift.riftflux.notenoughpets.ShoulderBirds;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

/** Client registration for parrots and crows, and the birds drawn on players' shoulders. */
@SideOnly(Side.CLIENT)
public final class NepClient {
    private static final float MODEL_SCALE = 0.0625F;

    private NepClient() {
    }

    public static void init() {
        RenderRiftBird renderer = new RenderRiftBird();
        RenderingRegistry.registerEntityRenderingHandler(EntityParrot.class, renderer);
        RenderingRegistry.registerEntityRenderingHandler(EntityCrow.class, renderer);
        if (ModConfig.nepShoulderPerching) {
            MinecraftForge.EVENT_BUS.register(new ShoulderRenderer());
        }
    }

    /**
     * Draws perched birds in the player model's space, like 1.12's shoulder layer. Specials.Post runs inside the
     * player model transform, so the same offsets apply and other players need no extra positioning.
     */
    public static final class ShoulderRenderer {
        private final ModelParrot model = new ModelParrot();

        @SubscribeEvent
        public void onSpecials(RenderPlayerEvent.Specials.Post event) {
            EntityPlayer player = event.entityPlayer;
            ShoulderBirds data = ShoulderBirds.get(player);
            if (data == null || !data.hasBirds()) return;
            float partial = event.partialRenderTick;
            float bodyYaw = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * partial;
            float headYaw = player.prevRotationYawHead + (player.rotationYawHead - player.prevRotationYawHead) * partial;
            float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partial;
            float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - partial);
            float limbAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partial;
            if (data.leftKind() != 0) {
                render(player, data.leftKind(), data.leftVariant(), data.leftChild(), true, limbSwing, limbAmount, headYaw - bodyYaw, pitch);
            }
            if (data.rightKind() != 0) {
                render(player, data.rightKind(), data.rightVariant(), data.rightChild(), false, limbSwing, limbAmount, headYaw - bodyYaw, pitch);
            }
        }

        private void render(EntityPlayer player, int kind, int variant, boolean child, boolean left, float limbSwing, float limbAmount,
                float headYaw, float pitch) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(RenderRiftBird.texture(kind, variant));
            GL11.glPushMatrix();
            GL11.glTranslatef(left ? 0.4F : -0.4F, player.isSneaking() ? -1.3F : -1.5F, 0.0F);
            model.isChild = child;
            model.renderOnShoulder(limbSwing, limbAmount, headYaw, pitch, MODEL_SCALE);
            GL11.glPopMatrix();
        }
    }
}
