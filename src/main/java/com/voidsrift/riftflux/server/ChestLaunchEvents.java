package com.voidsrift.riftflux.server;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerOpenContainerEvent;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public final class ChestLaunchEvents {

    private static final int UNKNOWN_FACING = -1;
    private static final String[] FACING_FIELDS = {"facing", "facingDirection", "direction", "orientation", "rotation"};
    private static final String[] FACING_GETTERS = {"getFacing", "getFacingDirection", "getDirection", "getOrientation", "getRotation"};
    private static final ClassValue<FacingAccessors> FACING_ACCESSORS = new ClassValue<FacingAccessors>() {
        @Override
        protected FacingAccessors computeValue(Class<?> type) {
            return FacingAccessors.create(type);
        }
    };
    private static final ClassValue<Field[]> INVENTORY_FIELDS = new ClassValue<Field[]>() {
        @Override
        protected Field[] computeValue(Class<?> type) {
            List<Field> fields = new ArrayList<Field>();
            for (Field field : type.getDeclaredFields()) {
                Class<?> fieldType = field.getType();
                if (TileEntity.class.isAssignableFrom(fieldType) || IInventory.class.isAssignableFrom(fieldType)) {
                    field.setAccessible(true);
                    fields.add(field);
                }
            }
            return fields.toArray(new Field[fields.size()]);
        }
    };
    private static final Field LARGE_CHEST_LEFT = findField(InventoryLargeChest.class, "field_70477_b");
    private static final Field LARGE_CHEST_RIGHT = findField(InventoryLargeChest.class, "field_70478_c");

    // Fire once per open (player, windowId) to avoid double impulses
    private final Object2IntOpenHashMap<UUID> lastWinId = new Object2IntOpenHashMap<UUID>();

    {
        lastWinId.defaultReturnValue(-1);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event == null || event.player == null) {
            return;
        }
        lastWinId.remove(event.player.getUniqueID());
    }

    @SubscribeEvent
    public void onOpen(PlayerOpenContainerEvent e) {
        if (!ModConfig.enableChestLaunch) return;

        final EntityPlayer p = e.entityPlayer;
        if (p == null) return;

        final World w = p.worldObj;
        if (w == null || w.isRemote) return; // server only

        final Container c = p.openContainer;
        if (c == null || c.inventorySlots == null) return;

        // Debounce: one launch per windowId per player
        final UUID pid = p.getUniqueID();
        if (lastWinId.getInt(pid) == c.windowId) return;
        lastWinId.put(pid, c.windowId);

        // Resolve the TE backing this container (vanilla & modded)
        final TileEntity te = resolveTileFromContainer(c);
        if (te == null) return;

        // NOTE: we DO NOT skip vanilla chests anymore — everything goes through here
        final int x = te.xCoord, y = te.yCoord, z = te.zCoord;
        final Block b = w.getBlock(x, y, z);
        if (b == null || !looksLikeChest(b, te)) return;

        // Figure facing the same way for all chests
        int facing = resolveFacingModded(b, te);
        if (facing == UNKNOWN_FACING) facing = resolveFacingGeneric(w, x, y, z, b, te);
        if (facing == UNKNOWN_FACING) return;

        // EXACT same impulse formula you use in the mixin:
        final double H = ModConfig.chestLaunchHorizontal;
        final double U = ModConfig.chestLaunchUpward;

        // Only launch the opener, and only when actually standing on the chest block
        if (isStandingOn(x, y, z, p)) {
            applyLaunchVelocity(p, facing, H, U);
            p.velocityChanged = true;
        }
    }

    // ---------- facing resolution (modded first, then generic) ----------

    private static int resolveFacingModded(Block b, TileEntity te) {
        final String bc = b.getClass().getName();
        final String tc = te.getClass().getName();

        // IronChests
        if (CaseInsensitiveString.contains(bc, "ironchest") || CaseInsensitiveString.contains(tc, "ironchest")) {
            int facing = readFacing(te);
            return facing != UNKNOWN_FACING ? facing : readFacing(b);
        }

        // BetterStorage
        if (CaseInsensitiveString.contains(bc, "betterstorage") || CaseInsensitiveString.contains(tc, "betterstorage")) {
            int facing = readFacing(te);
            return facing != UNKNOWN_FACING ? facing : readFacing(b);
        }

        return UNKNOWN_FACING;
    }

    private static int resolveFacingGeneric(World w, int x, int y, int z, Block b, TileEntity te) {
        // Try block metadata in vanilla 2..5 (N,S,W,E)
        int meta = w.getBlockMetadata(x, y, z);
        if (meta >= 2 && meta <= 5) return meta;

        // Try reflection on TE then Block
        int facing = readFacing(te);
        if (facing != UNKNOWN_FACING) return facing;

        facing = readFacing(b);
        if (facing != UNKNOWN_FACING) return facing;

        // Fallback: some mods encode NESW as 0..3
        return mapNESW(meta & 3);
    }

    private static int readFacing(Object obj) {
        if (obj == null) return UNKNOWN_FACING;
        FacingAccessors accessors = FACING_ACCESSORS.get(obj.getClass());
        for (Field field : accessors.fields) {
            try {
                int facing = normalizeFacingValue(field.get(obj));
                if (facing != UNKNOWN_FACING) return facing;
            } catch (Throwable ignored) {}
        }
        for (Method method : accessors.methods) {
            try {
                int facing = normalizeFacingValue(method.invoke(obj));
                if (facing != UNKNOWN_FACING) return facing;
            } catch (Throwable ignored) {}
        }
        return UNKNOWN_FACING;
    }

    private static int normalizeFacingValue(Object v) {
        if (v == null) return UNKNOWN_FACING;

        if (v instanceof Number) {
            int n = ((Number) v).intValue();
            if (n >= 2 && n <= 5) return n;     // vanilla mapping
            return mapNESW(n & 3);              // NESW→2..5 mapping
        }

        if (v instanceof Enum) {
            Enum<?> enumValue = (Enum<?>) v;
            if ("net.minecraftforge.common.util.ForgeDirection".equals(v.getClass().getName())) {
                int ord = enumValue.ordinal();
                if (ord >= 2 && ord <= 5) return ord;
                return mapNESW(ord & 3);
            }
            String name = enumValue.name();
            if (CaseInsensitiveString.contains(name, "north")) return 2;
            if (CaseInsensitiveString.contains(name, "south")) return 3;
            if (CaseInsensitiveString.contains(name, "west"))  return 4;
            if (CaseInsensitiveString.contains(name, "east"))  return 5;
        }
        return UNKNOWN_FACING;
    }

    private static int mapNESW(int n) {
        switch (n) {
            case 0: return 2; // NORTH
            case 1: return 5; // EAST
            case 2: return 3; // SOUTH
            case 3: return 4; // WEST
            default: return UNKNOWN_FACING;
        }
    }

    // Direction vector away from the chest’s front (same as before)
    private static void applyLaunchVelocity(EntityPlayer player, int facing, double horizontal, double upward) {
        double x = 0.0D;
        double z = 0.0D;
        switch (facing) {
            case 2: z = horizontal; break;
            case 3: z = -horizontal; break;
            case 4: x = horizontal; break;
            case 5: x = -horizontal; break;
            default: z = horizontal;
        }
        player.addVelocity(x, upward, z);
    }

    private static boolean looksLikeChest(Block b, TileEntity te) {
        final String bu = b.getUnlocalizedName();
        final String bc = b.getClass().getName();
        final String tc = te.getClass().getName();
        return (b instanceof BlockChest)
                || CaseInsensitiveString.contains(bu, "chest")
                || CaseInsensitiveString.contains(bc, "chest")
                || CaseInsensitiveString.contains(tc, "chest")
                || CaseInsensitiveString.contains(bu, "storage")
                || CaseInsensitiveString.contains(bc, "storage");
    }

    private static boolean isStandingOn(int x, int y, int z, EntityPlayer e) {
        if (e == null || e.boundingBox == null) return false;
        int bx = MathHelper.floor_double(e.posX);
        int by = MathHelper.floor_double(e.boundingBox.minY - 1.0E-3D);
        int bz = MathHelper.floor_double(e.posZ);
        return (bx == x && by == y && bz == z) && (e.onGround || Math.abs(e.motionY) < 0.05D);
    }

    // ---- TE resolve helpers ----

    private static TileEntity resolveTileFromContainer(Container c) {
        if (c instanceof ContainerChest) {
            TileEntity tile = unwrapInventoryToTile(((ContainerChest) c).getLowerChestInventory());
            if (tile != null) return tile;
        }

        // Generic: scan fields for a TE or IInventory that wraps a TE
        try {
            for (Field f : INVENTORY_FIELDS.get(c.getClass())) {
                Object v = f.get(c);
                if (v instanceof TileEntity) return (TileEntity) v;
                if (v instanceof IInventory) {
                    TileEntity te = unwrapInventoryToTile(v);
                    if (te != null) return te;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static TileEntity unwrapInventoryToTile(Object invObj) {
        if (!(invObj instanceof IInventory)) return null;
        if (invObj instanceof TileEntity) return (TileEntity) invObj;

        if (invObj instanceof InventoryLargeChest) {
            try {
                Object left = LARGE_CHEST_LEFT == null ? null : LARGE_CHEST_LEFT.get(invObj);
                Object right = LARGE_CHEST_RIGHT == null ? null : LARGE_CHEST_RIGHT.get(invObj);
                TileEntity te = unwrapInventoryToTile(left);
                if (te != null) return te;
                return unwrapInventoryToTile(right);
            } catch (Throwable ignored) {}
        }

        try {
            for (Field f : INVENTORY_FIELDS.get(invObj.getClass())) {
                Object v = f.get(invObj);
                if (v instanceof TileEntity) return (TileEntity) v;
                if (v instanceof IInventory) {
                    TileEntity te = unwrapInventoryToTile(v);
                    if (te != null) return te;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Field findField(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final class FacingAccessors {
        private final Field[] fields;
        private final Method[] methods;

        private FacingAccessors(Field[] fields, Method[] methods) {
            this.fields = fields;
            this.methods = methods;
        }

        private static FacingAccessors create(Class<?> type) {
            List<Field> fields = new ArrayList<Field>();
            for (String name : FACING_FIELDS) {
                try {
                    Field field = type.getDeclaredField(name);
                    field.setAccessible(true);
                    fields.add(field);
                } catch (Throwable ignored) {}
            }
            List<Method> methods = new ArrayList<Method>();
            for (String name : FACING_GETTERS) {
                try {
                    Method method = type.getMethod(name);
                    method.setAccessible(true);
                    methods.add(method);
                } catch (Throwable ignored) {}
            }
            return new FacingAccessors(
                    fields.toArray(new Field[fields.size()]),
                    methods.toArray(new Method[methods.size()]));
        }
    }
}
