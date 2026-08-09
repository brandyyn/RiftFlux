/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.world.World
 */
package rpgInventory.handlers.proxy;

import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class CommonProxy {
    public static void renderHandler() {
    }

    public void consumeItem(EntityPlayer player, Item itemID) {
        player.inventory.consumeInventoryItem(itemID);
    }

    public int getSphereID(boolean isFirstperson) {
        return 0;
    }

    public void load() {
    }

    public void openGUI(EntityPlayer player, int id) {
    }

    public void playerLevel(EntityPlayer player, int amount) {
        player.addExperienceLevel(-amount);
    }

    public void registerLate() {
    }

    public void registerRenderInformation() {
    }

    public void spawnCharmParticle(World world, EntityLivingBase p, Random rng, boolean success) {
    }

    public void spawnParticle(World world, EntityLivingBase el, Random rng) {
    }

    public EntityPlayer getClientPlayer() {
        return null;
    }
}

