/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.EnumCreatureAttribute
 *  net.minecraft.entity.passive.EntityTameable
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MathHelper
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 */
package addonBasic;

import addonBasic.RpgBaseAddon;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.Map;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class BaseaddonEventHooks implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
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

    @SubscribeEvent
    public void PlayerDamage(LivingHurtEvent evt) {
        Entity damager = evt.source.getSourceOfDamage();
        if (damager != null && damager instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer)damager;
            PlayerRpgInventory.get(attacker);
            ItemStack weapon = attacker.getCurrentEquippedItem();
            if (weapon != null) {
                if (weapon.getItem() == RpgBaseAddon.hammer && RpgInventoryMod.playerHasClass(attacker, RpgBaseAddon.CLASSBERSERKER)) {
                    evt.ammount += 4.0f;
                }
            } else if (RpgInventoryMod.playerHasClass(attacker, RpgBaseAddon.CLASSBERSERKER) && !RpgInventoryMod.playerHasClass(attacker, RpgBaseAddon.CLASSBERSERKERSHIELD)) {
                evt.ammount += 2.0f;
            }
            if (!evt.source.isProjectile()
                    && RpgInventoryMod.playerHasClass(attacker, RpgBaseAddon.CLASSBERSERKER)) {
                evt.ammount += getBerserkerLowHealthDamage(attacker);
            }
        }
        if (evt.entityLiving != null && evt.entityLiving instanceof EntityPlayer) {
            ItemStack shield;
            EntityPlayer player = (EntityPlayer)evt.entityLiving;
            PlayerRpgInventory inv = PlayerRpgInventory.get(player);
            DamageSource src = evt.source;
            if (inv != null && (shield = inv.getShield()) != null) {
                if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSALCHEMISTSHIELD)) {
                    float damageReduction = 0.2f;
                    EntityLivingBase damagedealer = null;
                    if (src.isMagicDamage()) {
                        damageReduction = 0.5f;
                    } else if (src.getSourceOfDamage() != null && evt.source.isProjectile() && src.getSourceOfDamage() instanceof EntityArrow) {
                        EntityArrow arrow = (EntityArrow)src.getSourceOfDamage();
                        if (arrow.shootingEntity != null && arrow.shootingEntity instanceof EntityLivingBase) {
                            damagedealer = (EntityLivingBase)((EntityArrow)evt.source.getSourceOfDamage()).shootingEntity;
                        }
                    } else if (evt.source.getSourceOfDamage() instanceof EntityLivingBase) {
                        damagedealer = (EntityLivingBase)evt.source.getSourceOfDamage();
                    }
                    if (damagedealer != null && damagedealer.isEntityUndead()) {
                        damageReduction = 0.75f;
                    }
                    evt.ammount = Math.max(0.0f, evt.ammount * (1.0f - damageReduction));
                } else if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSARCHERSHIELD)) {
                    float damageReduction = 0.25f;
                    EntityLivingBase damagedealer = null;
                    if (src.getSourceOfDamage() instanceof EntityLivingBase) {
                        damagedealer = (EntityLivingBase)evt.source.getSourceOfDamage();
                    } else if (src.getSourceOfDamage() != null && evt.source.isProjectile() && src.getSourceOfDamage() instanceof EntityArrow) {
                        EntityArrow arrow = (EntityArrow)evt.source.getSourceOfDamage();
                        if (arrow.shootingEntity != null && arrow.shootingEntity instanceof EntityLivingBase) {
                            damagedealer = (EntityLivingBase)arrow.shootingEntity;
                            damageReduction = 0.7f;
                        }
                    }
                    if (damageReduction < 0.7f && damagedealer != null) {
                        if (damagedealer.getCreatureAttribute() == EnumCreatureAttribute.ARTHROPOD) {
                            damageReduction = 0.4f;
                        }
                        if (damagedealer instanceof EntityTameable && !damagedealer.isEntityUndead()) {
                            damageReduction = 0.5f;
                        }
                    }
                    evt.ammount = src.isFireDamage()
                            ? evt.ammount * 1.1f
                            : Math.max(0.0f, evt.ammount * (1.0f - damageReduction));
                } else if (RpgInventoryMod.playerHasClass(player, RpgBaseAddon.CLASSBERSERKERSHIELD)) {
                    float damageReduction = 0.5f;
                    evt.ammount = Math.max(0.0f, evt.ammount * (1.0f - damageReduction));
                    if (evt.ammount > 1.0f) {
                        evt.ammount -= 1.0f;
                    }
                }
            }
        }
    }

    private static float getBerserkerLowHealthDamage(EntityPlayer player) {
        float maxHealth = player.getMaxHealth();
        if (maxHealth <= 0.0F) {
            return 0.0F;
        }
        float healthPercent = player.getHealth() * 100.0F / maxHealth;
        if (healthPercent < ModConfig.rpgInventoryBerserkerLowHealthThreshold5Percent) {
            return ModConfig.rpgInventoryBerserkerLowHealthDamage5;
        }
        if (healthPercent < ModConfig.rpgInventoryBerserkerLowHealthThreshold10Percent) {
            return ModConfig.rpgInventoryBerserkerLowHealthDamage10;
        }
        if (healthPercent < ModConfig.rpgInventoryBerserkerLowHealthThreshold15Percent) {
            return ModConfig.rpgInventoryBerserkerLowHealthDamage15;
        }
        if (healthPercent < ModConfig.rpgInventoryBerserkerLowHealthThreshold20Percent) {
            return ModConfig.rpgInventoryBerserkerLowHealthDamage20;
        }
        if (healthPercent < ModConfig.rpgInventoryBerserkerLowHealthThreshold25Percent) {
            return ModConfig.rpgInventoryBerserkerLowHealthDamage25;
        }
        return 0.0F;
    }

    public void PlayerUpdate(EntityPlayer evtPlayer) {
        ItemStack weapon;
        EntityPlayer p;
        if (evtPlayer instanceof EntityPlayer && (p = (EntityPlayer)evtPlayer) != null && (weapon = p.getCurrentEquippedItem()) != null && weapon.getItem() == RpgBaseAddon.hammer) {
            if (RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSBERSERKERSHIELD)) {
                if (p.getFoodStats().getFoodLevel() < 4 || p.getHealth() < 4.0f) {
                    Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                    tmp.put(Enchantment.knockback.effectId, 3);
                    EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
                } else {
                    Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                    tmp.put(Enchantment.knockback.effectId, 2);
                    EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
                }
            } else if (RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSBERSERKER)) {
                Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                tmp.put(Enchantment.knockback.effectId, 1);
                EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
            } else {
                Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                tmp.remove(Enchantment.knockback.effectId);
                EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
            }
        }
        if (evtPlayer instanceof EntityPlayer && (p = (EntityPlayer)evtPlayer) != null) {
            PlayerRpgInventory.get(p);
            if (RpgInventoryMod.playerHasClass(p, RpgBaseAddon.CLASSALCHEMISTSHIELD)) {
                p.fallDistance = 0.0f;
            }
        }
    }

    /** Applies the archer air-control bonus after vanilla resets movement factors. */
    @SubscribeEvent
    public void PlayerTick(TickEvent.PlayerTickEvent evt) {
        if (evt.phase != TickEvent.Phase.END || evt.player == null) {
            return;
        }
        float jumpboost = evt.player.jumpMovementFactor;
        if (RpgInventoryMod.playerHasClass(evt.player, RpgBaseAddon.CLASSARCHER)) {
            jumpboost = Math.max(jumpboost, 0.04f);
        } else if (Math.abs(jumpboost - 0.04f) < 0.0001f) {
            jumpboost = 0.02f;
        }
        evt.player.jumpMovementFactor = jumpboost;
    }

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.PlayerUpdate(player);
    }
}
