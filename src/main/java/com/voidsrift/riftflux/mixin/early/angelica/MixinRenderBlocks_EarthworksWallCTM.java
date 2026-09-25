package com.voidsrift.riftflux.mixin.early.angelica;

import com.prupe.mcpatcher.ctm.CTMUtils;
import com.voidsrift.riftflux.earthworks.EarthworksBlockTypes;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes Earthworks timber connectors enter MCPatcher/Angelica's normal CTM
 * path using the live vanilla log block as the source. This preserves the
 * original Earthworks resource path while still allowing connected rules to
 * treat adjacent matching timber walls as one surface.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_EarthworksWallCTM {
    @Shadow
    public abstract IIcon getIconSafe(IIcon icon);

    @Inject(
            method = "getBlockIcon(Lnet/minecraft/block/Block;Lnet/minecraft/world/IBlockAccess;IIII)Lnet/minecraft/util/IIcon;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$resolveTimberWorldIcon(
            Block block,
            IBlockAccess access,
            int x,
            int y,
            int z,
            int side,
            CallbackInfoReturnable<IIcon> cir
    ) {
        if (!(block instanceof EarthworksBlockTypes.WallBlock)) {
            return;
        }
        EarthworksBlockTypes.WallBlock wall = (EarthworksBlockTypes.WallBlock) block;
        if (!wall.isRenderingTimberSide() || wall.getTimberLogMetadata() < 0 || access == null) {
            return;
        }
        // The wall's horizontal faces are Earthworks cap artwork.  Only the
        // vertical side faces are log surfaces and should enter CTM.
        if (side < 2) {
            return;
        }

        IIcon icon = getIconSafe(block.getIcon(access, x, y, z, side));
        cir.setReturnValue(CTMUtils.getBlockIcon(
                icon,
                wall.getTimberLogBlock(),
                new TimberWallBlockAccess(access, wall.getTimberLogBlock(), wall.getTimberLogMetadata()),
                x,
                y,
                z,
                side
        ));
    }

    @Inject(
            method = "getBlockIconFromSideAndMetadata(Lnet/minecraft/block/Block;II)Lnet/minecraft/util/IIcon;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$resolveTimberItemIcon(
            Block block,
            int side,
            int metadata,
            CallbackInfoReturnable<IIcon> cir
    ) {
        if (!(block instanceof EarthworksBlockTypes.WallBlock)) {
            return;
        }
        EarthworksBlockTypes.WallBlock wall = (EarthworksBlockTypes.WallBlock) block;
        if (!wall.isRenderingTimberSide() || wall.getTimberLogMetadata() < 0) {
            return;
        }
        // Keep inventory top/bottom faces on the original Earthworks cap;
        // CTM is only relevant to the visible vertical wall sides.
        if (side < 2) {
            return;
        }

        IIcon icon = getIconSafe(block.getIcon(side, metadata));
        cir.setReturnValue(CTMUtils.getBlockIcon(
                icon,
                wall.getTimberLogBlock(),
                side,
                wall.getTimberLogMetadata()
        ));
    }

    private static final class TimberWallBlockAccess implements IBlockAccess {
        private final IBlockAccess delegate;
        private final Block timberLogBlock;
        private final int logMetadata;

        private TimberWallBlockAccess(IBlockAccess delegate, Block timberLogBlock, int logMetadata) {
            this.delegate = delegate;
            this.timberLogBlock = timberLogBlock;
            this.logMetadata = logMetadata;
        }

        private Block getMappedBlock(int x, int y, int z) {
            Block block = delegate.getBlock(x, y, z);
            if (block instanceof EarthworksBlockTypes.WallBlock
                    && ((EarthworksBlockTypes.WallBlock) block).getTimberLogMetadata() == logMetadata) {
                return timberLogBlock;
            }
            return block;
        }

        @Override
        public Block getBlock(int x, int y, int z) {
            return getMappedBlock(x, y, z);
        }

        @Override
        public TileEntity getTileEntity(int x, int y, int z) {
            return delegate.getTileEntity(x, y, z);
        }

        @Override
        public int getLightBrightnessForSkyBlocks(int x, int y, int z, int min) {
            return delegate.getLightBrightnessForSkyBlocks(x, y, z, min);
        }

        @Override
        public int getBlockMetadata(int x, int y, int z) {
            Block original = delegate.getBlock(x, y, z);
            return original instanceof EarthworksBlockTypes.WallBlock
                    && ((EarthworksBlockTypes.WallBlock) original).getTimberLogMetadata() == logMetadata
                    ? logMetadata
                    : delegate.getBlockMetadata(x, y, z);
        }

        @Override
        public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
            return delegate.isBlockProvidingPowerTo(x, y, z, side);
        }

        @Override
        public boolean isAirBlock(int x, int y, int z) {
            return delegate.isAirBlock(x, y, z);
        }

        @Override
        public BiomeGenBase getBiomeGenForCoords(int x, int z) {
            return delegate.getBiomeGenForCoords(x, z);
        }

        @Override
        public int getHeight() {
            return delegate.getHeight();
        }

        @Override
        public boolean extendedLevelsInChunkCache() {
            return delegate.extendedLevelsInChunkCache();
        }

        @Override
        public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean _default) {
            return delegate.isSideSolid(x, y, z, side, _default);
        }
    }
}
