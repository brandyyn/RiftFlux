/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package addonMasters.items;

import addonMasters.RpgMastersAddon;
import addonMasters.entity.IPet;
import addonMasters.entity.pet.BoarPet;
import addonMasters.entity.pet.BullPet;
import addonMasters.entity.pet.ChickenPet;
import addonMasters.entity.pet.SpiderPet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class ItemPetWhistle
extends Item {
    public ItemStack onItemRightClick(ItemStack whistle, World world, EntityPlayer player) {
        block21: {
            PlayerRpgInventory inv = PlayerRpgInventory.get(player);
            ItemStack stack = inv.getCrystal();
            if (!world.isRemote && player.ridingEntity == null && RpgInventoryMod.playerHasClass(player, RpgMastersAddon.CLASSBEASTMASTER)) {
                try {
                    if (stack == null) break block21;
                    if (IPet.playersWithActivePets.containsKey(player.getDisplayName())) {
                        EntityLiving e = (EntityLiving)IPet.playersWithActivePets.get(player.getDisplayName()).getPet();
                        IPet.playersWithActivePets.remove(player.getDisplayName());
                        if (e != null && !e.isDead) {
                            stack = ((IPet)e).writePetToItemStack();
                            inv.setInventorySlotContents(6, stack);
                            e.setDead();
                            return whistle;
                        }
                        break block21;
                    }
                    switch (stack.getItemDamage()) {
                        case 1: {
                            BoarPet Boar = new BoarPet(world, player, stack);
                            Boar.setPosition(player.posX, player.posY + 0.5, player.posZ);
                            Boar.setTamed(true);
                            try {
                                Boar.setName(stack.stackTagCompound.getString("PetName"));
                                Boar.setLevel(stack.stackTagCompound.getInteger("PetLevel"));
                                Boar.setHealth(stack.stackTagCompound.getFloat("PetHealth"));
                                if (Boar.getHealth() <= 0.0f) {
                                    Boar.setHealth(1.0f);
                                }
                            }
                            catch (Throwable ex) {
                                // empty catch block
                            }
                            if (world.isRemote) break;
                            world.spawnEntityInWorld((Entity)Boar);
                            break;
                        }
                        case 2: {
                            SpiderPet spider = new SpiderPet(world, player, stack);
                            spider.setPosition(player.posX, player.posY + 0.5, player.posZ);
                            spider.func_152115_b(player.getDisplayName());
                            spider.setTamed(true);
                            IPet.playersWithActivePets.put(player.getDisplayName(), new IPet.PetID(spider.dimension, spider.getEntityId()));
                            if (stack.stackTagCompound != null) {
                                spider.setName(stack.stackTagCompound.getString("PetName"));
                                spider.setLevel(stack.stackTagCompound.getInteger("PetLevel"));
                                spider.setHealth(stack.stackTagCompound.getFloat("PetHealth"));
                                if (spider.getHealth() <= 0.0f) {
                                    spider.setHealth(1.0f);
                                }
                            }
                            if (world.isRemote) break;
                            world.spawnEntityInWorld((Entity)spider);
                            break;
                        }
                        case 3: {
                            BullPet bull = new BullPet(world, player, stack);
                            bull.setPosition(player.posX, player.posY + 0.5, player.posZ);
                            bull.setTamed(true);
                            try {
                                bull.setName(stack.stackTagCompound.getString("PetName"));
                                bull.setLevel(stack.stackTagCompound.getInteger("PetLevel"));
                                bull.setHealth(stack.stackTagCompound.getFloat("PetHealth"));
                                if (bull.getHealth() <= 0.0f) {
                                    bull.setHealth(1.0f);
                                }
                            }
                            catch (Throwable ex) {
                                // empty catch block
                            }
                            if (world.isRemote) break;
                            world.spawnEntityInWorld((Entity)bull);
                            break;
                        }
                        case 4: {
                            ChickenPet rooster = new ChickenPet(world, player, stack);
                            rooster.setPosition(player.posX, player.posY + 0.5, player.posZ);
                            rooster.func_152115_b(player.getDisplayName());
                            rooster.setTamed(true);
                            IPet.playersWithActivePets.put(player.getDisplayName(), new IPet.PetID(rooster.dimension, rooster.getEntityId()));
                            if (stack.stackTagCompound != null) {
                                rooster.setName(stack.stackTagCompound.getString("PetName"));
                                rooster.setLevel(stack.stackTagCompound.getInteger("PetLevel"));
                                rooster.setHealth(stack.stackTagCompound.getFloat("PetHealth"));
                                if (rooster.getHealth() <= 0.0f) {
                                    rooster.setHealth(1.0f);
                                }
                            }
                            if (world.isRemote) break;
                            world.spawnEntityInWorld((Entity)rooster);
                        }
                    }
                    inv.setInventorySlotContents(6, stack);
                }
                catch (Throwable ex) {
                    ex.printStackTrace();
                }
            }
        }
        return whistle;
    }

    public Item setTextureName(String s) {
        String itemName = this.getUnlocalizedName().substring(this.getUnlocalizedName().indexOf(".") + 1);
        this.iconString = "rpginventorymod:" + itemName;
        return this;
    }
}
