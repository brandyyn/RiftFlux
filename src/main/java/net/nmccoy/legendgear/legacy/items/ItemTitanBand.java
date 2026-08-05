package net.nmccoy.legendgear.legacy.items;

import com.voidsrift.riftflux.compat.BackhandCompat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.Map;
import java.util.Locale;
import java.util.WeakHashMap;

public class ItemTitanBand extends Item {
    private static final String TITAN_LIFT_TAG = "TitanLift";
    private static final String CARRYING_TIME_TAG = "carryingTime";
    private static final String TITAN_LIFT_START_TICK_TAG = "TitanLiftStartTick";
    private static final int TITAN_THROW_IMPULSE_TICKS = 7;
    private final Map<Entity, ThrowImpulse> activeThrowImpulses = new WeakHashMap<Entity, ThrowImpulse>();

    public ItemTitanBand() {
        this.setMaxDamage(Math.max(0, LegendGear.titanBandDurability));
        this.setMaxStackSize(1);
        this.setUnlocalizedName("itemTitanBand");
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:" + this.getUnlocalizedName().substring(5));
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    @SubscribeEvent
    public void handleHurt(LivingHurtEvent event) {
        if (event.entity instanceof EntityPlayer
                && !event.entity.worldObj.isRemote
                && event.entity.riddenByEntity != null
                && !LegendGear.titanBandKeepPassengerOnCarrierHurt) {
            EntityPlayer player = (EntityPlayer) event.entity;
            Entity rider = player.riddenByEntity;
            this.releasePassenger(player, rider);
            player.worldObj.playSoundAtEntity(player, "legendgear:throw", 0.3F, 1.0F);
        }

        if (event.entity.ridingEntity instanceof EntityPlayer && event.entity.ridingEntity.getEntityData().getBoolean(TITAN_LIFT_TAG)) {
            EntityPlayer player = (EntityPlayer) event.entity.ridingEntity;
            Entity rider = player.riddenByEntity;
            this.releasePassenger(player, rider);
            player.worldObj.playSoundAtEntity(player, "legendgear:throw", 0.3F, 1.0F);
        }
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    @SubscribeEvent
    public void HandleDrop(LivingUpdateEvent event) {
        if (!event.entity.worldObj.isRemote) {
            this.updateThrowImpulse(event.entity);
        }

        if (!(event.entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer)event.entity;
        ItemStack heldBand = this.getHeldTitanBand(player);
        if (!event.entity.worldObj.isRemote && player.riddenByEntity != null) {
            if (player.getEntityData().getBoolean(TITAN_LIFT_TAG)) {
                if (heldBand == null) {
                    Entity rider = player.riddenByEntity;
                    this.releasePassenger(player, rider);
                    player.worldObj.playSoundAtEntity(player, "legendgear:throw", 0.3F, 1.0F);
                }
            }
        }

        if (player.riddenByEntity == null) {
            event.entity.getEntityData().setBoolean(TITAN_LIFT_TAG, false);
            event.entity.getEntityData().setInteger(CARRYING_TIME_TAG, 0);
            return;
        }
        if (heldBand != null) {
            int carry = player.getEntityData().getInteger(CARRYING_TIME_TAG) + 1;
            player.getEntityData().setInteger(CARRYING_TIME_TAG, carry);
            if (player.worldObj.isRemote) {
                LegendGear.proxy.addRuneParticle(
                        player.worldObj,
                        player.riddenByEntity.posX,
                        player.riddenByEntity.posY,
                        player.riddenByEntity.posZ,
                        itemRand.nextGaussian() * 0.1D,
                        itemRand.nextGaussian() * 0.1D,
                        itemRand.nextGaussian() * 0.1D,
                        1.0F
                );
            }
            if (player.riddenByEntity instanceof EntityChicken && !player.onGround && player.motionY < 0.0D) {
                player.motionY *= 0.6D;
                player.fallDistance = 0.0F;
            }
        }
    }

    @SubscribeEvent
    public void HandleLift(EntityInteractEvent event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }
        ItemStack titanBand = this.getInteractionTitanBand(event.entityPlayer);
        if (!event.entityPlayer.worldObj.isRemote
                && event.target instanceof EntityLivingBase
                && !(event.target instanceof EntityPlayer)
                && event.entityPlayer.riddenByEntity == null
                && titanBand != null
                && !this.isBlockedPickupTarget((EntityLivingBase) event.target)) {
            event.target.mountEntity(event.entityPlayer);
            this.damageTitanBand(titanBand, event.entityPlayer);
            if (event.target instanceof EntityLiving) {
                ((EntityLiving) event.target).playLivingSound();
            }
            event.entityPlayer.getEntityData().setInteger(CARRYING_TIME_TAG, 0);
            event.entityPlayer.getEntityData().setInteger(TITAN_LIFT_START_TICK_TAG, event.entityPlayer.ticksExisted);
            event.entityPlayer.worldObj.playSoundAtEntity(event.entityPlayer, "legendgear:lift", 0.3F, 1.0F);
            event.entityPlayer.getEntityData().setBoolean(TITAN_LIFT_TAG, true);
            event.setCanceled(true);
        }
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.riddenByEntity != null && !world.isRemote && this.canThrowCarriedPassenger(player)) {
            Entity toThrow = player.riddenByEntity;
            this.releasePassenger(player, toThrow);
            float speed = 0.8F;
            toThrow.motionX = -MathHelper.sin(player.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float) Math.PI) * speed;
            toThrow.motionZ = MathHelper.cos(player.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(player.rotationPitch / 180.0F * (float) Math.PI) * speed;
            toThrow.motionY = -MathHelper.sin(player.rotationPitch / 180.0F * (float) Math.PI) * speed + 0.2D;
            toThrow.isAirBorne = true;
            toThrow.fallDistance = 0.0F;
            toThrow.velocityChanged = true;
            this.startThrowImpulse(toThrow, toThrow.motionX, toThrow.motionY, toThrow.motionZ);
            if (toThrow instanceof EntityLiving) {
                ((EntityLiving) toThrow).playLivingSound();
            }
            toThrow.rotationYaw = player.rotationYaw;
            this.syncThrownPassenger(player, toThrow);
            world.playSoundAtEntity(player, "legendgear:throw", 0.3F, 1.0F);
            player.getEntityData().setBoolean(TITAN_LIFT_TAG, false);
            player.getEntityData().setInteger(CARRYING_TIME_TAG, 0);
        }

        return stack;
    }

    private void updateThrowImpulse(Entity entity) {
        if (entity == null || this.activeThrowImpulses.isEmpty()) {
            return;
        }
        if (entity.isDead) {
            this.activeThrowImpulses.remove(entity);
            return;
        }
        ThrowImpulse impulse = this.activeThrowImpulses.get(entity);
        if (impulse == null) {
            return;
        }
        if (impulse.ticks <= 0 || entity.ridingEntity != null) {
            this.activeThrowImpulses.remove(entity);
            return;
        }

        entity.motionX = impulse.motionX;
        entity.motionY = impulse.motionY;
        entity.motionZ = impulse.motionZ;
        entity.isAirBorne = true;
        entity.velocityChanged = true;
        this.sendToTrackingPlayers(entity, new S12PacketEntityVelocity(entity));

        if (impulse.ticks <= 1) {
            this.activeThrowImpulses.remove(entity);
        } else {
            impulse.ticks--;
            impulse.motionX *= 0.88D;
            impulse.motionY -= 0.08D;
            impulse.motionZ *= 0.88D;
        }
    }

    private boolean canThrowCarriedPassenger(EntityPlayer player) {
        if (!player.getEntityData().getBoolean(TITAN_LIFT_TAG)) {
            return false;
        }
        if (player.getEntityData().getInteger(CARRYING_TIME_TAG) > 5) {
            return true;
        }
        int startTick = player.getEntityData().getInteger(TITAN_LIFT_START_TICK_TAG);
        return startTick > 0 && player.ticksExisted - startTick > 5;
    }

    private void releasePassenger(EntityPlayer player, Entity rider) {
        if (rider == null) {
            return;
        }
        rider.mountEntity(null);
        rider.ridingEntity = null;
        if (player.riddenByEntity == rider) {
            player.riddenByEntity = null;
        }
        rider.setPosition(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        rider.moveEntity(0.0D, 0.0D, 0.0D);
        rider.fallDistance = 0.0F;
        rider.velocityChanged = true;
        this.syncPassengerDetach(player, rider);
    }

    private void syncPassengerDetach(EntityPlayer player, Entity rider) {
        S1BPacketEntityAttach detach = new S1BPacketEntityAttach(0, rider, null);
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(detach);
        }
        this.sendToTrackingPlayers(rider, detach);
    }

    private void syncThrownPassenger(EntityPlayer player, Entity rider) {
        S1BPacketEntityAttach detach = new S1BPacketEntityAttach(0, rider, null);
        S18PacketEntityTeleport teleport = new S18PacketEntityTeleport(rider);
        S12PacketEntityVelocity velocity = new S12PacketEntityVelocity(rider);
        if (player instanceof EntityPlayerMP) {
            EntityPlayerMP playerMP = (EntityPlayerMP) player;
            playerMP.playerNetServerHandler.sendPacket(detach);
            playerMP.playerNetServerHandler.sendPacket(teleport);
            playerMP.playerNetServerHandler.sendPacket(velocity);
        }
        this.sendToTrackingPlayers(rider, detach);
        this.sendToTrackingPlayers(rider, teleport);
        this.sendToTrackingPlayers(rider, velocity);
    }

    private void sendToTrackingPlayers(Entity rider, Packet packet) {
        if (rider != null && rider.worldObj instanceof WorldServer && packet != null) {
            ((WorldServer) rider.worldObj).getEntityTracker().func_151247_a(rider, packet);
        }
    }

    private void startThrowImpulse(Entity entity, double motionX, double motionY, double motionZ) {
        if (entity == null) {
            return;
        }
        this.activeThrowImpulses.put(entity, new ThrowImpulse(motionX, motionY, motionZ));
    }

    private static final class ThrowImpulse {
        private int ticks = TITAN_THROW_IMPULSE_TICKS;
        private double motionX;
        private double motionY;
        private double motionZ;

        private ThrowImpulse(double motionX, double motionY, double motionZ) {
            this.motionX = motionX;
            this.motionY = motionY;
            this.motionZ = motionZ;
        }
    }

    private void damageTitanBand(ItemStack stack, EntityPlayer player) {
        if (stack == null || player == null || this.getMaxDamage() <= 0) {
            return;
        }
        stack.damageItem(1, player);
    }

    private ItemStack getInteractionTitanBand(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        if (BackhandCompat.isAvailable() && (BackhandCompat.isExecutingOffhandAction()
                || BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player))) {
            return this.asTitanBand(BackhandCompat.getOffhandItem(player));
        }
        return this.asTitanBand(BackhandCompat.isAvailable()
                ? BackhandCompat.getMainhandItem(player)
                : player.getCurrentEquippedItem());
    }

    private ItemStack getHeldTitanBand(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        ItemStack mainhand = this.asTitanBand(BackhandCompat.isAvailable()
                ? BackhandCompat.getMainhandItem(player)
                : player.getCurrentEquippedItem());
        if (mainhand != null) {
            return mainhand;
        }
        return BackhandCompat.isAvailable()
                ? this.asTitanBand(BackhandCompat.getOffhandItem(player))
                : null;
    }

    private ItemStack asTitanBand(ItemStack stack) {
        return stack != null && stack.getItem() == this ? stack : null;
    }

    private boolean isBlockedPickupTarget(EntityLivingBase target) {
        if (target == null) {
            return true;
        }
        if (LegendGear.titanBandBlockBossPickup && target instanceof IBossDisplayData) {
            return true;
        }
        return this.isPickupBlacklisted(target);
    }

    private boolean isPickupBlacklisted(EntityLivingBase target) {
        String[] blacklist = LegendGear.titanBandPickupBlacklist;
        if (target == null || blacklist == null || blacklist.length == 0) {
            return false;
        }

        String entityId = EntityList.getEntityString(target);
        String displayName = target.getCommandSenderName();
        String simpleClassName = target.getClass().getSimpleName();
        String fullClassName = target.getClass().getName();

        for (int i = 0; i < blacklist.length; i++) {
            String raw = blacklist[i];
            if (raw == null || raw.trim().isEmpty()) {
                continue;
            }
            if (fullClassName.equalsIgnoreCase(raw.trim())
                    || this.matchesMobKey(raw, entityId)
                    || this.matchesMobKey(raw, displayName)
                    || this.matchesMobKey(raw, simpleClassName)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesMobKey(String raw, String candidate) {
        String rawKey = this.normalizeMobKey(raw);
        String candidateKey = this.normalizeMobKey(candidate);
        if (rawKey.isEmpty() || candidateKey.isEmpty()) {
            return false;
        }
        return rawKey.equals(candidateKey) || this.simpleMobKey(rawKey).equals(this.simpleMobKey(candidateKey));
    }

    private String normalizeMobKey(String value) {
        if (value == null) {
            return "";
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("entity.")) {
            normalized = normalized.substring(7);
        }
        if (normalized.endsWith(".name")) {
            normalized = normalized.substring(0, normalized.length() - 5);
        }
        if (normalized.startsWith("minecraft:")) {
            normalized = normalized.substring(10);
        }
        return normalized.replace(" ", "").replace("_", "").replace("-", "");
    }

    private String simpleMobKey(String value) {
        int colon = value.lastIndexOf(':');
        int dot = value.lastIndexOf('.');
        int index = Math.max(colon, dot);
        return index >= 0 && index + 1 < value.length() ? value.substring(index + 1) : value;
    }
}
