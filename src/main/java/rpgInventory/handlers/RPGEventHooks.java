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
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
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
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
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

public class RPGEventHooks {
    public static final int BOOTS = 36;
    public static final int LEGS = 37;
    public static final int CHEST = 38;
    public static final int HELM = 39;
    public static Map<String, Integer> HealerTick = new ConcurrentHashMap<String, Integer>();
    public static Map<String, Integer> DiamondTick = new ConcurrentHashMap<String, Integer>();
    public static Map<String, Integer> LapisTick = new ConcurrentHashMap<String, Integer>();
    public static final IntArrayList negativeEffects = new IntArrayList();
    private static Random rand = new Random();
    private static final UUID JEWEL_SPEED_UUID = UUID.fromString("8fc62950-ec78-4e22-8709-39d1c36ed7d1");

    public static void initializeNegativeEffects() {
        negativeEffects.clear();
        for (Potion potion : Potion.potionTypes) {
            if (potion != null && potion.isBadEffect()) {
                negativeEffects.add(potion.id);
            }
        }
    }

    @SubscribeEvent
    public void incomingPlayer(PlayerEvent.StartTracking e) {
        if (e.target instanceof EntityPlayer) {
            RpgInventoryMod.SNW.sendTo((IMessage)new PacketSyncOtherInventory((EntityPlayer)e.target), (EntityPlayerMP)e.entityPlayer);
        }
    }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone evt) {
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
            if (inv.getShield() != null && evt.entityPlayer.isSneaking()) {
                evt.newSpeed = -1.0f;
            }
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
            player.inventory.dropAllItems();
            for (int var1 = 0; var1 < rpg.armorSlots.length; ++var1) {
                if (rpg.getStackInSlot(var1) == null) continue;
                player.inventory.setInventorySlotContents(player.inventory.getFirstEmptyStack(), rpg.getStackInSlot(var1));
                rpg.setInventorySlotContents(var1, null);
            }
            player.inventory.dropAllItems();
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
            ItemStack shield = inv2.getShield();
            if (shield != null && shield.getItem() instanceof ItemRpgInvArmor) {
                ItemRpgInvArmor theShield = (ItemRpgInvArmor)shield.getItem();
                if (RpgInventoryMod.isShieldActive(player2, theShield)) {
                    damageReduction = 0.6f;
                }
                evt.ammount = Math.max(0.0f, evt.ammount - damageReduction);
                if (inv2.isBlocking() && player2.isSneaking()) {
                    int max = ((ItemRpgInvArmor)shield.getItem()).getBlockChance();
                    int c = max > 0 ? rand.nextInt(max) : -1;
                    if (c == 0) {
                        evt.ammount = 0.0f;
                        damageReduction = 0.0f;
                        if (!player2.worldObj.isRemote) {
                            player2.addChatMessage((IChatComponent)new ChatComponentText("You managed to block all incoming damage !"));
                        }
                    } else {
                        evt.ammount /= 2.0f;
                    }
                }
                if (evt.source.damageType.equals("player") || evt.source.damageType.equals("mob") || evt.source.damageType.equals("arrow")) {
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

    @SubscribeEvent
    public void PlayerUpdate(LivingEvent.LivingUpdateEvent evt) {
        EntityPlayer p;
        if (evt.entityLiving instanceof EntityPlayer && (p = (EntityPlayer)evt.entityLiving) != null) {
            PlayerRpgInventory inv = PlayerRpgInventory.get(p);
            PlayerRpgInventory.get((EntityPlayer)evt.entityLiving).markDirty();
            ItemStack neck = inv.getNecklace();
            ItemStack ringa = inv.getRing1();
            ItemStack ringb = inv.getRing2();
            ItemStack gloves = inv.getGloves();
            if (!p.worldObj.isRemote) {
                this.keepJewelMapsSynced(inv);
                this.updateWaterBreathing(inv, p);
                this.updateNegateNegativeEffects(inv, p);
                this.notifyLapisPrescence(neck, ringa, ringb, gloves, p);
            }
            this.updateConfiguredSpeed(inv, p);
            this.determinePlayerClass(p);
        }
    }

    private void keepJewelMapsSynced(PlayerRpgInventory inv) {
        EntityPlayer player = inv.getPlayer();
        if (sum(inv, EffectType.HEALING) > 0.0D) {
            if (!DiamondTick.containsKey(player.getDisplayName())) {
                DiamondTick.put(player.getDisplayName(), 0);
            }
        } else {
            DiamondTick.remove(player.getDisplayName());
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
        if (sum(inv, EffectType.CLEANSE) > 0.0D) {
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
        return AccessoryRegistry.get(inv.getNecklace(), type)
                + AccessoryRegistry.get(inv.getRing1(), type)
                + AccessoryRegistry.get(inv.getRing2(), type)
                + AccessoryRegistry.get(inv.getGloves(), type);
    }

    private void determinePlayerClass(EntityPlayer player) {
        if (player.worldObj.isRemote && RpgInventoryMod.proxy.getClientPlayer() == player) {
            RpgInventoryMod.playerClass = RpgInventoryMod.getPlayerClass(player);
        }
    }

    private void notifyLapisPrescence(ItemStack neck, ItemStack ringa, ItemStack ringb, ItemStack gloves, EntityPlayer p) {
        boolean armorheal = false;
        if (neck != null && neck.getItem().equals(RpgInventoryMod.necklap)) {
            armorheal = true;
        }
        if (ringa != null && ringa.getItem().equals(RpgInventoryMod.ringlap)) {
            armorheal = true;
        }
        if (ringb != null && ringb.getItem().equals(RpgInventoryMod.ringlap)) {
            armorheal = true;
        }
        if (gloves != null && gloves.getItem().equals(RpgInventoryMod.gloveslap)) {
            armorheal = true;
        }
        if (armorheal) {
            if (!LapisTick.containsKey(p.getDisplayName())) {
                LapisTick.put(p.getDisplayName(), 60);
            }
        } else {
            LapisTick.remove(p.getDisplayName());
        }
    }
}
