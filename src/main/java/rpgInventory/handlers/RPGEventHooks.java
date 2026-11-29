/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.FMLCommonHandler
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.MathHelper
 *  net.minecraftforge.event.entity.EntityEvent$EntityConstructing
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$BreakSpeed
 *  net.minecraftforge.event.entity.player.PlayerEvent$Clone
 *  net.minecraftforge.event.entity.player.PlayerEvent$StartTracking
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.FMLCommonHandler;
import com.voidsrift.riftflux.combat.RangedAttackHelper;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.accessory.AccessoryRegistry.EffectType;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.config.RpgItemTuning;
import rpgInventory.handlers.packets.PacketSyncOtherInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgVanillaShields.ItemRpgInvShields;

public class RPGEventHooks implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    public static final int BOOTS = 36;
    public static final int LEGS = 37;
    public static final int CHEST = 38;
    public static final int HELM = 39;
    public static final Object2IntOpenHashMap<UUID> DiamondTick = new Object2IntOpenHashMap<UUID>();
    public static final Object2ObjectOpenHashMap<UUID, ToolRepairTickState> ToolRepairTick =
            new Object2ObjectOpenHashMap<UUID, ToolRepairTickState>();
    public static final IntArrayList negativeEffects = new IntArrayList();
    private static final Object2ObjectOpenHashMap<UUID, EntityPlayerMP> ONLINE_PLAYERS =
            new Object2ObjectOpenHashMap<UUID, EntityPlayerMP>();
    private static Random rand = new Random();
    private static final UUID JEWEL_SPEED_UUID = UUID.fromString("8fc62950-ec78-4e22-8709-39d1c36ed7d1");

    static {
        DiamondTick.defaultReturnValue(0);
    }

    /**
     * Per-wearer tool-repair schedule. Each accessory slot holds the server tick of its next repair (0: no repair
     * effect), so waiting wearers are skipped with one comparison instead of being counted down every tick.
     */
    public static final class ToolRepairTickState {
        private final ItemStack[] accessories = new ItemStack[4];
        private final int[] deadlines = new int[4];

        boolean synchronize(PlayerRpgInventory inventory, int now) {
            boolean hasRepairEffect = false;
            for (int slot = 0; slot < accessories.length; slot++) {
                ItemStack accessory = getRepairAccessory(inventory, slot);
                boolean changed = accessories[slot] != accessory;
                if (changed) {
                    accessories[slot] = accessory;
                }
                double amount = AccessoryRegistry.get(accessory, EffectType.TOOL_REPAIR);
                if (amount > 0.0D) {
                    hasRepairEffect = true;
                    if (changed || deadlines[slot] <= 0) {
                        deadlines[slot] = now + AccessoryRegistry.getToolRepairIntervalTicks(accessory);
                    }
                } else {
                    deadlines[slot] = 0;
                }
            }
            return hasRepairEffect;
        }

        ItemStack getAccessory(int slot) {
            return accessories[slot];
        }

        int getDeadline(int slot) {
            return deadlines[slot];
        }

        void setDeadline(int slot, int tick) {
            deadlines[slot] = tick;
        }

        /** Earliest scheduled repair tick, or Integer.MAX_VALUE when no slot is scheduled. */
        int nextDue() {
            int next = Integer.MAX_VALUE;
            for (int deadline : deadlines) {
                if (deadline > 0 && deadline < next) {
                    next = deadline;
                }
            }
            return next;
        }

        private static ItemStack getRepairAccessory(PlayerRpgInventory inventory, int slot) {
            switch (slot) {
                case 0: return inventory.getNecklace();
                case 1: return inventory.getRing1();
                case 2: return inventory.getRing2();
                default: return inventory.getGloves();
            }
        }
    }

    public static void initializeNegativeEffects() {
        negativeEffects.clear();
        for (Potion potion : Potion.potionTypes) {
            if (potion != null && ((com.voidsrift.riftflux.mixin.accessor.PotionEffectKindAccessor) potion).riftflux$isHarmful()) {
                negativeEffects.add(potion.id);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        if (event == null || !(event.player instanceof EntityPlayerMP)) {
            return;
        }
        UUID uuid = event.player.getUniqueID();
        if (uuid != null) {
            ONLINE_PLAYERS.put(uuid, (EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
        if (event == null || event.player == null) {
            return;
        }
        UUID uuid = event.player.getUniqueID();
        if (uuid != null) {
            ONLINE_PLAYERS.remove(uuid);
        }
    }

    /** O(1) server-player lookup for cooldown/healing timers. */
    public static EntityPlayerMP findOnlinePlayer(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        EntityPlayerMP player = ONLINE_PLAYERS.get(uuid);
        if (player == null || player.isDead || player.worldObj == null || player.worldObj.isRemote) {
            if (player != null) {
                ONLINE_PLAYERS.remove(uuid);
            }
            return null;
        }
        return player;
    }

    public static void clearOnlinePlayers() {
        ONLINE_PLAYERS.clear();
    }

    @SubscribeEvent
    public void incomingPlayer(PlayerEvent.StartTracking e) {
        if (e.target instanceof EntityPlayer) {
            RpgInventoryMod.SNW.sendTo((IMessage)new PacketSyncOtherInventory((EntityPlayer)e.target), (EntityPlayerMP)e.entityPlayer);
        }
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone evt) {
        if (evt != null && evt.original != null) {
            UUID oldUuid = evt.original.getUniqueID();
            if (oldUuid != null) {
                ONLINE_PLAYERS.remove(oldUuid);
            }
        }
        if (evt != null && evt.entityPlayer instanceof EntityPlayerMP) {
            UUID uuid = evt.entityPlayer.getUniqueID();
            if (uuid != null) {
                ONLINE_PLAYERS.put(uuid, (EntityPlayerMP) evt.entityPlayer);
            }
        }
        if (evt.entityPlayer.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
            NBTTagCompound tag = new NBTTagCompound();
            PlayerRpgInventory.get(evt.original).writeToNBT(tag);
            PlayerRpgInventory.get(evt.entityPlayer).loadNBTData(tag);
        }
    }

    @SubscribeEvent
    public void BreakSpeed(PlayerEvent.BreakSpeed evt) {
        if (evt.entityPlayer != null) {
            PlayerRpgInventory inv = PlayerRpgInventory.get(evt.entityPlayer);
            double miningSpeed = sum(inv, EffectType.MINING_SPEED);
            if (miningSpeed > 0.0D) {
                evt.newSpeed = evt.originalSpeed * (float)(1.0D + miningSpeed / 100.0D);
            }
        }
    }

    public void damageItem(ItemStack item, PlayerRpgInventory inv, EntityPlayer p, int slot, int amount) {
        if (item.getMaxDamage() <= 0 || RpgInventoryMod.isDeveloper(p.getDisplayName())) {
            return;
        }
        if (item.getItemDamage() + amount >= item.getMaxDamage()) {
            item = null;
        } else {
            item.damageItem(amount, (EntityLivingBase)p);
        }
        inv.setInventorySlotContents(slot, item);
    }

    public void dropJewels(EntityPlayer player) {
        if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
            PlayerRpgInventory rpg = PlayerRpgInventory.get(player);
            if (rpg != null) {
                rpg.dropJewels(player);
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void DeathEvent(LivingDeathEvent evt) {
        if (evt.entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)evt.entityLiving;
            if (!player.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
                this.dropJewels(player);
            }
        }
    }

    @SubscribeEvent
    public void onEntityConstructing(EntityEvent.EntityConstructing event) {
        if (event.entity instanceof EntityPlayer && PlayerRpgInventory.get((EntityPlayer)event.entity) == null) {
            PlayerRpgInventory.register((EntityPlayer)event.entity);
        }
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void PlayerDamage(LivingHurtEvent evt) {
        if (evt.entityLiving instanceof EntityPlayer) {
            PlayerRpgInventory defenderInventory = PlayerRpgInventory.get((EntityPlayer)evt.entityLiving);
            double dodgeChance = Math.min(100.0D, sum(defenderInventory, EffectType.DODGE_CHANCE));
            if (dodgeChance > 0.0D && rand.nextDouble() * 100.0D < dodgeChance) {
                evt.ammount = 0.0F;
                return;
            }
        }
        EntityPlayer attacker = RangedAttackHelper.getPlayerAttacker(evt.source);
        if (attacker != null) {
            PlayerRpgInventory attackerInventory = PlayerRpgInventory.get(attacker);
            EffectType damageType = RangedAttackHelper.isRangedDamage(evt.source, attacker)
                    ? EffectType.RANGED_DAMAGE : EffectType.MELEE_DAMAGE;
            ItemStack held = attacker.getCurrentEquippedItem();
            evt.ammount += (float)RpgItemTuning.getDamageAdjustment(held == null ? null : held.getItem());
            evt.ammount += (float)sum(attackerInventory, damageType);
        }
        if (evt.entityLiving != null && evt.entityLiving instanceof EntityPlayer) {
            float damageReduction = 0.0f;
            EntityPlayer player2 = (EntityPlayer)evt.entityLiving;
            PlayerRpgInventory inv2 = PlayerRpgInventory.get(player2);
            ItemStack shield = RpgInventoryMod.getEquippedShieldStack(player2);
            if (shield != null && shield.getItem() instanceof ItemRpgInvArmor) {
                ItemRpgInvArmor theShield = (ItemRpgInvArmor)shield.getItem();
                // RPGInventory shields protect passively while equipped. Vanilla
                // RPG shields keep their configured material-specific reduction
                // in VanillaEvents; class shields use their configured innate
                // reduction here, then add set-specific effects elsewhere.
                if (!(theShield instanceof ItemRpgInvShields)) {
                    damageReduction = (float)(theShield.getInnateDamageReductionPercent(evt.source) / 100.0D);
                }
                evt.ammount = Math.max(0.0f, evt.ammount * (1.0f - damageReduction));

                // Full blocks are an innate shield property.  No sneak key or
                // vanilla blocking state is required.
                double blockChancePercent = theShield.getBlockChancePercent();
                if (blockChancePercent > 0.0D
                        && rand.nextDouble() * 100.0D < blockChancePercent) {
                    evt.ammount = 0.0f;
                    if (!player2.worldObj.isRemote) {
                        player2.worldObj.playSoundAtEntity(player2, "riftflux:shield_block", 1.0F, 1.0F);
                    }
                }
                // The legacy durability mirror only owns the RPGInventory
                // shield slot. Battlegear stacks still receive all shield
                // effects, but must not be written through that unrelated
                // inventory or they would damage/replace the wrong item.
                if (evt.source != DamageSource.starve && inv2 != null
                        && shield == inv2.getShield()) {
                    this.damageItem(shield, inv2, player2, 1, 1);
                }
            }
        }
        if (evt.entityLiving instanceof EntityPlayer) {
            PlayerRpgInventory accessoryInventory = PlayerRpgInventory.get((EntityPlayer)evt.entityLiving);
            double reduction = Math.min(100.0D, sum(accessoryInventory, EffectType.DAMAGE_REDUCTION));
            if (reduction > 0.0D) {
                evt.ammount *= (float)(1.0D - reduction / 100.0D);
            }
        }
    }

    public void PlayerUpdate(EntityPlayer evtPlayer) {
        EntityPlayer p;
        if (evtPlayer instanceof EntityPlayer && (p = (EntityPlayer)evtPlayer) != null) {
            PlayerRpgInventory inv = PlayerRpgInventory.get(p);
            boolean accessoryChanged = inv.refreshAccessoryState();
            if (!p.worldObj.isRemote) {
                if (accessoryChanged) {
                    this.keepJewelMapsSynced(inv);
                }
                this.updateWaterBreathing(inv, p);
                this.updateNegateNegativeEffects(inv, p);
            }
            if (accessoryChanged || (p.ticksExisted & 19) == 0) {
                this.updateConfiguredSpeed(inv, p);
            }
            this.determinePlayerClass(p);
        }
    }

    private void keepJewelMapsSynced(PlayerRpgInventory inv) {
        EntityPlayer player = inv.getPlayer();
        UUID uuid = player.getUniqueID();
        if (uuid == null) {
            return;
        }
        if (sum(inv, EffectType.HEALING) > 0.0D) {
            if (!DiamondTick.containsKey(uuid)) {
                DiamondTick.put(uuid, 0);
            }
        } else {
            DiamondTick.removeInt(uuid);
        }
        this.syncToolRepairMap(inv, player);
    }

    private void syncToolRepairMap(PlayerRpgInventory inv, EntityPlayer player) {
        if (!AccessoryRegistry.anyToolRepair()) {
            return;
        }
        UUID uuid = player.getUniqueID();
        if (uuid == null) {
            return;
        }
        synchronized (ToolRepairTick) {
            if (sum(inv, EffectType.TOOL_REPAIR) <= 0.0D) {
                ToolRepairTick.remove(uuid);
                return;
            }
            ToolRepairTickState state = ToolRepairTick.get(uuid);
            if (state == null) {
                state = new ToolRepairTickState();
            }
            if (state.synchronize(inv, net.minecraft.server.MinecraftServer.getServer().getTickCounter())) {
                ToolRepairTick.put(uuid, state);
            } else {
                ToolRepairTick.remove(uuid);
            }
        }
    }

    private void updateWaterBreathing(PlayerRpgInventory inv, EntityPlayer p) {
        double amount = sum(inv, EffectType.WATER_BREATHING);
        if (amount > 0.0D && p.isEntityAlive() && p.isInsideOfMaterial(Material.water)
                && !p.capabilities.disableDamage) {
            p.setAir(Math.min(300, p.getAir() + Math.max(1, (int)Math.ceil(amount))));
            p.extinguish();
        }
    }

    private void updateNegateNegativeEffects(PlayerRpgInventory inv, EntityPlayer p) {
        // Nothing to cleanse without active effects: skip the per-effect removals (most ticks).
        if (!p.getActivePotionEffects().isEmpty() && sum(inv, EffectType.CLEANSE) > 0.0D) {
            for (int i = 0; i < negativeEffects.size(); ++i) {
                p.removePotionEffect(negativeEffects.getInt(i));
            }
        }
    }

    private void updateConfiguredSpeed(PlayerRpgInventory inv, EntityPlayer p) {
        if (p.worldObj.isRemote) {
            return;
        }
        net.minecraft.entity.ai.attributes.IAttributeInstance attribute =
                p.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        AttributeModifier current = (AttributeModifier)attribute.getModifier(JEWEL_SPEED_UUID);
        double amount = sum(inv, EffectType.SPEED) / 100.0D;
        if (current != null && current.getAmount() != amount) {
            attribute.removeModifier(current);
            current = null;
        }
        if (current == null && amount > 0.0D) {
            attribute.applyModifier(new AttributeModifier(
                    JEWEL_SPEED_UUID, "RPGInventory accessory speed", amount, 2).setSaved(false));
        }
    }

    public static double sum(PlayerRpgInventory inv, EffectType type) {
        if (inv == null) {
            return 0.0D;
        }
        return inv.getAccessoryEffect(type);
    }

    private void determinePlayerClass(EntityPlayer player) {
        if (player.worldObj.isRemote && RpgInventoryMod.proxy.getClientPlayer() == player) {
            RpgInventoryMod.playerClass = RpgInventoryMod.getPlayerClass(player);
        }
    }


    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.PlayerUpdate(player);
    }
}
