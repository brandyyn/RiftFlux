package com.voidsrift.riftflux.vortex.hexxitgear.block;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFlower;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import java.util.List;
import java.util.Random;

public class BlockVoidLotus extends BlockFlower {
    @SideOnly(Side.CLIENT)
    private IIcon voidLotusIcon;
    private final int dropChancePercent;

    public BlockVoidLotus() {
        this(ModConfig.voidLotusDropChancePercent);
    }

    protected BlockVoidLotus(int dropChancePercent) {
        super(0);
        this.dropChancePercent = Math.max(0, Math.min(100, dropChancePercent));
        setHardness(0.0F);
        setStepSound(soundTypeGrass);
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        if (dropChancePercent < 100 && random.nextInt(100) >= dropChancePercent) {
            return null;
        }
        return HexxitGearItems.voidEssence;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        voidLotusIcon = iconRegister.registerIcon(getTextureName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return voidLotusIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }
}
