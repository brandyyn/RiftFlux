package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

final class ChthonicKnife extends ItemSword {
    static final int MAX_CHARGES = 2;
    private static final String CHARGES = "MysticCharges";
    private static final int TAINT_REQUIRED = 100;
    private static final int MANA_COST = 5;
    private static final int RANGE = 40;
    private static final int[] ADJACENT = {1, 0, -1, 0, 0, 1, 0, -1};
    private static final int CALL_INTERVAL = 60;
    private static final int[] COMPANION_SITES = {2, 0, 2, 2, 0, 2, -2, 2, -2, 0, -2, -2, 0, -2, 2, -2};

    ChthonicKnife() {
        super(ToolMaterial.IRON);
        setUnlocalizedName("riftflux.occultwhispers.chthonic_knife");
        setTextureName("riftflux:occultwhispers/cthonicknife");
        setCreativeTab(CreativeTabs.tabCombat);
        setMaxDamage(400);
    }

    static boolean isMystic(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey(CHARGES, 3);
    }

    static int charges(ItemStack stack) {
        return MathHelper.clamp_int(stack.getTagCompound().getInteger(CHARGES), 0, MAX_CHARGES);
    }

    static void setCharges(ItemStack stack, int charges) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setInteger(CHARGES, charges);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.chthonic_knife"));
        if (isMystic(stack)) {
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.mystic_knife",
                    charges(stack), MAX_CHARGES, TAINT_REQUIRED, MANA_COST));
        } else {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.chthonic_knife.companion"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.chthonic_knife.kraken"));
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.chthonic_knife.rites"));
        }
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return isMystic(stack) ? EnumAction.bow : super.getItemUseAction(stack);
    }

    @Override
    public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player) {
        Block block = world.getBlock(x, y, z);
        return block instanceof BaphometStatue || block instanceof ZeusStatue;
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        return !world.isRemote && !isMystic(stack) && OccultKnifeRites.invoke(stack, player, world, x, y, z, side);
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (player.worldObj.isRemote || isMystic(stack)) {
            return;
        }
        int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
        if (!player.isSneaking()) {
            if (elapsed % 20 == 0) OccultKnifeRites.channel(player, elapsed);
            return;
        }
        if (elapsed % CALL_INTERVAL != 0) return;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if ("poseidon".equals(data.cult)) {
            OccultSeaRites.call(player, data);
            return;
        }
        if (!"cernunnos".equals(data.cult) || data.faith < 130 || !data.hasMana(player, 3)) {
            return;
        }
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.boundingBox.minY);
        int z = MathHelper.floor_double(player.posZ);
        if (!player.isPotionActive(Potion.regeneration)
                && !MeditationMat.isNearNature(world, x, y, z)) {
            return;
        }
        EntityTameable companion = world.rand.nextBoolean() ? new EntityWolf(world) : new OccultOwl(world);
        int start = world.rand.nextInt(COMPANION_SITES.length / 2);
        for (int offset = 0; offset < COMPANION_SITES.length / 2; offset++) {
            int index = 2 * ((start + offset) % (COMPANION_SITES.length / 2));
            double spawnX = x + COMPANION_SITES[index] + 0.5;
            double spawnZ = z + COMPANION_SITES[index + 1] + 0.5;
            if (!isSafeDestination(world, companion, spawnX, y, spawnZ)) {
                continue;
            }
            companion.setLocationAndAngles(spawnX, y, spawnZ, player.rotationYaw, 0.0F);
            if (!world.checkNoEntityCollision(companion.boundingBox)) {
                continue;
            }
            companion.func_152115_b(player.getUniqueID().toString());
            companion.setTamed(true);
            companion.setHealth(companion.getMaxHealth());
            if (world.spawnEntityInWorld(companion)) {
                data.faith -= 2;
                data.spendMana(player, 3);
                world.playSoundAtEntity(companion, "dig.grass", 1.0F, 1.0F);
            }
            return;
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        if (world.isRemote || !isMystic(stack)) {
            return;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        int charges = charges(stack);
        if (charges == 0 || !data.hasSoul() || data.soulTaint() < TAINT_REQUIRED || !data.hasMana(player, MANA_COST)) {
            CultStatue.tell(player, "mystic_knife.requirements", TAINT_REQUIRED, MANA_COST);
            return;
        }
        EntityLivingBase target = lookedAt(world, player, RANGE);
        if (target == null) {
            CultStatue.tell(player, "mystic_knife.no_target");
            return;
        }
        double y = target.boundingBox.minY + player.posY - player.boundingBox.minY;
        for (int i = 0; i < ADJACENT.length; i += 2) {
            double x = target.posX + ADJACENT[i];
            double z = target.posZ + ADJACENT[i + 1];
            if (!isSafeDestination(world, player, x, y, z)) {
                continue;
            }
            EnderTeleportEvent event = new EnderTeleportEvent(player, x, y, z, 0);
            if (MinecraftForge.EVENT_BUS.post(event)
                    || !isSafeDestination(world, player, event.targetX, event.targetY, event.targetZ)) {
                return;
            }
            player.setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
            player.fallDistance = 0.0F;
            data.spendMana(player, MANA_COST);
            setCharges(stack, charges - 1);
            world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);
            return;
        }
        CultStatue.tell(player, "mystic_knife.no_space");
    }

    static EntityLivingBase lookedAt(World world, EntityPlayer player, int range) {
        Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 direction = player.getLook(1.0F);
        double distanceLimit = loadedRayDistance(world, start, direction, range);
        if (distanceLimit <= 0.0) {
            return null;
        }
        Vec3 end = start.addVector(direction.xCoord * distanceLimit, direction.yCoord * distanceLimit,
                direction.zCoord * distanceLimit);
        AxisAlignedBB bounds = player.boundingBox.addCoord(direction.xCoord * distanceLimit,
                direction.yCoord * distanceLimit, direction.zCoord * distanceLimit).expand(1, 1, 1);
        MovingObjectPosition wall = world.rayTraceBlocks(Vec3.createVectorHelper(start.xCoord, start.yCoord, start.zCoord), end);
        double nearest = wall == null ? distanceLimit * distanceLimit : start.squareDistanceTo(wall.hitVec);
        EntityLivingBase target = null;
        for (Object candidate : world.getEntitiesWithinAABB(EntityLivingBase.class, bounds)) {
            EntityLivingBase living = (EntityLivingBase) candidate;
            if (living == player || !living.isEntityAlive() || !living.canBeCollidedWith()) {
                continue;
            }
            MovingObjectPosition hit = living.boundingBox.calculateIntercept(start, end);
            if (hit != null) {
                double distance = start.squareDistanceTo(hit.hitVec);
                if (distance < nearest) {
                    nearest = distance;
                    target = living;
                }
            }
        }
        return target;
    }

    static MovingObjectPosition lookedAtBlock(World world, EntityPlayer player, int range, boolean liquids) {
        Vec3 start = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1.0F);
        double distance = loadedRayDistance(world, start, look, range);
        if (distance <= 0.0) {
            return null;
        }
        Vec3 end = start.addVector(look.xCoord * distance, look.yCoord * distance, look.zCoord * distance);
        return world.func_147447_a(start, end, liquids, false, false);
    }

    static double loadedRayDistance(World world, Vec3 start, Vec3 direction, int range) {
        int chunkX = MathHelper.floor_double(start.xCoord) >> 4;
        int chunkZ = MathHelper.floor_double(start.zCoord) >> 4;
        int stepX = direction.xCoord > 0 ? 1 : -1;
        int stepZ = direction.zCoord > 0 ? 1 : -1;
        double strideX = direction.xCoord == 0.0 ? Double.POSITIVE_INFINITY : 16.0 / Math.abs(direction.xCoord);
        double strideZ = direction.zCoord == 0.0 ? Double.POSITIVE_INFINITY : 16.0 / Math.abs(direction.zCoord);
        double nextX = direction.xCoord == 0.0 ? Double.POSITIVE_INFINITY
                : ((long) (chunkX + (stepX > 0 ? 1 : 0)) * 16 - start.xCoord) / direction.xCoord;
        double nextZ = direction.zCoord == 0.0 ? Double.POSITIVE_INFINITY
                : ((long) (chunkZ + (stepZ > 0 ? 1 : 0)) * 16 - start.zCoord) / direction.zCoord;
        double enteredAt = 0.0;
        while (enteredAt <= range) {
            if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
                // Keep block rays in the last loaded chunk, while still allowing nearer targets.
                return Math.max(0.0, enteredAt - 0.0001);
            }
            enteredAt = Math.min(nextX, nextZ);
            if (nextX == enteredAt) {
                chunkX += stepX;
                nextX += strideX;
            }
            if (nextZ == enteredAt) {
                chunkZ += stepZ;
                nextZ += strideZ;
            }
        }
        return range;
    }

    static boolean isSafeDestination(World world, EntityLivingBase player, double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return false;
        }
        AxisAlignedBB bounds = player.boundingBox.getOffsetBoundingBox(x - player.posX, y - player.posY, z - player.posZ);
        return bounds.minY >= 1 && bounds.maxY < world.getActualHeight() && chunksLoaded(world, bounds)
                && world.getCollidingBoundingBoxes(player, bounds).isEmpty() && !world.isAnyLiquid(bounds)
                && World.doesBlockHaveSolidTopSurface(world, MathHelper.floor_double(x),
                        MathHelper.floor_double(bounds.minY - 0.01), MathHelper.floor_double(z));
    }

    private static boolean chunksLoaded(World world, AxisAlignedBB bounds) {
        return world.checkChunksExist(MathHelper.floor_double(bounds.minX), 0, MathHelper.floor_double(bounds.minZ),
                MathHelper.floor_double(bounds.maxX), 0, MathHelper.floor_double(bounds.maxZ));
    }
}
