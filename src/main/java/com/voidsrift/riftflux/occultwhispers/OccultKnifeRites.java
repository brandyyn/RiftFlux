package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.world.BlockEvent;

final class OccultKnifeRites {
    private static final String NS = "riftflux.occultwhispers.";
    private static BaphometStatue rites;
    private static Block[] original;
    private static Block[] illusions;
    private static Block iceRune;
    private static Block decayingLogs;
    private static Block decayingLeaves;

    private OccultKnifeRites() {}

    static void register(BaphometStatue circles) {
        rites = circles;
        original = new Block[]{Blocks.stone, Blocks.dirt, Blocks.grass, Blocks.netherrack, Blocks.glass};
        String[] names = {"stone", "dirt", "grass", "netherrack", "invisible"};
        illusions = new Block[original.length];
        for (int i = 0; i < original.length; i++) {
            String id = "illusion_" + names[i];
            illusions[i] = new Illusion(original[i], i == 4).setBlockName(NS + id);
            GameRegistry.registerBlock(illusions[i], null, "occultwhispers_" + id);
        }
        iceRune = new Illusion(Blocks.snow_layer, false).setBlockName(NS + "ice_rune");
        GameRegistry.registerBlock(iceRune, null, "occultwhispers_ice_rune");
        decayingLogs = decay("decaying_lumber", Blocks.log);
        decayingLeaves = decay("decaying_leaves", Blocks.leaves);
    }

    private static Block decay(String id, Block sprite) {
        Block block = new Decay(sprite).setBlockName(NS + id);
        GameRegistry.registerBlock(block, null, "occultwhispers_" + id);
        return block;
    }

    static Block decayingLumber() { return decayingLogs; }

    static boolean invoke(ItemStack knife, EntityPlayer player, World world, int x, int y, int z, int face) {
        Block block = world.getBlock(x, y, z);
        Block chalk = rites.chalkMark();
        OccultWhispersPlayerData state = OccultWhispersPlayerData.get(player);
        if (block instanceof OccultGhostStag.Shrine && player.isSneaking()) {
            return OccultGhostStag.invoke(world, player, knife, state, x, y, z, face);
        }
        if ("amun_ra".equals(state.cult) && state.faith >= 110) {
            if (block != chalk && BaphometStatue.isLoadedBlock(world, x, y + 1, z, chalk)) {
                Block replacement = null;
                for (int i = 0; i < original.length; i++) {
                    if (block == original[i]) {
                        replacement = illusions[i];
                        break;
                    }
                }
                if (replacement == null || !state.hasMana(player, 4)
                        || !mayEdit(knife, player, world, x, y + 1, z, face, chalk)
                        || !mayEdit(knife, player, world, x, y, z, face, block)
                        || world.getBlock(x, y + 1, z) != chalk || !replace(world, player, x, y, z, block, replacement)) return false;
                if (world.getBlock(x, y + 1, z) == chalk) world.setBlockToAir(x, y + 1, z);
                pay(player, state, 2, 4);
                return true;
            }
            if (block == chalk && state.faith >= 450 && state.hasMana(player, 10)
                    && mayEdit(knife, player, world, x, y, z, face, chalk)
                    && field(world, player, x + 0.5, y, z + 0.5, OccultElementalField.DENSE_SMOKE, state.faith, null)) {
                world.setBlockToAir(x, y, z);
                pay(player, state, 2, 10);
                return true;
            }
        }
        if (block != chalk) return false;
        switch (state.cult) {
            case "poseidon":
                if (state.faith < 120 || !state.hasMana(player, 5)) return false;
                waterBlindness(player, state.faith);
                pay(player, state, 2, 5);
                return true;
            case "zeus":
                if (state.faith < 220 || !state.hasMana(player, 7) || !lightning(world, player)
                        || !BaphometStatue.isLoadedBlock(world, x, y - 1, z, Blocks.cauldron)
                        || !player.inventory.hasItem(Items.bone) || !mayEdit(knife, player, world, x, y, z, face, chalk)
                        || !field(world, player, x + 0.5, y, z + 0.5, OccultElementalField.TORNADO, state.faith, null)) return false;
                if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(Items.bone);
                world.setBlockToAir(x, y, z);
                pay(player, state, 5, 7);
                return true;
            case "boreas":
                if (state.faith < 225 || !state.hasMana(player, 5) || !BoreasStatue.isWinter(world, player)
                        || !mayEdit(knife, player, world, x, y, z, face, chalk)
                        || !(player instanceof EntityPlayerMP)) return false;
                OccultFrostField frost = new OccultFrostField(world, (EntityPlayerMP) player, state.faith, false);
                frost.setPosition(x + 0.5, y + 0.3, z + 0.5);
                if (!world.spawnEntityInWorld(frost)) return false;
                if (!replace(world, player, x, y, z, chalk, iceRune)) { frost.setDead(); return false; }
                pay(player, state, 3, 5);
                return true;
            default: return false;
        }
    }

    static void channel(EntityPlayer player, int elapsed) {
        World world = player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if ("zeus".equals(data.cult) && elapsed % 60 == 0 && data.faith >= 270 && data.hasMana(player, 5)
                && lightning(world, player)) {
            Vec3 view = player.getLookVec();
            if (field(world, player, player.posX + view.xCoord * 3, player.posY + 1, player.posZ + view.zCoord * 3,
                    OccultElementalField.WIND_FRONT, data.faith, view)) pay(player, data, 2, 5);
            return;
        }
        if (!"cernunnos".equals(data.cult) || data.faith < 200
                || !(player.isPotionActive(Potion.regeneration) || MeditationMat.isNearNature(world,
                        MathHelper.floor_double(player.posX), MathHelper.floor_double(player.boundingBox.minY),
                        MathHelper.floor_double(player.posZ)))) return;

        MovingObjectPosition hit = ChthonicKnife.lookedAtBlock(world, player, 24, false);
        if (hit == null) return;
        int x = hit.blockX, y = hit.blockY, z = hit.blockZ;
        if (elapsed % 60 == 0 && world.getBlock(x, y, z) == Blocks.cauldron && rites.hasTinyMarks(world, x, y, z)
                && data.hasMana(player, 10) && player.inventory.hasItem(Items.rotten_flesh)) {
            if (wither(world, player, x, y, z)) {
                if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(Items.rotten_flesh);
                pay(player, data, 6, 10);
            }
        } else if (data.faith >= 333 && data.hasMana(player, 2)) {
            blight((WorldServer) world, player, x + 0.5, y + 0.5, z + 0.5, data.faith);
            data.spendMana(player, 2);
        }
    }

    private static boolean wither(World world, EntityPlayer owner, int x, int y, int z) {
        boolean changed = false;
        for (int bx = x - 2; bx <= x + 2; bx++) {
            for (int bz = z - 2; bz <= z + 2; bz++) {
                if (!world.blockExists(bx, y, bz)) continue;
                for (int by = Math.max(1, y - 3), end = Math.min(world.getActualHeight() - 2, y + 9); by <= end; by++) {
                    Block block = world.getBlock(bx, by, bz);
                    final Block decay;
                    if (block == Blocks.log || block == Blocks.log2) decay = decayingLogs;
                    else if (block == Blocks.leaves || block == Blocks.leaves2) decay = decayingLeaves;
                    else continue;
                    if (mayEdit(owner.getHeldItem(), owner, world, bx, by, bz, 1, block)
                            && replace(world, owner, bx, by, bz, block, decay)) changed = true;
                }
            }
        }
        return changed;
    }

    private static boolean field(World world, EntityPlayer owner, double x, double y, double z, int kind, int faith, Vec3 heading) {
        if (!world.blockExists(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z))) return false;
        OccultElementalField field = new OccultElementalField(world, owner, kind, faith);
        field.setPosition(x, y, z);
        if (heading != null) field.setDirection((float) heading.xCoord, (float) heading.zCoord);
        return world.spawnEntityInWorld(field);
    }

    private static boolean lightning(World world, EntityPlayer player) {
        return !player.onGround || world.isRaining() || world.isThundering() || player.isPotionActive(Potion.damageBoost);
    }

    @SuppressWarnings("unchecked")
    private static void waterBlindness(EntityPlayer caster, int faith) {
        double x = caster.posX, y = caster.posY, z = caster.posZ;
        List<EntityLivingBase> targets = caster.worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - 7, y - 3, z - 7, x + 7, y + 7, z + 7));
        for (EntityLivingBase target : targets) {
            if (caster.getDistanceSqToEntity(target) < 49 && OccultElementalField.eligible(caster, target)) {
                int duration = Math.min(1000, faith);
                target.addPotionEffect(new PotionEffect(Potion.blindness.id, duration, 0));
                target.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, duration, Math.min(4, faith / 100)));
            }
        }
        ((WorldServer) caster.worldObj).func_147487_a("splash", x, y + 0.5, z, 30, 3, 0.4, 3, 0.03);
    }

    @SuppressWarnings("unchecked")
    private static void blight(WorldServer world, EntityPlayer caster, double x, double y, double z, int faith) {
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - 3, y - 3, z - 3, x + 3, y + 3, z + 3));
        for (EntityLivingBase target : targets) {
            if (target.getDistanceSq(x, y, z) > 9 || !OccultElementalField.eligible(caster, target)) continue;
            target.addPotionEffect(new PotionEffect(Potion.poison.id, 65, Math.min(3, faith / 200)));
            target.addPotionEffect(new PotionEffect(Potion.weakness.id, 65, 1));
        }
        world.func_147487_a("mobSpell", x, y + 0.5, z, 18, 1.2, 0.4, 1.2, 0.03);
    }

    private static boolean mayEdit(ItemStack knife, EntityPlayer player, World world, int x, int y, int z,
            int side, Block from) {
        if (!BaphometStatue.isLoadedBlock(world, x, y, z, from) || !world.canMineBlock(player, x, y, z)
                || !player.canPlayerEdit(x, y, z, side, knife)) return false;
        int meta = world.getBlockMetadata(x, y, z);
        return !MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y, z, world, from, meta, player))
                && world.getBlock(x, y, z) == from;
    }

    private static boolean replace(World world, EntityPlayer player, int x, int y, int z, Block from, Block to) {
        if (world.getBlock(x, y, z) != from) return false;
        BlockSnapshot before = BlockSnapshot.getBlockSnapshot(world, x, y, z, 2);
        if (!world.setBlock(x, y, z, to, 0, 2)) return false;
        if (MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(before, from, player))) {
            before.restore(true, false);
            return false;
        }
        world.notifyBlocksOfNeighborChange(x, y, z, from);
        return true;
    }

    private static void pay(EntityPlayer player, OccultWhispersPlayerData data, int faith, int mana) {
        data.faith -= faith;
        data.spendMana(player, mana);
        player.worldObj.playSoundAtEntity(player, "random.fizz", 0.7F, 1);
    }

    private static final class Illusion extends Block {
        private final Block sprite;
        private final boolean invisible;

        Illusion(Block sprite, boolean invisible) {
            super(Material.carpet);
            this.sprite = sprite;
            this.invisible = invisible;
            setHardness(0.25F);
            setLightOpacity(0);
            if (sprite == Blocks.snow_layer) setBlockBounds(0, 0, 0, 1, 0.0625F, 1);
        }

        @Override public int getRenderType() { return invisible ? -1 : 0; }
        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) { return null; }
        @Override public int quantityDropped(Random random) { return 0; }
        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
            // getIcon uses the original block's stitched texture.
        }
        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) { return sprite.getIcon(side, 0); }
        @Override @SideOnly(Side.CLIENT)
        public int colorMultiplier(IBlockAccess world, int x, int y, int z) { return sprite.colorMultiplier(world, x, y, z); }
    }

    private static final class Decay extends Block {
        private final Block sprite;

        Decay(Block sprite) {
            super(sprite.getMaterial());
            this.sprite = sprite;
            setHardness(0.3F);
        }

        @Override public int quantityDropped(Random random) { return 0; }

        @Override
        public void onBlockAdded(World world, int x, int y, int z) {
            if (!world.isRemote) world.scheduleBlockUpdate(x, y, z, this, 80 + world.rand.nextInt(100));
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
            if (!world.isRemote) world.setBlockToAir(x, y, z);
        }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
            // getIcon uses the original block's stitched texture.
        }

        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int metadata) { return sprite.getIcon(side, 0); }
    }
}
