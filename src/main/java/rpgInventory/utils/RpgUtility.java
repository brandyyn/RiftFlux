/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package rpgInventory.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import rpgInventory.block.te.MoldRecipes;
import rpgInventory.block.te.TEMold;
import rpgInventory.block.te.slot.GoldBlockSlot;
import rpgInventory.block.te.slot.SlotMineral;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.utils.ISpecialAbility;

public class RpgUtility {
    public static Map<Item, ISpecialAbility> allAbilities = new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<Item, ISpecialAbility>();

    public static void addCatalistBlock(Block b) {
        // Catalyst acceptance is derived from registered forge recipes.
    }

    public static void addCatalistBlock(Item i) {
        // Catalyst acceptance is derived from registered forge recipes.
    }

    public static void addForgeMoldMineral(Block b) {
        // Ingredient acceptance is derived from registered forge recipes.
    }

    public static void addForgeMoldMineral(Item i) {
        // Ingredient acceptance is derived from registered forge recipes.
    }

    public static void addForgeMoldRecipe(Item mold, Item mineral, Block catalist, ItemStack result) {
        MoldRecipes.addRecipe(new ItemStack(mold), new ItemStack(mineral), new ItemStack(catalist), result);
    }

    public static void addFuel(ItemStack is, int time) {
        if (is != null && is.getItem() != null) {
            if (is.getItem() instanceof Item) {
                TEMold.addFuelItem(is.getItem(), time);
            }
            if (Block.getBlockFromItem((Item)is.getItem()) != null) {
                TEMold.addFuelBlock(Block.getBlockFromItem((Item)is.getItem()), time);
            }
        }
    }

    @Deprecated
    public static void addMold(Item i) {
        System.out.println("[MESSAGE]~ Extend your item with ItemMold so it can be recognized by the Mold Furnace");
    }

    public static boolean canSpecial(EntityPlayer p, Item specialWeapon) {
        Item i;
        ItemStack stack = p.getCurrentEquippedItem();
        return stack != null && ISpecialAbility.abilityMap.contains(i = stack.getItem()) && i.equals(specialWeapon);
    }

    public static PlayerRpgInventory getInventory(EntityPlayer p) {
        return PlayerRpgInventory.get(p);
    }

    public static void registerAbilityWeapon(Item item) {
        if (item == null) {
            return;
        }
        ISpecialAbility.abilityMap.add(item);
    }

    public static void registerSpecialAbility(Item item, ISpecialAbility keyhandler) {
        if (!allAbilities.containsKey(item)) {
            allAbilities.put(item, keyhandler);
        }
    }

    public static void spawnParticle(EntityPlayer p, int radius, String particle, int velocitySpeed, int yOffset) {
        int x = (int)p.posX;
        int y = (int)p.posY;
        int z = (int)p.posZ;
        int X = radius;
        int Z = radius;
        int x2 = 0;
        int z2 = 0;
        int dx = 0;
        int dz = -1;
        int t = Math.max(X, Z);
        int maxI = t * t;
        boolean flag = false;
        for (int i = 0; i < maxI; ++i) {
            if (-X / 2 <= x2 && x2 <= X / 2 && -Z / 2 <= z2 && z2 <= Z / 2) {
                p.worldObj.spawnParticle(particle, (double)(x + x2 - 1), p.posY - (double)yOffset, (double)(z + z2 - 1), (double)x2 / (double)velocitySpeed, 0.0, (double)z2 / (double)velocitySpeed);
                flag = true;
            }
            if (x2 == z2 || x2 < 0 && x2 == -z2 || x2 > 0 && x2 == 1 - z2) {
                t = dx;
                dx = -dz;
                dz = t;
            }
            x2 += dx;
            z2 += dz;
        }
    }
}
