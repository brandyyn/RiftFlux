package net.nmccoy.legendgear.legacy.items;

import com.voidsrift.riftflux.compat.BackhandCompat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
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
import com.voidsrift.riftflux.util.PlayerTicks;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.nbt.NBTTagCompound;
import java.util.Iterator;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.PlayerStarstatsExtension;
import net.nmccoy.legendgear.magic.IMana;

import java.util.Map;
import java.util.Locale;
import java.util.List;
import java.util.WeakHashMap;

public class ItemTitanBand extends Item implements IMana, PlayerTicks.Ticker {
    private static final String TITAN_LIFT_TAG = "TitanLift";
    private static final String CARRYING_TIME_TAG = "carryingTime";
    private static final String TITAN_LIFT_START_TICK_TAG = "TitanLiftStartTick";
    private static final int TITAN_THROW_IMPULSE_TICKS = 7;
    private static final float TITAN_BAND_PICKUP_MANA_COST = 10.0F;
    private static final double CARRY_FORWARD_OFFSET = 0.15D;
    private static final double CARRY_VERTICAL_OFFSET = 0.55D;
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

    /** Mana consumed by each successful mob pickup. */
    @Override
    public float getManaCost() {
        return TITAN_BAND_PICKUP_MANA_COST;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.right_click_living_mobs_to_lift_them_overhead"));
        tooltip.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.right_click_again_to_throw_your_passenger"));
    }

    @SubscribeEvent
    public void handleHurt(LivingHurtEvent event) {
        if (event.entity instanceof EntityPlayer
                && !event.entity.worldObj.isRemote
                && event.entity.riddenByEntity != null
                // Only a Titan Band lift is dropped. Other passengers (a carried knocked-down pet, a bomb) are not
                // this item's to release.
                && event.entity.getEntityData().getBoolean(TITAN_LIFT_TAG)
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

    /**
     * Runs the throw impulses from the world tick over the thrown entities only. They were looked up from a
     * LivingUpdateEvent handler, i.e. a map lookup for every living entity in the world every tick.
     */
    @SubscribeEvent
    public void tickThrowImpulses(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote || this.activeThrowImpulses.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<Entity, ThrowImpulse>> iterator = this.activeThrowImpulses.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Entity, ThrowImpulse> entry = iterator.next();
            Entity entity = entry.getKey();
            if (entity != null && entity.worldObj == event.world && !this.updateThrowImpulse(entity, entry.getValue())) {
                iterator.remove();
            }
        }
    }

    /** Player part of the Titan Band tick, for every player on both sides (see {@link PlayerTicks}). */
    @Override
    public void tickPlayer(EntityPlayer player) {
        ItemStack heldBand = this.getHeldTitanBand(player);
        if (!player.worldObj.isRemote && player.riddenByEntity != null) {
            if (player.getEntityData().getBoolean(TITAN_LIFT_TAG)) {
                if (heldBand == null) {
                    Entity rider = player.riddenByEntity;
                    this.releasePassenger(player, rider);
                    player.worldObj.playSoundAtEntity(player, "legendgear:throw", 0.3F, 1.0F);
                }
            }
        }

        if (player.riddenByEntity == null) {
            // Cleared once when the carry ends, not rewritten on every player every tick. Nullable read: most
            // players never carried anything and must not get an empty compound created here.
            NBTTagCompound data = ((com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor) player)
                    .riftflux$getCustomEntityDataOrNull();
            if (data != null && (data.getBoolean(TITAN_LIFT_TAG) || data.getInteger(CARRYING_TIME_TAG) != 0)) {
                data.setBoolean(TITAN_LIFT_TAG, false);
                data.setInteger(CARRYING_TIME_TAG, 0);
            }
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

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void HandleLift(EntityInteractEvent event) {
        if (event == null || event.entityPlayer == null) {
            return;
        }
        ItemStack titanBand = this.getInteractionTitanBand(event.entityPlayer);
        if (this.isPickupCandidate(event.entityPlayer, event.target, titanBand)) {
            // Consume the interaction on both sides so the mob's own
            // interactFirst logic cannot win the same click. The actual mount,
            // mana, and durability changes remain server-authoritative.
            event.setCanceled(true);
            if (!event.entityPlayer.worldObj.isRemote) {
                this.tryLift(event.entityPlayer, (EntityLivingBase) event.target, titanBand);
            }
        }
    }

    /**
     * Backhand and a few entity implementations call the item interaction hook
     * directly instead of relying on EntityInteractEvent. Keep the pickup in
     * this path too so a Titan Band cannot silently fall through to vanilla
     * mob interaction.
     */
    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        if (!this.isPickupCandidate(player, target, stack)) {
            return false;
        }
        if (!player.worldObj.isRemote) {
            this.tryLift(player, target, stack);
        }
        return true;
    }

    private boolean isPickupCandidate(EntityPlayer player, Entity target, ItemStack band) {
        return player != null
                && target instanceof EntityLivingBase
                && !(target instanceof EntityPlayer)
                && player.riddenByEntity == null
                && band != null
                && band.getItem() == this
                && !target.isDead
                && target.ridingEntity == null
                && !this.isBlockedPickupTarget((EntityLivingBase) target);
    }

    private boolean tryLift(EntityPlayer player, EntityLivingBase target, ItemStack band) {
        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        if (!player.capabilities.isCreativeMode
                && stats != null
                && PlayerStarstatsExtension.availableMana(player) + 1.0e-4F < this.getManaCost()) {
            return false;
        }

        target.mountEntity(player);
        if (!player.capabilities.isCreativeMode && stats != null) {
            stats.expendMana(band, this.getManaCost());
        }
        this.damageTitanBand(band, player);
        if (target instanceof EntityLiving) {
            ((EntityLiving) target).playLivingSound();
        }
        player.getEntityData().setInteger(CARRYING_TIME_TAG, 0);
        player.getEntityData().setInteger(TITAN_LIFT_START_TICK_TAG, player.ticksExisted);
        player.worldObj.playSoundAtEntity(player, "legendgear:lift", 0.3F, 1.0F);
        player.getEntityData().setBoolean(TITAN_LIFT_TAG, true);
        this.updateCarriedPosition(target, player);
        this.syncPassengerAttach(player, target);
        return true;
    }

    /** True while this passenger is being held by a Titan Band carrier. */
    public static boolean isTitanBandPassenger(EntityPlayer player, Entity passenger) {
        return player != null
                && passenger != null
                && passenger.ridingEntity == player
                && (player.getEntityData().getBoolean(TITAN_LIFT_TAG)
                        // Client receives the attach packet before it receives the held-item
                        // slot update. Use mount relation as authority, same as TNT carry, except for a
                        // knocked-down pet: that is the pet carry. Claiming it here made the client never see a
                        // carried pet, so it could not be thrown into the air and froze in place once thrown.
                        || player.worldObj.isRemote
                                && !(passenger instanceof net.minecraft.entity.EntityLivingBase
                                        && com.voidsrift.riftflux.pets.PetKnockdown.isKnockedDown(
                                                (net.minecraft.entity.EntityLivingBase) passenger)));
    }

    /** Keep the passenger at the same forward/head offset on both logical sides. */
    public static void updateCarriedPosition(Entity passenger, EntityPlayer player) {
        if (!isTitanBandPassenger(player, passenger)) {
            return;
        }

        float yawRadians = player.rotationYaw / 180.0F * (float) Math.PI;
        double x = player.posX - MathHelper.sin(yawRadians) * CARRY_FORWARD_OFFSET;
        double y = player.posY + (double) player.getEyeHeight() + CARRY_VERTICAL_OFFSET;
        double z = player.posZ + MathHelper.cos(yawRadians) * CARRY_FORWARD_OFFSET;
        // Match TNT carrying: update only the authoritative position and
        // physics. Vanilla keeps previous positions for smooth rendering;
        // resetting them every tick makes carried mobs jitter.
        passenger.setPosition(x, y, z);
        passenger.motionX = 0.0D;
        passenger.motionY = 0.0D;
        passenger.motionZ = 0.0D;
        passenger.fallDistance = 0.0F;
        passenger.rotationYaw = player.rotationYaw;
        passenger.rotationPitch = 0.0F;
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

    /** Applies one tick of a throw impulse; false when the impulse is finished and should be dropped. */
    private boolean updateThrowImpulse(Entity entity, ThrowImpulse impulse) {
        if (entity.isDead || impulse.ticks <= 0 || entity.ridingEntity != null) {
            return false;
        }

        entity.motionX = impulse.motionX;
        entity.motionY = impulse.motionY;
        entity.motionZ = impulse.motionZ;
        entity.isAirBorne = true;
        entity.velocityChanged = true;
        this.sendToTrackingPlayers(entity, new S12PacketEntityVelocity(entity));

        if (impulse.ticks <= 1) {
            return false;
        }
        impulse.ticks--;
        impulse.motionX *= 0.88D;
        impulse.motionY -= 0.08D;
        impulse.motionZ *= 0.88D;
        return true;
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

    private void syncPassengerAttach(EntityPlayer player, Entity rider) {
        S1BPacketEntityAttach attach = new S1BPacketEntityAttach(0, rider, player);
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(attach);
        }
        this.sendToTrackingPlayers(rider, attach);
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
        if (!BackhandCompat.isAvailable()) {
            return this.asTitanBand(player.getCurrentEquippedItem());
        }

        // The server's current slot is authoritative for a normal-hand
        // entity-interaction packet. Check it before Backhand's cached
        // mainhand accessor, which can still refer to the previous slot during
        // the same tick as a held-item change.
        ItemStack current = this.asTitanBand(player.getCurrentEquippedItem());
        if (current != null) {
            return current;
        }

        ItemStack offhand = this.asTitanBand(BackhandCompat.getOffhandItem(player));
        if (BackhandCompat.isExecutingOffhandAction()
                || BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player)) {
            return offhand;
        }

        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        ItemStack mainhandBand = this.asTitanBand(mainhand);
        if (mainhandBand != null) {
            return mainhandBand;
        }

        // A vanilla entity interaction can be sent before Backhand swaps to its
        // offhand slot. Use an offhand Titan Band whenever the mainhand item
        // does not consume entity right-clicks; this keeps the band usable with
        // ordinary weapons/tools while still respecting food, buckets, and
        // other active mainhand interactions.
        return offhand != null
                && (mainhand == null || !BackhandCompat.mainhandConsumesRightClick(mainhand))
                ? offhand
                : null;
    }

    private ItemStack getHeldTitanBand(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        ItemStack current = this.asTitanBand(player.getCurrentEquippedItem());
        if (current != null) {
            return current;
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
        // Knocked-down pets belong to the pet carry, with its own rules (empty hand, throwing); lifting them here
        // bypassed those rules whenever a Titan Band was in either hand.
        if (com.voidsrift.riftflux.ModConfig.enablePetKnockdownPickupAndThrow
                && com.voidsrift.riftflux.pets.PetKnockdown.isKnockedDown(target)) {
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
