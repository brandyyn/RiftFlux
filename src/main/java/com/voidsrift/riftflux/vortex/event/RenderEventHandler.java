package com.voidsrift.riftflux.vortex.event;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.vortex.client.model.item.ModelRucksack;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ItemRucksackBauble;
import com.voidsrift.riftflux.vortex.lib.helper.REHToolbeltHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.ItemHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Client-only render hooks for vortex content.
 * Currently used for the Toolbelt radial menu overlay.
 */
@SideOnly(Side.CLIENT)
public class RenderEventHandler {

    private static final ResourceLocation RUCKSACK_TEXTURE =
            new ResourceLocation("riftflux", "textures/armor/rucksack.png");
    private static final ResourceLocation RUCKSACK_OVERLAY_TEXTURE =
            new ResourceLocation("riftflux", "textures/armor/rucksack_overlay.png");

    private final REHToolbeltHelper toolbeltHelper = new REHToolbeltHelper();
    private final ModelRucksack rucksackModel = new ModelRucksack();
    Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onRenderPlayerSpecials(RenderPlayerEvent.Specials.Post event) {
        if (!ModConfig.rucksackBaubleEnabled) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = ItemRucksack.getEquippedRucksack(player);
        if (stack == null || !(stack.getItem() instanceof ItemRucksackBauble)) {
            return;
        }

        rucksackModel.isSneak = player.isSneaking();
        rucksackModel.isRiding = player.isRiding();
        rucksackModel.isChild = player.isChild();

        float partialTicks = event.partialRenderTick;
        rucksackModel.onGround = player.getSwingProgress(partialTicks);
        rucksackModel.setLivingAnimations(player, 0.0F, 0.0F, partialTicks);
        float limbSwingAmount = player.prevLimbSwingAmount
                + (player.limbSwingAmount - player.prevLimbSwingAmount) * partialTicks;
        float limbSwing = player.limbSwing - player.limbSwingAmount * (1.0F - partialTicks);
        float ageInTicks = player.ticksExisted + partialTicks;

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushClientAttrib(-1);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            rucksackModel.setColor(((ItemRucksackBauble) stack.getItem()).getColorFromItemStack(stack, 0));
            mc.getTextureManager().bindTexture(RUCKSACK_TEXTURE);
            rucksackModel.render(player, limbSwing, limbSwingAmount, ageInTicks, 0.0F, 0.0F, 0.0625F);

            rucksackModel.setColor(0xFFFFFF);
            mc.getTextureManager().bindTexture(RUCKSACK_OVERLAY_TEXTURE);
            rucksackModel.render(player, limbSwing, limbSwingAmount, ageInTicks, 0.0F, 0.0F, 0.0625F);
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
            GL11.glPopClientAttrib();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }
    
@SubscribeEvent
public void onHudPre(RenderGameOverlayEvent.Pre event) {
    // Hide the crosshair while the Toolbelt radial menu is open
    if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS && KeyEventHandler.TRMactive
            && mc.thePlayer != null && ItemHelper.hasBauble(mc.thePlayer, ModItems.toolbelt)) {
        event.setCanceled(true);
    }
}

@SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        // Only draw once per frame; ALL is the typical place for custom overlays.
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        toolbeltHelper.handleToolbeltRadialMenu(mc, event);
    }
}
