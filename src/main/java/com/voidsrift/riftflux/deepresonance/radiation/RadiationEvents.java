package com.voidsrift.riftflux.deepresonance.radiation;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.item.ItemRadiationSuit;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Radiation and crystal explosion handlers, registered only when the module is enabled. Only worlds that actually
 * hold sources are ticked (every 10 ticks, as in the original); effects apply every 9 seconds.
 */
public final class RadiationEvents {
    private static final int INTERVAL = 10;
    private static final int EFFECT_CYCLES = 18;
    private static final ReferenceOpenHashSet<World> TRACKED = new ReferenceOpenHashSet<World>();
    private static final ObjectArrayList<PendingExplosion> EXPLOSIONS = new ObjectArrayList<PendingExplosion>();
    private static final Random RANDOM = new Random();

    private int counter;
    private int effectCounter;

    private RadiationEvents() {
    }

    public static void register() {
        RadiationEvents events = new RadiationEvents();
        FMLCommonHandler.instance().bus().register(events);
        MinecraftForge.EVENT_BUS.register(events);
    }

    static void track(World world) {
        TRACKED.add(world);
    }

    /** Explodes on the next server tick (block explosion callbacks run inside another explosion). */
    public static void queueExplosion(World world, int x, int y, int z, float power) {
        EXPLOSIONS.add(new PendingExplosion(world, x, y, z, power));
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            if (!EXPLOSIONS.isEmpty()) {
                PendingExplosion[] pending = EXPLOSIONS.toArray(new PendingExplosion[0]);
                EXPLOSIONS.clear();
                for (PendingExplosion e : pending) {
                    e.world.newExplosion(null, e.x + 0.5D, e.y + 0.5D, e.z + 0.5D, e.power, false, true);
                }
            }
            return;
        }
        if (TRACKED.isEmpty() || ++counter < INTERVAL) {
            return;
        }
        counter = 0;
        boolean effects = ++effectCounter >= EFFECT_CYCLES;
        if (effects) {
            effectCounter = 0;
        }
        World[] worlds = TRACKED.toArray(new World[0]);
        for (World world : worlds) {
            tickWorld(world, effects);
        }
    }

    private static void tickWorld(World world, boolean effects) {
        RadiationManager manager = RadiationManager.get(world);
        if (manager.sources.isEmpty()) {
            TRACKED.remove(world);
            return;
        }
        boolean dirty = false;
        ObjectIterator<RadiationSource> it = manager.sources.values().iterator();
        while (it.hasNext()) {
            RadiationSource source = it.next();
            if (!world.getChunkProvider().chunkExists(source.x >> 4, source.z >> 4)) {
                continue;
            }
            dirty = true;
            source.strength -= DeepResonanceConfig.strengthDecreasePerTick * INTERVAL;
            if (source.strength <= 0.0F) {
                it.remove();
                continue;
            }
            if (effects) {
                applyEffects(world, source);
            }
            if (source.strength > DeepResonanceConfig.destructionLevel && RANDOM.nextFloat() < DeepResonanceConfig.destructionChance) {
                destructionEvent(world, source);
            }
        }
        if (dirty) {
            manager.markDirty();
        }
    }

    private static void applyEffects(World world, RadiationSource source) {
        float r = source.radius;
        List<?> list = world.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(
                source.x - r, source.y - r, source.z - r, source.x + r, source.y + r, source.z + r));
        int duration = EFFECT_CYCLES * INTERVAL;
        float[] levels = DeepResonanceConfig.radiationLevels;
        for (Object o : list) {
            EntityLivingBase entity = (EntityLivingBase) o;
            float strength = source.strengthAt(world, entity.posX, entity.posY, entity.posZ);
            if (strength <= 0.0F) {
                continue;
            }
            strength *= 1.0F - DeepResonanceConfig.suitProtection[ItemRadiationSuit.countPieces(entity)];
            if (strength < levels[0]) {
                effect(entity, Potion.hunger, duration, 1);
            } else if (strength < levels[1]) {
                effect(entity, Potion.hunger, duration, 2);
                effect(entity, Potion.moveSlowdown, duration, 1);
            } else if (strength < levels[2]) {
                effect(entity, Potion.hunger, duration, 2);
                effect(entity, Potion.moveSlowdown, duration, 2);
                effect(entity, Potion.weakness, duration, 1);
            } else if (strength < levels[3]) {
                effect(entity, Potion.hunger, duration, 2);
                effect(entity, Potion.moveSlowdown, duration, 2);
                effect(entity, Potion.weakness, duration, 2);
                effect(entity, Potion.poison, duration, 1);
            } else {
                effect(entity, Potion.hunger, duration, 2);
                effect(entity, Potion.moveSlowdown, duration, 2);
                effect(entity, Potion.weakness, duration, 3);
                effect(entity, Potion.poison, duration, strength < levels[4] ? 2 : 3);
                if (strength >= levels[4]) {
                    effect(entity, Potion.wither, duration, 2);
                }
            }
        }
    }

    private static void effect(EntityLivingBase entity, Potion potion, int duration, int amplifier) {
        entity.addPotionEffect(new PotionEffect(potion.id, duration, amplifier, true));
    }

    /** A random spot in the radius: harms living things, poisons dirt, strips leaves, sometimes starts fires. */
    private static void destructionEvent(World world, RadiationSource source) {
        double radius = source.radius;
        double theta = RANDOM.nextDouble() * Math.PI * 2.0D;
        double phi = RANDOM.nextDouble() * Math.PI - Math.PI / 2.0D;
        double dist = RANDOM.nextDouble() * radius;
        double cosPhi = Math.cos(phi);
        double dx = source.x + dist * Math.cos(theta) * cosPhi;
        double dz = source.z + dist * Math.sin(theta) * cosPhi;
        if (!world.blockExists((int) dx, 64, (int) dz)) {
            return;
        }
        double dy = RANDOM.nextFloat() > 0.5F ? world.getTopSolidOrLiquidBlock((int) dx, (int) dz) : source.y + dist * Math.sin(phi);
        float strength = source.strengthAt(world, dx, dy, dz);
        float level = DeepResonanceConfig.destructionLevel;
        int damage;
        float poisonChance;
        float fireChance;
        if (strength > level / 2) {
            damage = 30;
            poisonChance = 0.9F;
            fireChance = 0.03F;
        } else if (strength > level / 3) {
            damage = 5;
            poisonChance = 0.6F;
            fireChance = 0.001F;
        } else if (strength > level / 4) {
            damage = 1;
            poisonChance = 0.3F;
            fireChance = 0.0F;
        } else {
            return;
        }
        int r = 8;
        for (Object o : world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(dx - r, dy - r, dz - r, dx + r, dy + r, dz + r))) {
            ((EntityLivingBase) o).addPotionEffect(new PotionEffect(Potion.harm.id, 10, damage));
        }
        for (int x = (int) (dx - r); x <= dx + r; x++) {
            for (int z = (int) (dz - r); z <= dz + r; z++) {
                if (!world.blockExists(x, 64, z)) {
                    continue;
                }
                for (int y = Math.max(1, (int) (dy - r)); y <= Math.min(254, dy + r); y++) {
                    double d = Math.sqrt((x - dx) * (x - dx) + (y - dy) * (y - dy) + (z - dz) * (z - dz));
                    double str = (r - d) / r;
                    if (str <= 0.0D) {
                        continue;
                    }
                    Block block = world.getBlock(x, y, z);
                    if (block == Blocks.dirt || block == Blocks.farmland || block == Blocks.grass) {
                        if (RANDOM.nextFloat() < poisonChance * str) {
                            world.setBlock(x, y, z, DeepResonanceContent.poisonedDirt, 0, 2);
                        }
                    } else if (block.isLeaves(world, x, y, z) && RANDOM.nextFloat() < poisonChance * str) {
                        world.setBlockToAir(x, y, z);
                    }
                    if (fireChance > 0.0F && RANDOM.nextFloat() < fireChance * str
                            && !world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z)) {
                        world.setBlock(x, y + 1, z, Blocks.fire, 0, 3);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        updateShield(event.world, event.x, event.y, event.z, event.block, 1.0F);
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.PlaceEvent event) {
        updateShield(event.world, event.x, event.y, event.z, event.block, -1.0F);
    }

    /** Keeps built shielding trees current; {@code value < 0} means "use the block's own factor". */
    private static void updateShield(World world, int x, int y, int z, Block block, float value) {
        if (world.isRemote || !TRACKED.contains(world)) {
            return;
        }
        float factor = RadiationShields.factor(block);
        if (factor >= 0.99F) {
            return;
        }
        float v = value < 0.0F ? factor : value;
        ObjectIterator<RadiationSource> it = RadiationManager.get(world).sources.values().iterator();
        while (it.hasNext()) {
            RadiationSource source = it.next();
            RadiationTree tree = source.builtTree();
            if (tree != null && source.inRange(x, y, z)) {
                tree.addBlocker(x, y, z, v);
            }
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        TRACKED.remove(event.world);
        for (int i = EXPLOSIONS.size() - 1; i >= 0; i--) {
            if (EXPLOSIONS.get(i).world == event.world) {
                EXPLOSIONS.remove(i);
            }
        }
    }

    private static final class PendingExplosion {
        final World world;
        final int x;
        final int y;
        final int z;
        final float power;

        PendingExplosion(World world, int x, int y, int z, float power) {
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
            this.power = power;
        }
    }
}
