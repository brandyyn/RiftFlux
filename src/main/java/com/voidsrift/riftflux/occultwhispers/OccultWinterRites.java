package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

final class OccultWinterRites {
    private static final int[] GUARD_SITES = {-1, 0, 1, 0, 0, -1, 0, 1};

    private OccultWinterRites() {}

    static void prayer(EntityPlayerMP player, BaphometStatue circles) {
        WorldServer world = (WorldServer) player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"boreas".equals(data.cult) || !BoreasStatue.isWinter(world, player)
                || data.nextWinterPrayer > world.getTotalWorldTime()) return;
        if (data.faith >= 220 && data.hasMana(player, 5) && player.inventory.hasItem(Items.bone)) {
            cloud(player, data, world, player.posX, player.boundingBox.minY, player.posZ, Items.bone, true, false);
        } else if (!player.isSneaking() && data.faith >= 100 && data.hasMana(player, 3)) {
            Vec3 look = player.getLookVec();
            double x = player.posX + look.xCoord * 3, y = player.boundingBox.minY + look.yCoord + 0.4;
            double z = player.posZ + look.zCoord * 3;
            if (!world.blockExists(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z))) return;
            OccultFrostField frost = new OccultFrostField(world, player, data.faith, false);
            frost.setPosition(x, y, z);
            frost.icicleCloud(look.xCoord * 0.35, look.zCoord * 0.35, Math.max(25, Math.min(100, data.faith / 3)));
            if (world.spawnEntityInWorld(frost)) pay(player, data, 0, 3);
        }
    }

    static boolean altar(EntityPlayerMP player, BaphometStatue circles, int x, int y, int z) {
        WorldServer world = (WorldServer) player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"boreas".equals(data.cult) || !BoreasStatue.isWinter(world, player)
                || data.nextWinterPrayer > world.getTotalWorldTime()) return false;
        if (data.faith >= 260 && data.hasMana(player, 5) && player.inventory.hasItem(Items.arrow)) {
            return cloud(player, data, world, x + 0.5, y + 1, z + 0.5, Items.arrow, false, true);
        }
        if (data.faith < 140 || !data.hasMana(player, 10) || !circles.hasKnife(player)
                || !circles.hasTinyMarks(world, x, y, z) || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, 1, player.getHeldItem())) {
            CultStatue.tell(player, "boreas.guards_requirements");
            return true;
        }
        OccultSnowGuard[] guards = new OccultSnowGuard[4];
        for (int i = 0; i < guards.length; i++) {
            int dx = GUARD_SITES[i * 2], dz = GUARD_SITES[i * 2 + 1];
            OccultSnowGuard guard = new OccultSnowGuard(world);
            double sx = x + 0.5 + dx, sz = z + 0.5 + dz;
            if (!ChthonicKnife.isSafeDestination(world, guard, sx, y, sz)) return true;
            guard.setLocationAndAngles(sx, y, sz, player.rotationYaw, 0);
            if (!world.checkNoEntityCollision(guard.boundingBox)) return true;
            guard.setTamed(true);
            guard.func_152115_b(player.getUniqueID().toString());
            guards[i] = guard;
        }
        for (int i = 0; i < guards.length; i++) {
            if (world.spawnEntityInWorld(guards[i])) continue;
            for (int j = 0; j < i; j++) guards[j].setDead();
            return true;
        }
        pay(player, data, 4, 10);
        return true;
    }

    private static boolean cloud(EntityPlayerMP player, OccultWhispersPlayerData data, WorldServer destination,
            double x, double y, double z, Item offering, boolean remote, boolean moving) {
        int boundSlot = -1;
        if (remote && player.isSneaking()) {
            boundSlot = WaystoneParchment.firstBoundSlot(player);
            if (boundSlot < 0) return false;
            NBTTagCompound tag = player.inventory.mainInventory[boundSlot].getTagCompound();
            destination = DimensionManager.getWorld(tag.getInteger("PosD"));
            x = tag.getInteger("PosX") + 0.5;
            y = tag.getInteger("PosY") + 1.0;
            z = tag.getInteger("PosZ") + 0.5;
        }
        if (destination == null || !destination.blockExists(MathHelper.floor_double(x), MathHelper.floor_double(y),
                MathHelper.floor_double(z))) return false;
        OccultFrostField frost = new OccultFrostField(destination, player, data.faith, false);
        frost.setPosition(x, y, z);
        Vec3 direction = moving ? player.getLookVec() : null;
        frost.icicleCloud(moving ? direction.xCoord * 0.2 : 0, moving ? direction.zCoord * 0.2 : 0,
                Math.min(540, 160 + data.faith / 2));
        if (!destination.spawnEntityInWorld(frost)) return false;
        if (!player.capabilities.isCreativeMode) {
            if (boundSlot >= 0) player.inventory.decrStackSize(boundSlot, 1);
            player.inventory.consumeInventoryItem(offering);
        }
        pay(player, data, 4, 5);
        return true;
    }

    private static void pay(EntityPlayerMP player, OccultWhispersPlayerData data, int faith, int mana) {
        data.faith -= faith;
        data.spendMana(player, mana);
        data.nextWinterPrayer = player.worldObj.getTotalWorldTime() + 60;
        player.worldObj.playSoundAtEntity(player, "random.fizz", 0.75F, 0.8F);
    }
}
