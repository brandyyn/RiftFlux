/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.IIcon
 *  net.minecraft.world.World
 *  net.minecraftforge.fluids.BlockFluidClassic
 */
package diversity.block;

import diversity.suppliers.EnumFluid;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;

public class BlockPoisonWater
extends BlockFluidClassic {
    public BlockPoisonWater() {
        super(EnumFluid.poison_water.fluid, Material.water);
    }

    public void registerBlockIcons(IIconRegister iconRegister) {
        this.getFluid().setStillIcon(iconRegister.registerIcon(this.getTextureName() + "_still"));
        this.getFluid().setFlowingIcon(iconRegister.registerIcon(this.getTextureName() + "_flow"));
    }

    public IIcon getIcon(int side, int meta) {
        return side == 0 || side == 1 ? this.getFluid().getStillIcon() : this.getFluid().getFlowingIcon();
    }

    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (entity instanceof EntityPlayer) {
            ((EntityPlayer)entity).addPotionEffect(new PotionEffect(Potion.poison.id, 200, 4));
        } else if (entity instanceof EntityLiving) {
            ((EntityLiving)entity).addPotionEffect(new PotionEffect(Potion.poison.id, 200, 4));
        }
    }
}

