/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.monster.EntityZombie
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.world.World
 */
package addonDread.items;

import addonDread.RpgDreadAddon;
import addonDread.minions.EntityMinionS;
import addonDread.minions.EntityMinionZ;
import addonDread.minions.IMinion;
import addonDread.packets.PacketSpawnMinion;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.ItemRpgSword;

public class ItemNecroSkull
extends ItemRpgSword {
    public ItemNecroSkull(Item.ToolMaterial par2EnumToolMaterial) {
        super(par2EnumToolMaterial);
        this.maxStackSize = 1;
    }

    public boolean hitEntity(ItemStack par1ItemStack, EntityLivingBase mob, EntityLivingBase player) {
        if (player instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer)player;
            World world = p.worldObj;
            if (!world.isRemote) {
                ItemStack weapon = p.getCurrentEquippedItem();
                PlayerRpgInventory.get(p);
                if (weapon != null && weapon.getItem().equals(RpgDreadAddon.necroSkull) && RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECRO)) {
                    if (mob.getClass() == EntityZombie.class) {
                        EntityMinionZ var4 = new EntityMinionZ(world, p);
                        var4.setPosition(mob.posX, mob.posY, mob.posZ);
                        for (int i = 0; i < 5; ++i) {
                            ItemStack stack = mob.getEquipmentInSlot(i);
                            if (stack == null) continue;
                            var4.setCurrentItemOrArmor(i, stack);
                        }
                        mob.setDead();
                        world.spawnEntityInWorld((Entity)var4);
                        var4.setTamed(true);
                        var4.func_152115_b(p.getDisplayName());
                    } else if (mob.getClass() == EntitySkeleton.class) {
                        EntityMinionS var4 = new EntityMinionS(world, p);
                        var4.setPosition(mob.posX, mob.posY, mob.posZ);
                        mob.setDead();
                        world.spawnEntityInWorld((Entity)var4);
                        var4.setTamed(true);
                        var4.func_152115_b(p.getDisplayName());
                    } else if (!(mob instanceof IMinion)) {
                        mob.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 1));
                    } else {
                        mob.heal(3.0f);
                    }
                }
            }
        }
        return true;
    }

    public ItemStack onItemRightClick(ItemStack is, World world, EntityPlayer player) {
        if (RpgInventoryMod.playerHasClass(player, RpgDreadAddon.CLASSNECRO)) {
            RpgDreadAddon.SNW.sendToServer((IMessage)new PacketSpawnMinion());
        }
        return is;
    }

    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer p, Entity entity) {
        PlayerRpgInventory.get(p);
        ItemStack weapon = p.getCurrentEquippedItem();
        if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECRO) && entity instanceof IMinion) {
            if (weapon.getMaxDamage() > 0 && weapon.getItemDamage() + 2 >= weapon.getMaxDamage()) {
                weapon.damageItem(weapon.getMaxDamage() - weapon.getItemDamage() + 1, (EntityLivingBase)p);
                p.renderBrokenItemStack(weapon);
                p.setCurrentItemOrArmor(0, (ItemStack)null);
            } else if (weapon.getMaxDamage() > 0) {
                weapon.damageItem(2, (EntityLivingBase)p);
            }
            ((EntityLiving)entity).heal(3.0f);
            return true;
        }
        return false;
    }
}
