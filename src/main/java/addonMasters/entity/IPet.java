/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLLog
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.world.WorldServer
 */
package addonMasters.entity;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import addonMasters.entity.BeastMasterPet;
import cpw.mods.fml.common.FMLLog;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

public interface IPet {
    public static final int LEVELID = 20;
    public static final int NAME = 21;
    public static final int SADDLE = 23;
    public static final int TOTALXP = 24;
    public static final int NEXTLEVEL = 25;
    public static final Object2ObjectOpenHashMap<String, PetID> playersWithActivePets = new Object2ObjectOpenHashMap();

    public void addExperienceLevel(int var1);

    public float getHP();

    public int getLevel();

    public float getPetSize();

    public boolean isSaddled();

    public int getTotalXP();

    public int getType();

    public void giveXP(int var1);

    public boolean isDead();

    public void setLevel(int var1);

    public void setName(String var1);

    public void setSaddled(boolean var1);

    public ItemStack writePetToItemStack();

    @Deprecated
    public ItemStack writePetToItemStack(ItemStack var1);

    public double getHealthIncreaseForLeveling();

    public double getSpeedIncreaseForLeveling();

    public static class PetID {
        private final int DIM;
        private final int EID;

        public PetID(int dimension, int entityID) {
            this.DIM = dimension;
            this.EID = entityID;
        }

        public IPet getPet() {
            try {
                WorldServer world = MinecraftServer.getServer().worldServerForDimension(this.DIM);
                if (world == null) {
                    return null;
                }
                Entity test = world.getEntityByID(this.EID);
                if (test == null || !(test instanceof IPet)) {
                    return null;
                }
                return (IPet)test;
            }
            catch (Throwable ex) {
                return null;
            }
        }

        public void retrievePet() {
            WorldServer world = MinecraftServer.getServer().worldServerForDimension(this.DIM);
            if (world == null) {
                FMLLog.getLogger().info("world in which the pet was present was null");
                return;
            }
            Entity test = world.getEntityByID(this.EID);
            if (test == null || !(test instanceof IPet)) {
                FMLLog.getLogger().info("Potential pet was null, or no pet.");
                return;
            }
            try {
                BeastMasterPet pet = (BeastMasterPet)test;
                pet.setDead();
                FMLLog.getLogger().info("Pet was succesfully retrieved ");
            }
            catch (Exception e) {
                FMLLog.getLogger().info("Couldnt cast potential subclass of pet to BeastMasterPet.");
                e.printStackTrace();
            }
        }
    }
}

