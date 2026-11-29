package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.world.BlockEvent;

public final class OccultCordyceps extends BlockContainer {
    private static final String OWNER = "RiftFluxOccultFungalOwner";
    private static final int PERIOD = 12000;
    private static final int[] AXES = {-1, 0, 1, 0, 0, -1, 0, 1};
    private static final Map<EntityCreature, UUID> THRALLS = new WeakHashMap<>();
    private static Block colony;

    private OccultCordyceps() {
        super(Material.plants);
        setBlockName("riftflux.occultwhispers.cordyceps");
        setBlockTextureName("riftflux:occultwhispers/cordyceps");
        setBlockBounds(0.15F, 0, 0.15F, 0.85F, 0.6F, 0.85F);
        setHardness(0.2F);
        setStepSound(soundTypeGrass);
    }

    static void register() {
        colony = new OccultCordyceps();
        GameRegistry.registerBlock(colony, null, "occultwhispers_cordyceps");
        GameRegistry.registerTileEntity(ColonyTile.class, "riftflux.occultwhispers.cordyceps");
        MinecraftForge.EVENT_BUS.register(new ThrallEvents());
    }

    @Override public boolean isOpaqueCube() { return false; }
    @Override public boolean renderAsNormalBlock() { return false; }
    @Override public int getRenderType() { return 1; }
    @Override public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) { return null; }
    @Override public TileEntity createNewTileEntity(World world, int metadata) { return new ColonyTile(); }

    static boolean plant(World world, EntityPlayer player, ItemStack held, int x, int y, int z) {
        for (int i = 0; i < AXES.length; i += 2) {
            int bx = x + AXES[i], bz = z + AXES[i + 1];
            if (!world.blockExists(bx, y, bz)) return false;
            Block mushroom = world.getBlock(bx, y, bz);
            if (mushroom != Blocks.brown_mushroom && mushroom != Blocks.red_mushroom) return false;
            if (!world.canMineBlock(player, bx, y, bz) || !player.canPlayerEdit(bx, y, bz, 1, held)
                    || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(bx, y, bz, world, mushroom,
                            world.getBlockMetadata(bx, y, bz), player)) || world.getBlock(bx, y, bz) != mushroom) return false;
        }
        int quadrant = world.rand.nextInt(4) * 2;
        int bx = x + AXES[quadrant], bz = z + AXES[quadrant + 1];
        if (!world.setBlock(bx, y, bz, colony)) return false;
        ColonyTile tile = (ColonyTile) world.getTileEntity(bx, y, bz);
        tile.owner = player.getUniqueID();
        tile.markDirty();
        for (int i = 0; i < AXES.length; i += 2) {
            if (i != quadrant) world.setBlockToAir(x + AXES[i], y, z + AXES[i + 1]);
        }
        world.scheduleBlockUpdate(bx, y, bz, colony, PERIOD);
        world.playSoundEffect(bx + 0.5, y + 0.25, bz + 0.5, "mob.slime.big", 0.65F, 0.8F);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        TileEntity raw = world.getTileEntity(x, y, z);
        if (!(raw instanceof ColonyTile)) return;
        UUID id = ((ColonyTile) raw).owner;
        if (id == null) return;
        world.scheduleBlockUpdate(x, y, z, this, PERIOD);
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(id);
        if (owner == null || owner.worldObj != world) return;
        AxisAlignedBB volume = AxisAlignedBB.getBoundingBox(x - 30, y - 12, z - 30, x + 30, y + 12, z + 30);
        List<EntityLivingBase> creatures = world.getEntitiesWithinAABB(EntityLivingBase.class, volume);
        EntityLivingBase chosen = null;
        double best = 900;
        for (EntityLivingBase target : creatures) {
            if (target == owner || !target.isEntityAlive() || target.getMaxHealth() >= 50
                    || target instanceof EntityCreature && THRALLS.containsKey(target)) continue;
            if (target instanceof EntityPlayer && !owner.canAttackPlayer((EntityPlayer) target)
                    && !"cernunnos".equals(OccultWhispersPlayerData.get((EntityPlayer) target).cult)) continue;
            double distance = target.getDistanceSq(x + 0.5, y + 0.5, z + 0.5);
            if (distance < best) {
                best = distance;
                chosen = target;
            }
        }
        if (chosen == null) return;
        if (chosen instanceof EntityPlayer) {
            if ("cernunnos".equals(OccultWhispersPlayerData.get((EntityPlayer) chosen).cult)) {
                chosen.heal(5);
                chosen.addPotionEffect(new PotionEffect(Potion.regeneration.id, 160, 1));
            } else {
                chosen.attackEntityFrom(DamageSource.causeIndirectMagicDamage(owner, owner), 5);
                chosen.addPotionEffect(new PotionEffect(Potion.poison.id, 120, 1));
            }
        } else if (chosen instanceof EntityCreature) {
            EntityCreature host = (EntityCreature) chosen;
            if (!(host instanceof net.minecraft.entity.passive.EntityTameable)
                    || !((net.minecraft.entity.passive.EntityTameable) host).isTamed()) {
                host.getEntityData().setString(OWNER, id.toString());
                attach(host, id);
                host.addPotionEffect(new PotionEffect(Potion.poison.id, 80, 0));
            }
        }
        ((WorldServer) world).func_147487_a("witchMagic", chosen.posX, chosen.posY + 0.6, chosen.posZ,
                20, 0.4, 0.45, 0.4, 0.06);
    }

    private static void attach(EntityCreature host, UUID owner) {
        if (THRALLS.containsKey(host)) return;
        THRALLS.put(host, owner);
        host.setAttackTarget(null);
        host.targetTasks.addTask(0, new GuardTask(host, owner));
    }

    static boolean isOwned(EntityCreature creature, EntityPlayer player) {
        return player.getUniqueID().equals(THRALLS.get(creature));
    }

    private static final class GuardTask extends EntityAIBase {
        private final EntityCreature host;
        private final UUID ownerId;
        private EntityLivingBase target;

        GuardTask(EntityCreature host, UUID ownerId) {
            this.host = host;
            this.ownerId = ownerId;
            setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
            if (owner == null || owner.worldObj != host.worldObj || host.getDistanceSqToEntity(owner) > 256) return false;
            target = owner.getAITarget();
            return target != null && target != host && target != host.getAttackTarget()
                    && host.getDistanceSqToEntity(target) <= 256 && OccultElementalField.eligible(owner, target)
                    && (!(target instanceof EntityCreature) || !isOwned((EntityCreature) target, owner));
        }

        @Override public boolean continueExecuting() { return false; }
        @Override public void startExecuting() { host.setAttackTarget(target); target = null; }
    }

    public static final class ColonyTile extends TileEntity {
        private UUID owner;
        @Override public boolean canUpdate() { return false; }
        @Override public void writeToNBT(NBTTagCompound data) {
            super.writeToNBT(data);
            if (owner != null) data.setString("Owner", owner.toString());
        }
        @Override public void readFromNBT(NBTTagCompound data) {
            super.readFromNBT(data);
            owner = parseOwner(data.getString("Owner"));
        }
    }

    private static UUID parseOwner(String value) {
        if (value.isEmpty()) return null;
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException malformedSavedId) {
            return null;
        }
    }

    public static final class ThrallEvents {
        @SubscribeEvent
        public void load(EntityJoinWorldEvent event) {
            if (event.world.isRemote || !(event.entity instanceof EntityCreature)
                    || !(event.entity instanceof EntityCustomDataAccessor)) return;
            NBTTagCompound data = ((EntityCustomDataAccessor) event.entity).riftflux$getCustomEntityDataOrNull();
            if (data == null || !data.hasKey(OWNER, 8)) return;
            UUID owner = parseOwner(data.getString(OWNER));
            if (owner != null) attach((EntityCreature) event.entity, owner);
        }

        @SubscribeEvent
        public void protectOwner(LivingSetAttackTargetEvent event) {
            if (!event.entity.worldObj.isRemote && event.entity instanceof EntityCreature && event.target instanceof EntityPlayer
                    && isOwned((EntityCreature) event.entity, (EntityPlayer) event.target)) {
                ((EntityCreature) event.entity).setAttackTarget(null);
            }
        }

        @SubscribeEvent
        public void protectOwner(LivingAttackEvent event) {
            Entity source = event.source.getEntity();
            if (!event.entity.worldObj.isRemote && event.entity instanceof EntityPlayer && source instanceof EntityCreature
                    && isOwned((EntityCreature) source, (EntityPlayer) event.entity)) event.setCanceled(true);
        }
    }
}
