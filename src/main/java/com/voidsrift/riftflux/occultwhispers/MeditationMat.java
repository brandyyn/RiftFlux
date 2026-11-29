package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.IPlantable;

public final class MeditationMat extends Block {
    private static final int MINUTE = 1200;
    private static final int SESSION_DURATION = 10 * MINUTE;
    private static final int NATURE_RADIUS = 11;

    private MeditationMat() {
        super(Material.cloth);
        setBlockName("riftflux.occultwhispers.meditation_mat");
        setBlockTextureName("riftflux:occultwhispers/medmat");
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(0.3F);
        setStepSound(soundTypeCloth);
        setBlockBounds(0, 0, 0, 1, 0.125F, 1);
        setLightOpacity(0);
    }

    static void register() {
        MeditationMat mat = new MeditationMat();
        GameRegistry.registerBlock(mat, MatItem.class, "occultwhispers_meditation_mat");
        GameRegistry.addRecipe(new ItemStack(mat), "WWW", "WGW", "WWW", 'W', Blocks.wool, 'G', Items.nether_wart);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    static boolean isNearNature(World world, int x, int y, int z) {
        if (world.blockExists(x, y - 1, z) && isNature(world.getBlock(x, y - 1, z))) {
            return true;
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int sampleX = x + dx;
                int sampleZ = z + dz;
                if (!world.getChunkProvider().chunkExists(sampleX >> 4, sampleZ >> 4)) {
                    continue;
                }
                Chunk chunk = world.getChunkFromBlockCoords(sampleX, sampleZ);
                for (int sampleY = Math.max(0, y - 2); sampleY < Math.min(y + 4, world.getActualHeight()); sampleY++) {
                    if (isNature(chunk.getBlock(sampleX & 15, sampleY, sampleZ & 15))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isNature(Block block) {
        Material material = block.getMaterial();
        return block instanceof IPlantable || block instanceof IGrowable || material == Material.plants
                || material == Material.grass || material == Material.ground || material == Material.wood
                || material == Material.leaves || material == Material.vine;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
            int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) {
            return true;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        long now = world.getTotalWorldTime();
        if (data.meditation != null) {
            data.meditation = null;
            CultStatue.tell(player, "meditation.stopped");
        } else if (data.meditationRestUntil > now) {
            CultStatue.tell(player, "meditation.rest", (data.meditationRestUntil - now + 19) / 20);
        } else {
            data.maximumMana(player);
            data.meditation = new Session(this, world.provider.dimensionId, x, y, z, now);
            CultStatue.tell(player, "meditation.started");
        }
        return true;
    }

    public static final class MatItem extends ItemBlock {
        public MatItem(Block block) {
            super(block);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.meditation_mat"));
        }
    }

    static final class Session {
        private final MeditationMat mat;
        private final int dimension;
        private final int x;
        private final int y;
        private final int z;
        private final long end;
        private long nextInsight;
        private long nextNaturePrayer;
        private int natureColumn;

        Session(MeditationMat mat, int dimension, int x, int y, int z, long now) {
            this.mat = mat;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            end = now + SESSION_DURATION;
            nextInsight = now + MINUTE;
            nextNaturePrayer = now + MINUTE / 2;
        }

        void update(EntityPlayer player, OccultWhispersPlayerData data) {
            if ((player.ticksExisted + player.getEntityId()) % 20 != 0) {
                return;
            }
            World world = player.worldObj;
            if (world.provider.dimensionId != dimension || player.isSneaking() || player.isDead
                    || player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) > 4.0
                    || !world.blockExists(x, y, z) || world.getBlock(x, y, z) != mat) {
                data.meditation = null;
                CultStatue.tell(player, "meditation.stopped");
                return;
            }
            long now = world.getTotalWorldTime();
            if (now >= nextNaturePrayer && "cernunnos".equals(data.cult) && data.faith > 0) {
                updateNaturePrayer(player, data, world, now);
            }
            if (now >= nextInsight) {
                rollInsight(player, data);
                nextInsight = now + (world.rand.nextInt(3) == 0 ? 2 * MINUTE : MINUTE);
            }
            if (now >= end) {
                data.meditation = null;
                data.meditationRestUntil = now + ("cernunnos".equals(data.cult) ? SESSION_DURATION / 2 : SESSION_DURATION);
                CultStatue.tell(player, "meditation.finished");
            }
        }

        private void updateNaturePrayer(EntityPlayer player, OccultWhispersPlayerData data, World world, long now) {
            boolean natural = player.isPotionActive(Potion.regeneration)
                    || isNature(world.getBlock(x, y - 1, z));
            final int width = 2 * NATURE_RADIUS + 1;
            // At most 32 columns per active check, and only after the prayer deadline.
            // The player can change the surroundings without a block state notification to the mat.
            for (int budget = 32; !natural && budget > 0 && natureColumn < width * width; budget--) {
                int sampleX = x + natureColumn % width - NATURE_RADIUS;
                int sampleZ = z + natureColumn / width - NATURE_RADIUS;
                natureColumn++;
                if (!world.getChunkProvider().chunkExists(sampleX >> 4, sampleZ >> 4)) {
                    continue;
                }
                Chunk chunk = world.getChunkFromBlockCoords(sampleX, sampleZ);
                int top = Math.min(y + NATURE_RADIUS, world.getActualHeight() - 1);
                for (int sampleY = Math.max(0, y - 10); sampleY <= top; sampleY++) {
                    if (isNature(chunk.getBlock(sampleX & 15, sampleY, sampleZ & 15))) {
                        natural = true;
                        break;
                    }
                }
            }
            if (natural) {
                int gain = Math.min(Integer.MAX_VALUE - data.faith, player.getRNG().nextInt(8));
                data.faith += gain;
                if (gain > 0) {
                    CultStatue.tell(player, "meditation.nature_faith", gain, data.faith);
                }
            }
            if (natural || natureColumn == width * width) {
                nextNaturePrayer = now + MINUTE / 2;
                natureColumn = 0;
            }
        }

        private static void rollInsight(EntityPlayer player, OccultWhispersPlayerData data) {
            Random random = player.getRNG();
            if (random.nextInt(4) == 0) {
                data.knowledge += Math.min(Integer.MAX_VALUE - data.knowledge, Math.max(1, random.nextInt(6)));
                CultStatue.tell(player, "meditation.knowledge", data.knowledge);
            }
            if (random.nextInt(3) == 0) {
                data.increaseMaximumMana(player, Math.max(1, random.nextInt(8)));
                CultStatue.tell(player, "meditation.mana", data.maximumMana(player));
            }
            if (random.nextInt(15) == 0) {
                data.changeSoulTaint(player, 2);
                CultStatue.tell(player, "meditation.taint", data.soulTaint());
            }
        }
    }
}
