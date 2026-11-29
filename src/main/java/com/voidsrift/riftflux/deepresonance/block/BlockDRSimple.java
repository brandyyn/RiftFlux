package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** Plain module block: ore, plate block, dense glass/obsidian and the machine frame. */
public class BlockDRSimple extends Block {
    private final String texture;
    private final boolean glass;
    private final boolean placeable;
    private String glowTexture;
    /** Full-bright overlay drawn by the module ISBRH, or null. */
    public net.minecraft.util.IIcon glowIcon;

    public BlockDRSimple(Material material, String texture, float hardness, float resistance, int harvestLevel,
            SoundType sound, boolean glass, boolean placeable) {
        super(material);
        this.texture = texture;
        this.glass = glass;
        this.placeable = placeable;
        setHardness(hardness);
        setResistance(resistance);
        setStepSound(sound);
        if (harvestLevel >= 0) {
            setHarvestLevel("pickaxe", harvestLevel);
        }
        setCreativeTab(DeepResonanceContent.tab);
    }

    /** Adds an emissive overlay texture (pixels drawn at full brightness on top of the base texture). */
    public BlockDRSimple withGlow(String glowTexture) {
        this.glowTexture = glowTexture;
        return this;
    }

    @Override
    public int getRenderType() {
        return glowTexture != null ? DeepResonanceContent.renderId : super.getRenderType();
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon(DeepResonanceContent.tex(texture));
        if (glowTexture != null) {
            glowIcon = reg.registerIcon(DeepResonanceContent.tex(glowTexture));
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return !glass;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return !glass;
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return (!glass || world.getBlock(x, y, z) != this) && super.shouldSideBeRendered(world, x, y, z, side);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return placeable && super.canPlaceBlockAt(world, x, y, z);
    }
}
