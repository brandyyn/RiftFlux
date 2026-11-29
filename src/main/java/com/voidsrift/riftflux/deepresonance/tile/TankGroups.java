package com.voidsrift.riftflux.deepresonance.tile;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.Arrays;

/**
 * Builds tank groups at the end of the server tick: tanks that loaded, were placed or lost a neighbour join or re-form
 * their group there, after their neighbours' chunks finished loading (the original used ElecCore's deferred tick
 * callbacks). Dirty groups recompute their fill levels once per tick here as well.
 */
public final class TankGroups {
    private static final ObjectArrayList<TileTank> PENDING = new ObjectArrayList<TileTank>();
    private static final ReferenceOpenHashSet<TankGroup> DIRTY = new ReferenceOpenHashSet<TankGroup>();
    // Server-thread scratch buffers. Clear the used slots so neither buffer retains unloaded tanks.
    private TileTank[] pendingBatch = new TileTank[0];
    private TankGroup[] dirtyBatch = new TankGroup[0];

    private TankGroups() {
    }

    public static void register() {
        TankGroups handler = new TankGroups();
        FMLCommonHandler.instance().bus().register(handler);
        MinecraftForge.EVENT_BUS.register(handler);
    }

    static void queue(TileTank tank) {
        PENDING.add(tank);
    }

    static void markDirty(TankGroup group) {
        DIRTY.add(group);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        int pendingCount = PENDING.size();
        if (pendingCount != 0) {
            if (pendingBatch.length < pendingCount) {
                pendingBatch = new TileTank[Math.max(pendingCount, pendingBatch.length * 2)];
            }
            PENDING.toArray(pendingBatch);
            PENDING.clear();
            try {
                for (int i = 0; i < pendingCount; i++) {
                    TileTank tank = pendingBatch[i];
                    if (tank.group == null && isLoaded(tank)) {
                        join(tank);
                    }
                }
            } finally {
                Arrays.fill(pendingBatch, 0, pendingCount, null);
            }
        }
        int dirtyCount = DIRTY.size();
        if (dirtyCount != 0) {
            if (dirtyBatch.length < dirtyCount) {
                dirtyBatch = new TankGroup[Math.max(dirtyCount, dirtyBatch.length * 2)];
            }
            DIRTY.toArray(dirtyBatch);
            DIRTY.clear();
            try {
                for (int i = 0; i < dirtyCount; i++) {
                    TankGroup group = dirtyBatch[i];
                    if (!group.tanks.isEmpty()) {
                        group.updateLevels();
                    }
                }
            } finally {
                Arrays.fill(dirtyBatch, 0, dirtyCount, null);
            }
        }
    }

    /** Still the live tile at its position (chunk unloads do not invalidate tiles). */
    private static boolean isLoaded(TileTank tank) {
        World world = tank.getWorldObj();
        return world != null && !tank.isInvalid() && world.blockExists(tank.xCoord, tank.yCoord, tank.zCoord)
                && world.getTileEntity(tank.xCoord, tank.yCoord, tank.zCoord) == tank;
    }

    /** Adds a tank (with its saved share) to the compatible groups around it, merging them. */
    private static void join(TileTank tank) {
        World world = tank.getWorldObj();
        TankGroup target = null;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            int x = tank.xCoord + dir.offsetX, y = tank.yCoord + dir.offsetY, z = tank.zCoord + dir.offsetZ;
            if (!world.blockExists(x, y, z)) {
                continue;
            }
            TileEntity te = world.getTileEntity(x, y, z);
            if (!(te instanceof TileTank) || ((TileTank) te).group == null) {
                continue;
            }
            TankGroup other = ((TileTank) te).group;
            if (other == target || !compatible(target != null ? target.type() : tank.savedType(), other.type())) {
                continue;
            }
            if (target == null) {
                target = other;
            } else {
                target = merge(target, other);
            }
        }
        if (target == null || !compatible(tank.savedType(), target.type())) {
            target = new TankGroup();
        }
        target.tanks.add(tank);
        tank.group = target;
        FluidStack saved = tank.takeSaved();
        if (saved != null) {
            target.fill(saved, true);
        }
        markDirty(target);
        tank.syncFluid();
    }

    private static boolean compatible(Fluid a, Fluid b) {
        return a == null || b == null || a == b;
    }

    private static TankGroup merge(TankGroup a, TankGroup b) {
        TankGroup big = a.tanks.size() >= b.tanks.size() ? a : b;
        TankGroup small = big == a ? b : a;
        FluidStack moving = small.fluid;
        for (int i = 0; i < small.tanks.size(); i++) {
            TileTank t = small.tanks.get(i);
            t.group = big;
            big.tanks.add(t);
        }
        small.tanks.clear();
        small.fluid = null;
        if (moving != null) {
            big.fill(moving, true);
        }
        markDirty(big);
        return big;
    }

    /**
     * Removes a tank (broken or unloaded): it keeps its share, the others get theirs back and re-form next tick, which
     * also splits groups the tank was bridging.
     */
    static void leave(TileTank tank) {
        TankGroup group = tank.group;
        if (group == null) {
            return;
        }
        for (int i = 0; i < group.tanks.size(); i++) {
            TileTank t = group.tanks.get(i);
            t.saved = group.shareFor(t);
        }
        for (int i = 0; i < group.tanks.size(); i++) {
            TileTank t = group.tanks.get(i);
            t.group = null;
            if (t != tank) {
                queue(t);
            }
        }
        group.tanks.clear();
        group.fluid = null;
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        for (int i = PENDING.size() - 1; i >= 0; i--) {
            if (PENDING.get(i).getWorldObj() == event.world) {
                PENDING.remove(i);
            }
        }
    }
}
