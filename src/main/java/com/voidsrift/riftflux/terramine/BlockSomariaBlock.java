package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Random;
import java.util.List;
import java.util.Set;

public class BlockSomariaBlock extends BlockIceRodIce {
    private static final Block.SoundType SILENT_BLOCK_SOUND = new Block.SoundType("stone", 0.0F, 1.0F) {
        @Override
        public String getBreakSound() {
            return "dig.stone";
        }

        @Override
        public String getStepResourcePath() {
            return "step.stone";
        }

        @Override
        public String func_150496_b() {
            return "dig.stone";
        }
    };

    public BlockSomariaBlock() {
        super("somaria_block", "somaria_block");
        this.setStepSound(SILENT_BLOCK_SOUND);
        this.setHardness(1.5F);
        this.setResistance(10.0F);
        this.setHarvestLevel("pickaxe", 0);
        this.setLightOpacity(255);
        this.slipperiness = 0.6F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(this, 1, PERMANENT_METADATA));
    }

    @Override
    protected Block getDropBlock() {
        return TerrariaContent.somariaBlock;
    }

    @Override
    protected boolean requiresSilkTouchToDrop() {
        return ModConfig.somariaBlockRequireSilkTouch;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        if (meta == PERMANENT_METADATA) {
            Block dropBlock = getDropBlock();
            return dropBlock == null ? null : Item.getItemFromBlock(dropBlock);
        }
        return super.getItemDropped(meta, rand, fortune);
    }

    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        if (!ModConfig.somariaBlockRequirePickaxeToDrop) {
            return true;
        }
        if (player == null) {
            return false;
        }

        ItemStack equipped = player.getCurrentEquippedItem();
        if (equipped == null || equipped.getItem() == null) {
            return false;
        }

        Set<String> toolClasses = equipped.getItem().getToolClasses(equipped);
        return toolClasses != null && toolClasses.contains("pickaxe");
    }

    @Override
    protected Block getExpireEffectBlock() {
        return TerrariaContent.somariaBlock;
    }

    @Override
    protected String getBreakSound() {
        return "riftflux:somaria_break";
    }

    @Override
    protected int getLifetimeTicks() {
        return TerrariaContent.getSomariaBlockLifetimeTicks();
    }

    @Override
    public boolean isOpaqueCube() {
        return true;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderBlockPass() {
        return 0;
    }
}
