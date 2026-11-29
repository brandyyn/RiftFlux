package com.voidsrift.riftflux.kimchi;

import com.voidsrift.riftflux.spawner.ItemMonsterCage;
import com.voidsrift.riftflux.spawner.MonsterCageContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
final class RenderKimchiCageItem implements IItemRenderer {
    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return (type == ItemRenderType.INVENTORY || type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON) && ItemMonsterCage.containsKimchi(stack);
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return helper == ItemRendererHelper.INVENTORY_BLOCK || helper == ItemRendererHelper.EQUIPPED_BLOCK
                || helper == ItemRendererHelper.BLOCK_3D;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        RenderBlocks blocks = (RenderBlocks) data[0];
        boolean inventory = type == ItemRenderType.INVENTORY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glPushMatrix();
        try {
            if (!inventory) {
                // Forge offsets equipped block renderers by half a block on each axis.
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                GL11.glEnable(GL11.GL_CULL_FACE);
            }

            // Forge supplies the same inventory transform and tint as the normal cage.
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, inventory ? 0.5F : 0.1F);
            GL11.glPushMatrix();
            try {
                blocks.renderBlockAsItem(MonsterCageContent.monsterCage, 0, 1.0F);
            } finally {
                GL11.glPopMatrix();
            }

            World world = Minecraft.getMinecraft().theWorld;
            long tick = world == null ? 0L : world.getTotalWorldTime();
            float phase = (tick % 4000L) * 0.13F;
            float hover = MathHelper.sin(phase) * 0.035F;
            if (inventory) {
                // Correct Forge's inventory reflection for Kimchi's culled mesh only.
                GL11.glScalef(-1.0F, 1.0F, 1.0F);
                ModelKimchi.render(-0.065D, 0.035D + hover, 0.065D, 45.0F, phase, 0.73F, tick, 0, 1.5F);
            } else {
                float yaw = type == ItemRenderType.EQUIPPED_FIRST_PERSON ? 45.0F : -135.0F;
                ModelKimchi.render(0.0D, hover, 0.0D, yaw, phase, 0.70F, tick, 0);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
