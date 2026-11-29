package com.voidsrift.riftflux.optimization;

import java.lang.reflect.Method;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.util.MathHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.world.World;

/**
 * Shared rules for resting entities ({@code RestingEntities}).
 *
 * <p>A living entity standing still on the ground repeats the same physics every tick: gravity pulls it into the
 * floor, the collision search pushes it back, and its liquid checks scan the blocks around it. Once it has settled,
 * nothing changes until something acts on it, so {@code MixinEntityLivingBase_Resting} skips that work. It wakes as
 * soon as any input changes: position (teleports, pistons), motion (knockback, pushing, jumping, explosions, leads),
 * AI movement input, size, riding, or any block change in the chunks around it.
 */
public final class RestingEntities {
    /** Vertical motion a grounded entity settles at: (0 - 0.08) * 0.98, exactly as moveEntityWithHeading computes it. */
    public static final double REST_MOTION_Y = (0.0D - 0.08D) * 0.9800000190734863D;
    /** Horizontal motion below which an entity counts as stopped; vanilla onLivingUpdate already zeroes motion below it. */
    public static final double SETTLE_MOTION = 0.005D;
    /** Empty carts never reach zero (drag only scales speed), so they settle below this (about 0.025 blocks left). */
    public static final double SETTLE_CART_MOTION = 0.001D;

    /** Blocks whose onEntityCollidedWithBlock does something (portals, webs, cacti, pressure plates, modded blocks). */
    private static final ClassValue<Boolean> BLOCK_REACTS_TO_CONTACT = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            for (Class<?> c = type; c != null && c != Block.class; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    // MCP name in development, SRG name in production.
                    if (method.getParameterTypes().length == 5
                            && (method.getName().equals("onEntityCollidedWithBlock")
                            || method.getName().equals("func_149670_a"))) {
                        return Boolean.TRUE;
                    }
                }
            }
            return Boolean.FALSE;
        }
    };

    /**
     * Rails that act on carts every tick through Forge's onMinecartPass (Railcraft launcher, holding, locking,
     * booster and other track kits, modded rails). Their state can live in tile entities, which changes no block, so
     * a cart on one never rests. Forge method name, so it is the same in development and production.
     */
    private static final ClassValue<Boolean> RAIL_ACTS_ON_CARTS = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            for (Class<?> c = type; c != null && c != BlockRailBase.class && c != Block.class; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    if (method.getName().equals("onMinecartPass") && method.getParameterTypes().length == 5) {
                        return Boolean.TRUE;
                    }
                }
            }
            return Boolean.FALSE;
        }
    };

    /** True when the rail the cart is on (vanilla's lookup: its block, or the one below) acts on carts each tick. */
    public static boolean onActiveRail(World world, double posX, double posY, double posZ) {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        if (BlockRailBase.func_150049_b_(world, x, y - 1, z)) {
            --y;
        }
        Block block = world.getBlock(x, y, z);
        return block instanceof BlockRailBase && RAIL_ACTS_ON_CARTS.get(block.getClass());
    }

    /** Classes listed in RestingEntitiesExcluded, plus subclasses, resolved once per class. */
    private static final ClassValue<Boolean> EXCLUDED = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            for (Class<?> c = type; c != null && c != Entity.class; c = c.getSuperclass()) {
                if (excludedClasses().contains(c)) {
                    return Boolean.TRUE;
                }
            }
            return Boolean.FALSE;
        }
    };

    private static ReferenceOpenHashSet<Class<?>> excludedClasses;

    private RestingEntities() {
    }

    public static boolean isExcluded(Entity entity) {
        return EXCLUDED.get(entity.getClass());
    }

    /** True when any block inside the box reacts to entities touching it, so the entity must keep colliding. */
    public static boolean touchesReactiveBlock(World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (BLOCK_REACTS_TO_CONTACT.get(world.getBlock(x, y, z).getClass())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Resolves RestingEntitiesExcluded entity IDs once, after entities are registered (first use is during world
     * ticking). Unknown names are logged and ignored, so they never widen the exclusion.
     */
    private static synchronized ReferenceOpenHashSet<Class<?>> excludedClasses() {
        if (excludedClasses == null) {
            ReferenceOpenHashSet<Class<?>> classes = new ReferenceOpenHashSet<Class<?>>();
            for (String name : ModConfig.restingEntitiesExcluded) {
                String trimmed = name == null ? "" : name.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Class<?> type = (Class<?>) EntityList.stringToClassMapping.get(trimmed);
                if (type == null) {
                    FMLLog.warning("[RiftFlux] RestingEntitiesExcluded: unknown entity ID '%s' ignored", trimmed);
                } else {
                    classes.add(type);
                }
            }
            excludedClasses = classes;
        }
        return excludedClasses;
    }
}
