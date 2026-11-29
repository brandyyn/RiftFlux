package com.voidsrift.riftflux.occultwhispers.client;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;
import com.voidsrift.riftflux.occultwhispers.OccultPropRenderId;
import com.voidsrift.riftflux.occultwhispers.OccultSteam;
import com.voidsrift.riftflux.util.RFTessellatorCompat;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

@ThreadSafeISBRH(perThread = false)
public final class RenderOccultProps implements ISimpleBlockRenderingHandler {
    private static final double PIPE_MIN = 5.0 / 16;
    private static final double PIPE_MAX = 11.0 / 16;
    private static final ForgeDirection[] SIDES = ForgeDirection.VALID_DIRECTIONS;
    private final Block pipe = GameRegistry.findBlock("riftflux", "occultwhispers_steam_pipe");
    private final Block mine = GameRegistry.findBlock("riftflux", "occultwhispers_workshop_mine");
    private final Block banner = GameRegistry.findBlock("riftflux", "occultwhispers_war_banner");

    public static void register() {
        OccultPropRenderId.id = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new RenderOccultProps());
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderer) {
        IIcon original = renderer.overrideBlockTexture;
        try {
            if (block == pipe) {
                if (original == null) renderer.setOverrideBlockTexture(Blocks.iron_block.getIcon(1, 0));
                return pipe(world, renderer, block, x, y, z);
            }
            if (block == banner) return banner(world, renderer, block, x, y, z, original);
            if (original == null) renderer.setOverrideBlockTexture(Blocks.iron_block.getIcon(1, 0));
            if (block == mine) {
                boolean rendered = box(renderer, block, x, y, z, 3, 0, 3, 13, 2, 13);
                if (original == null) renderer.setOverrideBlockTexture(Blocks.redstone_block.getIcon(1, 0));
                return box(renderer, block, x, y, z, 6, 2, 6, 10, 3, 10) | rendered;
            }
            boolean sprung = (world.getBlockMetadata(x, y, z) & 4) != 0;
            boolean rendered = box(renderer, block, x, y, z, 3, 0, 3, 13, 1, 13);
            rendered |= box(renderer, block, x, y, z, sprung ? 6 : 2, 1, 2, sprung ? 8 : 4, sprung ? 6 : 2, 14);
            rendered |= box(renderer, block, x, y, z, sprung ? 8 : 12, 1, 2, sprung ? 10 : 14, sprung ? 6 : 2, 14);
            return rendered;
        } finally {
            renderer.overrideBlockTexture = original;
        }
    }

    private static boolean pipe(IBlockAccess world, RenderBlocks renderer, Block block, int x, int y, int z) {
        renderer.setRenderBounds(PIPE_MIN, PIPE_MIN, PIPE_MIN, PIPE_MAX, PIPE_MAX, PIPE_MAX);
        boolean rendered = renderer.renderStandardBlock(block, x, y, z);
        for (ForgeDirection side : SIDES) {
            if (!OccultSteam.canConnectPipeTo(world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ))) continue;
            renderer.setRenderBounds(side.offsetX < 0 ? 0 : side.offsetX > 0 ? PIPE_MAX : PIPE_MIN,
                    side.offsetY < 0 ? 0 : side.offsetY > 0 ? PIPE_MAX : PIPE_MIN,
                    side.offsetZ < 0 ? 0 : side.offsetZ > 0 ? PIPE_MAX : PIPE_MIN,
                    side.offsetX > 0 ? 1 : side.offsetX < 0 ? PIPE_MIN : PIPE_MAX,
                    side.offsetY > 0 ? 1 : side.offsetY < 0 ? PIPE_MIN : PIPE_MAX,
                    side.offsetZ > 0 ? 1 : side.offsetZ < 0 ? PIPE_MIN : PIPE_MAX);
            rendered |= renderer.renderStandardBlock(block, x, y, z);
        }
        return rendered;
    }

    private static boolean banner(IBlockAccess world, RenderBlocks renderer, Block block, int x, int y, int z,
            IIcon override) {
        boolean sideways = (world.getBlockMetadata(x, y, z) & 1) != 0;
        if (override == null) renderer.setOverrideBlockTexture(Blocks.planks.getIcon(1, 1));
        box(renderer, block, x, y, z, 7, 0, 7, 9, 15, 9);
        if (sideways) box(renderer, block, x, y, z, 7, 13, 3, 9, 14, 13);
        else box(renderer, block, x, y, z, 3, 13, 7, 13, 14, 9);
        renderer.overrideBlockTexture = override;
        IIcon icon = override == null ? block.getIcon(2, 0) : override;
        Tessellator tessellator = RFTessellatorCompat.current();
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_F(1, 1, 1);
        if (sideways) {
            renderer.setRenderBounds(0.5, 0, 0, 0.5, 1, 1);
            renderer.renderFaceXNeg(block, x, y, z, icon);
            renderer.renderFaceXPos(block, x, y, z, icon);
        } else {
            renderer.setRenderBounds(0, 0, 0.5, 1, 1, 0.5);
            renderer.renderFaceZNeg(block, x, y, z, icon);
            renderer.renderFaceZPos(block, x, y, z, icon);
        }
        return true;
    }

    private static boolean box(RenderBlocks renderer, Block block, int x, int y, int z,
            int x0, int y0, int z0, int x1, int y1, int z1) {
        renderer.setRenderBounds(x0 / 16.0, y0 / 16.0, z0 / 16.0, x1 / 16.0, y1 / 16.0, z1 / 16.0);
        return renderer.renderStandardBlock(block, x, y, z);
    }

    @Override public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}
    @Override public boolean shouldRender3DInInventory(int modelId) { return false; }
    @Override public int getRenderId() { return OccultPropRenderId.id; }
}
