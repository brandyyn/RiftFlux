package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.quiver.IArrowContainer2;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.EnumAction;
import mods.battlegear2.api.shield.IShield;
import net.minecraft.util.DamageSource;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/** Shared Backhand-style hurt-immunity handling for Battlegear dual wielding. */
public final class BattlegearDualWieldAttack {
    private BattlegearDualWieldAttack() {
    }

    /** Validates client requests before using Battlegear's damage/enchantment/durability path. */
    public static void attackOffhand(EntityPlayerMP player, int dimension, int slot, int targetId) {
        if (!player.isEntityAlive() || player.playerNetServerHandler.netManager == null
                || !player.playerNetServerHandler.netManager.isChannelOpen()
                || player.dimension != dimension || player.inventory.currentItem != slot
                || slot < IInventoryPlayerBattle.OFFSET
                || slot >= IInventoryPlayerBattle.OFFSET + IInventoryPlayerBattle.WEAPON_SETS
                || !hasRightClickAttackWeapons(player)
                || ((IBattlePlayer) player).battlegear2$getSpecialActionTimer() != 0) return;
        Entity target = player.worldObj.getEntityByID(targetId);
        // Match vanilla's use-entity safety and reach checks; never trust a client-supplied entity ID.
        if (target == null || target == player || target.isDead || target instanceof EntityItem
                || target instanceof EntityXPOrb || target instanceof EntityArrow
                || player.getDistanceSqToEntity(target) >= (player.canEntityBeSeen(target) ? 36.0D : 9.0D)
                || !((BattlegearDualWieldState) player).riftflux$acceptOffhandAttack()) return;

        ItemStack offhand = ((IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon();
        PlayerEventChild.OffhandAttackEvent event = new PlayerEventChild.OffhandAttackEvent(
                new EntityInteractEvent(player, target), offhand);
        if (MinecraftForge.EVENT_BUS.post(event) || !event.shouldAttack) return;
        player.func_143004_u();
        player.clearItemInUse();
        ((IBattlePlayer) player).battlegear2$attackTargetEntityWithCurrentOffItem(target);
    }

    /** Applies the Backhand-style before/after combo cap around damage. */
    public static boolean apply(EntityPlayer player, Entity target, boolean offhand,
            DamageSource source, float amount, Operation<Boolean> original) {
        if (!(player instanceof BattlegearDualWieldState)) {
            return original.call(target, source, amount);
        }

        BattlegearDualWieldState state = (BattlegearDualWieldState) player;
        boolean combo = state.riftflux$beforeDualWieldAttack(target, offhand);
        if (combo) {
            capTargetIFrames(target);
        }
        boolean result = original.call(target, source, amount);
        state.riftflux$afterDualWieldAttack(target, offhand, result);
        if (combo) {
            capTargetIFrames(target);
        }
        return result;
    }

    public static boolean isDualWieldEnabled(EntityPlayer player) {
        if (!ModConfig.battlegearRightClickOffhandAttack
                || ModConfig.battlegearDualWieldAttackIFrames >= 20
                || player == null
                || !(player.inventory instanceof IInventoryPlayerBattle)
                || !BattlegearUtils.isPlayerInBattlemode(player)) {
            return false;
        }

        return hasDualMeleeWeapons(player);
    }

    public static boolean hasDualMeleeWeapons(EntityPlayer player) {
        if (!ModConfig.battlegearRightClickOffhandAttack || player == null
                || !(player.inventory instanceof IInventoryPlayerBattle)) return false;
        int selected = player.inventory.currentItem - IInventoryPlayerBattle.OFFSET;
        if (selected < 0 || selected >= IInventoryPlayerBattle.WEAPON_SETS * 2) return false;
        // Native offhand damage temporarily selects the second half of the pair.
        int main = IInventoryPlayerBattle.OFFSET + selected % IInventoryPlayerBattle.WEAPON_SETS;
        return isWeapon(player.inventory.getStackInSlot(main))
                && isWeapon(player.inventory.getStackInSlot(main + IInventoryPlayerBattle.WEAPON_SETS));
    }

    /** Input priority is separate from melee damage/combo eligibility. */
    public static boolean hasRightClickAttackWeapons(EntityPlayer player) {
        if (!hasDualMeleeWeapons(player)) return false;
        int selected = player.inventory.currentItem - IInventoryPlayerBattle.OFFSET;
        int main = IInventoryPlayerBattle.OFFSET + selected % IInventoryPlayerBattle.WEAPON_SETS;
        return !BattlegearUtils.usagePriorAttack(player.inventory.getStackInSlot(main), player, false)
                && !BattlegearUtils.usagePriorAttack(
                        player.inventory.getStackInSlot(main + IInventoryPlayerBattle.WEAPON_SETS), player, true);
    }

    /** Caps an already-active hurt-resistance window without changing vanilla's first hit. */
    public static void capTargetIFrames(Entity target) {
        if (!ModConfig.battlegearRightClickOffhandAttack
                || ModConfig.battlegearDualWieldAttackIFrames >= 20
                || !(target instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase living = (EntityLivingBase) target;
        if (living.hurtResistantTime > ModConfig.battlegearDualWieldAttackIFrames) {
            living.hurtResistantTime = ModConfig.battlegearDualWieldAttackIFrames;
        }
    }

    private static boolean isWeapon(ItemStack stack) {
        if (stack == null || stack.getItem() instanceof IShield || stack.getItem() instanceof IArrowContainer2
                || stack.getItem() instanceof ItemFishingRod || BattlegearUtils.isCommonlyUsable(stack.getItem())
                || !BattlegearUtils.isWeapon(stack)) return false;
        EnumAction action = stack.getItemUseAction();
        return action == EnumAction.none || action == EnumAction.block;
    }
}
