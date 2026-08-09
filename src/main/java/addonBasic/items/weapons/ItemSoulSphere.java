/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockOre
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntitySmallFireball
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package addonBasic.items.weapons;

import addonBasic.RpgBaseAddon;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.item.ItemRpgWeapon;

public class ItemSoulSphere
extends ItemRpgWeapon {
    Random rand = new Random();

    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (entity instanceof EntityPlayer) {
            EntityPlayer other = (EntityPlayer)entity;
            other.addPotionEffect(new PotionEffect(Potion.resistance.id, 800, 1));
            stack.damageItem(2, (EntityLivingBase)player);
            return true;
        }
        return super.onLeftClickEntity(stack, player, entity);
    }

    public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase par2EntityLiving, EntityLivingBase par3EntityLiving) {
        par1ItemStack.damageItem(1, par2EntityLiving);
        EntityPlayer player = (EntityPlayer)par3EntityLiving;
        if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSALCHEMIST)) {
            int k = Item.itemRand.nextInt(5);
            switch (k) {
                case 0: {
                    par2EntityLiving.setFire(40);
                    break;
                }
                case 1: {
                    par2EntityLiving.motionY = 0.8f;
                    break;
                }
                case 3: {
                    par2EntityLiving.attackEntityFrom(DamageSource.magic, 4.0f);
                    break;
                }
            }
        }
        return false;
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        if (RpgInventoryMod.playerHasClass(par3EntityPlayer, RpgBaseAddon.CLASSALCHEMIST) && par3EntityPlayer.inventory.hasItem(Items.blaze_powder)) {
            Vec3 look = par3EntityPlayer.getLookVec();
            EntitySmallFireball ball = new EntitySmallFireball(par2World, (EntityLivingBase)par3EntityPlayer, 1.0, 1.0, 1.0);
            ball.setPosition(par3EntityPlayer.posX + look.xCoord * 1.0, par3EntityPlayer.posY + look.yCoord * 1.0 + 1.5, par3EntityPlayer.posZ + look.zCoord * 1.0);
            ball.accelerationX = look.xCoord * 0.1;
            ball.accelerationY = look.yCoord * 0.1;
            ball.accelerationZ = look.zCoord * 0.1;
            if (!par2World.isRemote) {
                par2World.spawnEntityInWorld((Entity)ball);
            }
            par1ItemStack.damageItem(1, (EntityLivingBase)par3EntityPlayer);
            if (!par3EntityPlayer.capabilities.isCreativeMode) {
                par3EntityPlayer.inventory.consumeInventoryItem(Items.blaze_powder);
            }
        }
        return par1ItemStack;
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int par7, float par8, float par9, float par10) {
        Block b;
        if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSALCHEMIST) && (b = world.getBlock(x, y, z)) instanceof BlockOre) {
            if (b.equals(Blocks.gold_ore)) {
                return true;
            }
            world.setBlockToAir(x, y, z);
            if (b.equals(Blocks.lapis_ore)) {
                world.setBlock(x, y, z, Blocks.lapis_block);
            } else {
                world.setBlock(x, y, z, Blocks.gold_ore);
            }
            world.markBlockForUpdate(x, y, z);
            stack.damageItem(5, (EntityLivingBase)player);
        }
        return true;
    }
}
