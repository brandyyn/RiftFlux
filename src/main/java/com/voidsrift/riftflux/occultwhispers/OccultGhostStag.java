package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

public final class OccultGhostStag extends EntityMob implements IEntityAdditionalSpawnData {
    private static Item offering;
    private UUID caster;
    private int siteX, siteY, siteZ;
    private boolean asleep;
    private long expiry;
    private long nextSeek;

    public OccultGhostStag(World world) {
        super(world);
        setSize(1.65F, 1.8F);
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIAttackOnCollide(this, 1, true));
        tasks.addTask(2, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true, false,
                new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity target) {
                        return caster == null || !caster.equals(target.getUniqueID());
                    }
                }));
    }

    static void register() {
        offering = Item.getItemFromBlock(GameRegistry.findBlock("riftflux", "occultwhispers_mucorales"));
        OccultEntityRegistry.registerModEntity(OccultGhostStag.class, "occultwhispers.ghost_stag",
                riftflux.instance, 80, 3, true);
    }

    static boolean invoke(World world, EntityPlayer player, ItemStack stack, OccultWhispersPlayerData data,
            int x, int y, int z, int face) {
        if (!"cernunnos".equals(data.cult) || data.faith < 320 || !data.hasMana(player, 10)
                || !player.inventory.hasItem(offering) || world.difficultySetting == EnumDifficulty.PEACEFUL
                || !BaphometStatue.isLoadedBlock(world, x, y - 1, z, Blocks.emerald_ore)
                || !world.canMineBlock(player, x, y - 1, z) || !player.canPlayerEdit(x, y - 1, z, face, stack)
                || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(x, y - 1, z, world, Blocks.emerald_ore,
                        world.getBlockMetadata(x, y - 1, z), player)) || world.getBlock(x, y - 1, z) != Blocks.emerald_ore) {
            CultStatue.tell(player, "cernunnos.stag_requirements");
            return true;
        }
        OccultGhostStag spirit = new OccultGhostStag(world);
        spirit.caster = player.getUniqueID();
        spirit.siteX = x;
        spirit.siteY = y;
        spirit.siteZ = z;
        spirit.expiry = world.getTotalWorldTime() + 24000;
        spirit.nextSeek = world.getTotalWorldTime() + 100;
        spirit.setForm(true);
        spirit.setPosition(x + 0.5, y + 1.0, z + 0.5);
        if (!world.spawnEntityInWorld(spirit)) return true;
        if (!world.setBlockToAir(x, y - 1, z)) {
            spirit.setDead();
            return true;
        }
        if (!player.capabilities.isCreativeMode) player.inventory.consumeInventoryItem(offering);
        data.faith -= 10;
        data.spendMana(player, 10);
        world.playSoundAtEntity(player, "ambient.weather.thunder", 0.7F, 1.1F);
        return true;
    }

    public boolean isDormant() { return asleep; }
    @Override protected boolean isAIEnabled() { return !asleep; }
    @Override protected boolean canDespawn() { return caster == null; }
    @Override public boolean canBeCollidedWith() { return !asleep && super.canBeCollidedWith(); }
    @Override protected void fall(float distance) {}

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(28);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.4);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
    }

    private void setForm(boolean asleep) {
        this.asleep = asleep;
        noClip = asleep;
        setSize(asleep ? 0.25F : 1.65F, asleep ? 0.25F : 1.8F);
    }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote || !asleep) {
            if (!worldObj.isRemote && expiry != 0 && worldObj.getTotalWorldTime() >= expiry) {
                setDead();
                return;
            }
            if (asleep) {
                if ((ticksExisted++ + getEntityId()) % 6 == 0) {
                    worldObj.spawnParticle("happyVillager", posX, posY + 0.15, posZ, 0, 0.03, 0);
                }
                return;
            }
            super.onUpdate();
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (now >= expiry || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            setDead();
        } else if (now >= nextSeek) {
            // An incursion has no nearby-target event in Forge 1.7.10.
            nextSeek = now + 40;
            awaken();
        }
    }

    @SuppressWarnings("unchecked")
    private void awaken() {
        List<EntityLivingBase> targets = worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(posX - 7, posY - 4, posZ - 7, posX + 7, posY + 4, posZ + 7));
        for (EntityLivingBase target : targets) {
            if (target == this || !target.isEntityAlive() || target instanceof OccultGhostStag || caster.equals(target.getUniqueID())
                    || (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.disableDamage)) continue;
            setForm(false);
            if (!worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()) {
                setForm(true);
                continue;
            }
            setHomeArea(siteX, siteY, siteZ, 24);
            setAttackTarget(target);
            worldObj.setEntityState(this, (byte) 68);
            return;
        }
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 68) setForm(false);
        else super.handleHealthUpdate(state);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        return !asleep && super.attackEntityFrom(source, damage);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        return !asleep && (caster == null || !caster.equals(target.getUniqueID()))
                && target.attackEntityFrom(DamageSource.causeMobDamage(this), 8);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.blaze_powder) return false;
        if (!worldObj.isRemote) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if ("cernunnos".equals(data.cult) && data.faith >= 200) {
                CultStatue.consume(player, held, 1);
                worldObj.playSoundAtEntity(this, "ambient.weather.thunder", 0.7F, 1);
                setDead();
            }
        }
        return true;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("CasterMost", 4) && tag.hasKey("CasterLeast", 4)) {
            caster = new UUID(tag.getLong("CasterMost"), tag.getLong("CasterLeast"));
        }
        siteX = tag.getInteger("SiteX");
        siteY = tag.getInteger("SiteY");
        siteZ = tag.getInteger("SiteZ");
        expiry = tag.getLong("Expiry");
        nextSeek = tag.getLong("Seek");
        setForm(tag.getBoolean("Asleep") && caster != null);
        if (!asleep && caster != null) setHomeArea(siteX, siteY, siteZ, 24);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Asleep", asleep);
        tag.setInteger("SiteX", siteX);
        tag.setInteger("SiteY", siteY);
        tag.setInteger("SiteZ", siteZ);
        tag.setLong("Expiry", expiry);
        tag.setLong("Seek", nextSeek);
        if (caster != null) {
            tag.setLong("CasterMost", caster.getMostSignificantBits());
            tag.setLong("CasterLeast", caster.getLeastSignificantBits());
        }
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeBoolean(asleep); }
    @Override public void readSpawnData(ByteBuf data) { setForm(data.readBoolean()); }

    static final class Shrine extends CultStatue {
        Shrine() { super("cernunnos", "log_oak", 1); }
    }
}
