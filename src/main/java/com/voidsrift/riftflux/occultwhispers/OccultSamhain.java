package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import java.time.LocalDate;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public final class OccultSamhain {
    private static final String SAVE_ID = "riftflux.occultwhispers.samhain";
    private static final long DAY = 24000L;
    private static final long NEVER = Long.MIN_VALUE;
    private static final State MISSING = new State(SAVE_ID);
    // Values hold deadlines only and never retain the dimension used as a key.
    private static final Map<World, State> WORLDS = new WeakHashMap<>();
    private static boolean calendarActive;
    private static long readCalendarAt;
    private static Block statue;
    private static BaphometStatue chalk;

    private OccultSamhain() {}

    static void register(Block cernunnos, BaphometStatue rites) {
        statue = cernunnos;
        chalk = rites;
        OccultSamhainRelics.register();
        OccultEntityRegistry.registerModEntity(OccultSamhainBoss.Aillen.class, "occultwhispers.aillen",
                riftflux.instance, 96, 3, true);
        OccultEntityRegistry.registerModEntity(OccultSamhainBoss.Dullahan.class, "occultwhispers.dullahan",
                riftflux.instance, 96, 3, true);
        OccultEntityRegistry.registerModEntity(OccultSamhainBoss.Mount.class, "occultwhispers.dullahan_mount",
                riftflux.instance, 96, 3, true);
    }

    private static State state(World world) {
        State state = WORLDS.get(world);
        if (state == null) {
            state = (State) world.perWorldStorage.loadData(State.class, SAVE_ID);
            if (state == null) state = MISSING;
            WORLDS.put(world, state);
        }
        return state;
    }

    private static State create(World world) {
        State state = new State(SAVE_ID);
        WORLDS.put(world, state);
        return state;
    }

    static boolean tryStart(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack dirt) {
        if (world.getBlock(x, y, z) != statue || !player.isSneaking()) return false;
        if (world.provider.dimensionId != 0 || world.difficultySetting == EnumDifficulty.PEACEFUL || !night(world)
                || OccultWhispersPlayerData.get(player).soulTaint() <= 13 || !chalk.hasMarks(world, x, y, z)
                || !world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, side, dirt)) {
            CultStatue.tell(player, "samhain.requirements");
            return true;
        }
        State state = state(world);
        long now = world.getTotalWorldTime();
        if (now < state.manualUntil) {
            CultStatue.tell(player, "samhain.active");
            return true;
        }
        if (state == MISSING) state = create(world);
        CultStatue.consume(player, dirt, 1);
        state.manualUntil = now + DAY * 3;
        dirty(world, state);
        announce(world, state, Math.floorDiv(world.getWorldTime(), DAY), now, player);
        return true;
    }

    static boolean night(World world) {
        long time = Math.floorMod(world.getWorldTime(), DAY);
        return time >= 13000 && time < 23000;
    }

    private static boolean calendar() {
        if (!OccultWhispersConfig.calendarSamhain) return false;
        // Real dates change independently of game time; query the calendar at most once per minute.
        long wall = System.nanoTime();
        if (readCalendarAt == 0 || wall - readCalendarAt >= 60_000_000_000L) {
            LocalDate date = LocalDate.now();
            calendarActive = date.getMonthValue() == 10 && date.getDayOfMonth() == 31;
            readCalendarAt = wall;
        }
        return calendarActive;
    }

    static boolean running(World world) {
        return night(world) && (state(world).manualUntil > world.getTotalWorldTime() || calendar());
    }

    static void tryAdvance(EntityPlayerMP anchor) {
        if (anchor.capabilities.disableDamage || !anchor.isEntityAlive()) return;
        World world = anchor.worldObj;
        if (!night(world) || world.difficultySetting == EnumDifficulty.PEACEFUL) return;
        State state = state(world);
        long now = world.getTotalWorldTime();
        if (state.manualUntil <= now && !calendar()) return;
        if (state == MISSING) state = create(world);
        long night = Math.floorDiv(world.getWorldTime(), DAY);
        if (state.night != night) announce(world, state, night, now, anchor);
        // One shared burst per Overworld night, sliced over time and anchored on eligible players.
        if (state.remaining > 0 && now >= state.nextWave) {
            state.nextWave = now + 40;
            EntityLiving visitor;
            switch (world.rand.nextInt(3)) {
                case 0:
                    OccultGhost ghost = new OccultGhost(world);
                    ghost.setLife(2000);
                    visitor = ghost;
                    break;
                case 1:
                    visitor = new OccultImp(world);
                    break;
                default:
                    OccultBoggart boggart = new OccultBoggart(world);
                    boggart.temporary(2000);
                    visitor = boggart;
            }
            if (position(world, anchor, visitor, 12, 31) && world.spawnEntityInWorld(visitor)) {
                state.remaining--;
                dirty(world, state);
            }
        }
        if (now < state.nextBoss || state.bosses == 3) return;
        boolean dullahan = (state.bosses & 1) == 0 && ((state.bosses & 2) != 0 || world.rand.nextInt(10) < 6);
        OccultSamhainBoss boss = dullahan ? new OccultSamhainBoss.Dullahan(world) : new OccultSamhainBoss.Aillen(world);
        if (!position(world, anchor, boss, 17, 39) || !world.spawnEntityInWorld(boss)) {
            state.nextBoss = now + 100;
            return;
        }
        boss.seasonal(night);
        if (boss instanceof OccultSamhainBoss.Dullahan) ((OccultSamhainBoss.Dullahan) boss).spawnMount();
        state.bosses |= dullahan ? 1 : 2;
        state.nextBoss = now + 3600;
        dirty(world, state);
        CultStatue.tell(anchor, dullahan ? "samhain.dullahan" : "samhain.aillen");
        world.playSoundAtEntity(boss, "mob.wither.spawn", 0.7F, 1);
    }

    static void killed(OccultSamhainBoss boss, long night) {
        State state = state(boss.worldObj);
        if (state.night != night) return;
        state.bosses &= boss instanceof OccultSamhainBoss.Dullahan ? ~1 : ~2;
        dirty(boss.worldObj, state);
    }

    private static void announce(World world, State state, long night, long now, EntityPlayer player) {
        if (state.night == night) return;
        state.night = night;
        state.remaining = 19;
        state.bosses = 0;
        state.nextWave = now;
        state.nextBoss = now + 3600;
        dirty(world, state);
        CultStatue.tell(player, "samhain.begin");
        world.playSoundAtEntity(player, "mob.wither.spawn", 0.8F, 1);
    }

    private static boolean position(World world, EntityPlayer player, EntityLiving creature, int inner, int outer) {
        int px = MathHelper.floor_double(player.posX), py = MathHelper.floor_double(player.boundingBox.minY);
        int pz = MathHelper.floor_double(player.posZ);
        for (int trial = 0; trial < 10; trial++) {
            int dx = world.rand.nextInt(outer * 2 + 1) - outer, dz = world.rand.nextInt(outer * 2 + 1) - outer;
            int d = Math.max(Math.abs(dx), Math.abs(dz));
            if (d < inner) continue;
            int x = px + dx, z = pz + dz;
            if (!world.checkChunksExist(x - 1, 0, z - 1, x + 1, 0, z + 1)) continue;
            for (int i = 0; i < 13; i++) {
                int y = py + ((i & 1) == 0 ? i / 2 : -(i + 1) / 2);
                if (y < 2 || y > world.getActualHeight() - 4 || !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) continue;
                if (!(world.isAirBlock(x, y, z) && world.isAirBlock(x, y + 1, z) && world.isAirBlock(x, y + 2, z))) continue;
                creature.setPosition(x + 0.5, y, z + 0.5);
                if (world.checkNoEntityCollision(creature.boundingBox)
                        && world.getCollidingBoundingBoxes(creature, creature.boundingBox).isEmpty()) return true;
            }
        }
        return false;
    }

    private static void dirty(World world, State state) {
        if (!state.saved) {
            world.perWorldStorage.setData(SAVE_ID, state);
            state.saved = true;
        }
        state.markDirty();
    }

    public static final class State extends WorldSavedData {
        private long manualUntil;
        private long night = NEVER;
        private long nextWave;
        private long nextBoss;
        private int remaining;
        private int bosses;
        private boolean saved;

        public State(String id) { super(id); }

        @Override public void readFromNBT(NBTTagCompound nbt) {
            manualUntil = nbt.getLong("ManualUntil");
            night = nbt.hasKey("Night", 4) ? nbt.getLong("Night") : NEVER;
            nextWave = nbt.getLong("NextWave");
            nextBoss = nbt.getLong("NextBoss");
            remaining = MathHelper.clamp_int(nbt.getInteger("Remaining"), 0, 19);
            bosses = nbt.getByte("Bosses") & 3;
            saved = true;
        }

        @Override public void writeToNBT(NBTTagCompound nbt) {
            nbt.setLong("ManualUntil", manualUntil);
            nbt.setLong("Night", night);
            nbt.setLong("NextWave", nextWave);
            nbt.setLong("NextBoss", nextBoss);
            nbt.setInteger("Remaining", remaining);
            nbt.setByte("Bosses", (byte) bosses);
        }
    }
}
