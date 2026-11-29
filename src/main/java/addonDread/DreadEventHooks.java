/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 */
package addonDread;

import addonDread.RpgDreadAddon;
import addonDread.minions.IMinion;
import addonDread.minions.MinionRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.WorldEvent;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

public class DreadEventHooks implements com.voidsrift.riftflux.util.PlayerTicks.Ticker {
    // Public integration boundary retains concurrent map semantics and its existing boxed descriptor.
    public static Map<String, Integer> CustomPotionList = new ConcurrentHashMap<String, Integer>();

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event != null && event.world != null && !event.world.isRemote
                && event.entity instanceof IMinion) {
            MinionRegistry.register((IMinion) event.entity);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && !event.world.isRemote) {
            MinionRegistry.clearWorld(event.world);
        }
    }

    public void onLivingUpdate(EntityPlayer evtPlayer) {
        EntityPlayer p;
        if (evtPlayer instanceof EntityPlayer && (p = (EntityPlayer)evtPlayer) != null) {
            this.paladinSmiteBonus(p);
            this.updatePotions(p);
            this.updateNecroPotionEffects(p);
        }
    }

    @SubscribeEvent
    public void PlayerDamage(LivingHurtEvent evt) {
        Entity damager = evt.source.getSourceOfDamage();
        if (damager != null && damager instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer)damager;
            PlayerRpgInventory.get(attacker);
            ItemStack weapon = attacker.getCurrentEquippedItem();
            if (RpgInventoryMod.playerHasClass(attacker, RpgDreadAddon.CLASSPALADIN)) {
                if (damager.worldObj.isDaytime()) {
                    evt.ammount += 2.0f;
                    if (weapon != null && weapon.getItem() == RpgDreadAddon.paladinSword) {
                        evt.ammount += 1.0f;
                    }
                }
                if (evt.entityLiving.isEntityUndead()) {
                    if (attacker.getHealth() < attacker.getMaxHealth() && RpgInventoryMod.playerHasClass(attacker, RpgDreadAddon.CLASSPALADINSHIELD)) {
                        attacker.heal(1.0f);
                    }
                    evt.ammount += 3.0f;
                    evt.entityLiving.setFire(2);
                }
            }
            if (RpgInventoryMod.playerHasClass(attacker, RpgDreadAddon.CLASSNECRO) && !damager.worldObj.isDaytime()) {
                evt.ammount += 3.0f;
            }
        }
    }

    private void paladinSmiteBonus(EntityPlayer p) {
        ItemStack weapon = p.getCurrentEquippedItem();
        if (weapon != null && weapon.getItem() == RpgDreadAddon.paladinSword) {
            if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSPALADINSHIELD)) {
                Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                tmp.put(Enchantment.smite.effectId, 3);
                EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
            } else if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSPALADIN)) {
                Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                tmp.put(Enchantment.smite.effectId, 2);
                EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
            } else {
                Map tmp = EnchantmentHelper.getEnchantments((ItemStack)weapon);
                tmp.remove(Enchantment.smite.effectId);
                EnchantmentHelper.setEnchantments((Map)tmp, (ItemStack)weapon);
            }
        }
    }

    private void updatePotions(EntityPlayer p) {
        try {
            if (p.getActivePotionEffects() != null && p.getActivePotionEffects().size() > 0) {
                PotionEffect decompose = p.getActivePotionEffect(RpgDreadAddon.decomposePotion);
                PotionEffect machicism = p.getActivePotionEffect(RpgDreadAddon.masochismPotion);
                if (decompose != null && machicism != null) {
                    p.removePotionEffect(RpgDreadAddon.decomposePotion.id);
                    p.removePotionEffect(RpgDreadAddon.masochismPotion.id);
                    CustomPotionList.remove(p.getDisplayName());
                } else if (decompose != null) {
                    if (decompose.getDuration() == 0) {
                        p.removePotionEffect(RpgDreadAddon.decomposePotion.id);
                        CustomPotionList.remove(p.getDisplayName());
                    } else if (!CustomPotionList.containsKey(p.getDisplayName())) {
                        CustomPotionList.put(p.getDisplayName(), decompose.getDuration());
                    }
                } else if (machicism != null) {
                    if (machicism.getDuration() == 0) {
                        p.removePotionEffect(RpgDreadAddon.masochismPotion.id);
                        CustomPotionList.remove(p.getDisplayName());
                    } else if (!CustomPotionList.containsKey(p.getDisplayName())) {
                        CustomPotionList.put(p.getDisplayName(), machicism.getDuration());
                    }
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void updateNecroPotionEffects(EntityPlayer p) {
        try {
            if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSNECRO)) {
                if (p.getActivePotionEffect(Potion.regeneration) != null) {
                    p.addPotionEffect(new PotionEffect(RpgDreadAddon.decomposePotion.id, p.getActivePotionEffect(Potion.regeneration).getDuration() * 2, p.getActivePotionEffect(Potion.regeneration).getAmplifier()));
                    p.removePotionEffect(Potion.regeneration.id);
                }
                if (p.getActivePotionEffect(Potion.poison) != null) {
                    p.addPotionEffect(new PotionEffect(RpgDreadAddon.masochismPotion.id, p.getActivePotionEffect(Potion.poison).getDuration() / 2, p.getActivePotionEffect(Potion.poison).getAmplifier()));
                    p.removePotionEffect(Potion.poison.id);
                }
            }
        }
        catch (Exception e) {
            System.out.println("Fack. I crashed. Something went wrong with them potions ! " + this.getClass().getName());
        }
    }

    private void updatePaladinSpeed(EntityPlayer p) {
        double mX = p.motionX;
        double mZ = p.motionZ;
        if (RpgInventoryMod.playerHasClass(p, RpgDreadAddon.CLASSPALADIN)) {
            mX *= (double)0.9f;
            mZ *= (double)0.9f;
        }
        p.motionX = mX;
        p.motionZ = mZ;
    }

    /** Every player on both sides (see {@link com.voidsrift.riftflux.util.PlayerTicks}); replaces LivingUpdateEvent, which fired for every living entity. */
    @Override
    public void tickPlayer(EntityPlayer player) {
        this.onLivingUpdate(player);
    }
}
