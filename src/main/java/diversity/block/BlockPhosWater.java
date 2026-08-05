/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.monster.EntityWitch
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.IIcon
 *  net.minecraft.world.World
 *  net.minecraftforge.fluids.BlockFluidClassic
 */
package diversity.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.suppliers.EnumFluid;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;

public class BlockPhosWater
extends BlockFluidClassic {
    public BlockPhosWater() {
        super(EnumFluid.phos_water.fluid, Material.water);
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
            ((EntityPlayer)entity).addPotionEffect(new PotionEffect(Potion.nightVision.id, 200, 4));
        } else if (entity instanceof EntityWitch) {
            ((EntityWitch)entity).addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 20, 1));
        }
    }

    @SideOnly(value=Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        super.randomDisplayTick(world, x, y, z, random);
        if (random.nextInt(10) == 0) {
            world.spawnParticle("smoke", (double)((float)x + random.nextFloat()), (double)((float)y + 1.1f), (double)((float)z + random.nextFloat()), 0.0, 0.0, 0.0);
        }
    }
}

