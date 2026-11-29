package com.voidsrift.riftflux.legendgear;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.nmccoy.legendgear.PlayerStarstatsExtension;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.ListIterator;

/**
 * Soul Tether: tethered items stay with the player through death, in the slot they were in. An item is tethered by the
 * legacy Soul Tether enchantment (permanent) or by the Soul Tether ritual (one death; the flag is consumed on respawn).
 * <p>
 * Same design as Ars Magica 2's Soulbound, so both mods (and EnderIO soulbound) coexist without duplicates:
 * <ol>
 * <li>LivingDeathEvent, lowest priority (after graves took the rest): remember the slot of each tethered stack.</li>
 * <li>PlayerDropsEvent, highest priority: vanilla dropped those same stack objects; each is taken out of the drops and
 * put back into its slot of the dead player.</li>
 * <li>Clone (respawn after death): each tethered stack is moved to the same slot of the new player and removed from the
 * old one, in any dimension.</li>
 * </ol>
 * Every step moves one stack object and clears its source. The previous implementation copied the whole dead inventory
 * into the new player without clearing it, which duplicated anything another mod also moved on respawn.
 */
public final class SoulTether {

    public static final String RITUAL_TAG = "soulTether";
    private static final int NO_SLOT = -1;

    public static boolean isTethered(ItemStack stack) {
        if (stack == null || !ModConfig.legendGearSoulTetherEnabled)
            return false;
        if (stack.hasTagCompound() && stack.getTagCompound().getBoolean(RITUAL_TAG))
            return true;
        return LegendGear.enchantmentSoulTether != null && EnchantmentHelper.getEnchantmentLevel(LegendGear.enchantmentSoulTether.effectId, stack) > 0;
    }

    private static boolean appliesTo(EntityPlayer player) {
        return player != null && !(player instanceof FakePlayer) && !player.worldObj.isRemote
                && !player.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer))
            return;
        EntityPlayer player = (EntityPlayer)event.entityLiving;
        PlayerStarstatsExtension stats = appliesTo(player) ? PlayerStarstatsExtension.get(player) : null;
        if (stats == null)
            return;
        stats.tetheredSlots = null;
        InventoryPlayer inventory = player.inventory;
        for (int i = 0; i < inventory.mainInventory.length + inventory.armorInventory.length; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (isTethered(stack)) {
                if (stats.tetheredSlots == null) {
                    stats.tetheredSlots = new Reference2IntOpenHashMap<ItemStack>();
                    stats.tetheredSlots.defaultReturnValue(NO_SLOT);
                }
                stats.tetheredSlots.put(stack, i);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDrops(PlayerDropsEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (event.isCanceled() || !appliesTo(player))
            return;
        PlayerStarstatsExtension stats = PlayerStarstatsExtension.get(player);
        Reference2IntOpenHashMap<ItemStack> slots = stats == null ? null : stats.tetheredSlots;
        if (stats != null)
            stats.tetheredSlots = null;
        for (ListIterator<EntityItem> it = event.drops.listIterator(); it.hasNext(); ) {
            ItemStack stack = it.next().getEntityItem();
            if (!isTethered(stack))
                continue;
            int slot = slots == null ? NO_SLOT : slots.getInt(stack);
            if (put(player.inventory, stack, slot))
                it.remove();
        }
    }

    // lowest: after mods that copy or replace the new inventory on respawn (Welcome to the Jungle copies the whole dead
    // inventory on every death; Requiem, Witchery and keep-inventory mechanics restore saved copies), so their copy can
    // neither duplicate these stacks nor overwrite them after they were moved
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRespawn(PlayerEvent.Clone event) {
        if (!event.wasDeath || event.original == null || !appliesTo(event.entityPlayer))
            return;
        InventoryPlayer from = event.original.inventory;
        InventoryPlayer to = event.entityPlayer.inventory;
        for (int i = 0; i < from.mainInventory.length + from.armorInventory.length; i++) {
            ItemStack stack = from.getStackInSlot(i);
            if (!isTethered(stack))
                continue;
            // already carried over into the same slot by one of those mods: keep their copy, drop the original
            ItemStack kept = to.getStackInSlot(i);
            if (ItemStack.areItemStacksEqual(kept, stack)) {
                from.setInventorySlotContents(i, null);
                // the ritual tethers for one death only
                if (kept.hasTagCompound())
                    kept.getTagCompound().removeTag(RITUAL_TAG);
                continue;
            }
            if (put(to, stack, i)) {
                from.setInventorySlotContents(i, null);
                // the ritual tethers for one death only
                if (stack.hasTagCompound())
                    stack.getTagCompound().removeTag(RITUAL_TAG);
            }
        }
    }

    /** Puts the stack into its slot if free, else armour into its armour slot, else the first free main slot. */
    private static boolean put(InventoryPlayer inventory, ItemStack stack, int preferredSlot) {
        int size = inventory.mainInventory.length + inventory.armorInventory.length;
        if (preferredSlot >= 0 && preferredSlot < size && inventory.getStackInSlot(preferredSlot) == null) {
            inventory.setInventorySlotContents(preferredSlot, stack);
            return true;
        }
        if (stack.getItem() instanceof ItemArmor) {
            // armorType 0 is the helmet, stored in armour slot 3
            int armorSlot = inventory.mainInventory.length + 3 - ((ItemArmor)stack.getItem()).armorType;
            if (inventory.getStackInSlot(armorSlot) == null) {
                inventory.setInventorySlotContents(armorSlot, stack);
                return true;
            }
        }
        for (int i = 0; i < inventory.mainInventory.length; i++) {
            if (inventory.mainInventory[i] == null) {
                inventory.mainInventory[i] = stack;
                return true;
            }
        }
        return false;
    }
}
