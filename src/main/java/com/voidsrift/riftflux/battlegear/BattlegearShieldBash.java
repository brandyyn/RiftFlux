package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.packet.BattlegearAnimationPacket;
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Client-side input bridge for the optional left-click shield bash control. */
public final class BattlegearShieldBash {
    private static boolean attackConsumed;

    private BattlegearShieldBash() {
    }

    /** Clears the one-bash-per-left-click latch when attack is released. */
    public static void beginClientTick() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!ModConfig.battlegearShieldBashOnAttack
                || minecraft == null
                || minecraft.gameSettings == null
                || !isHeld(minecraft.gameSettings.keyBindAttack)) {
            attackConsumed = false;
        }
    }

    /**
     * Attempts the same special-action packet used by Battlegear's native key.
     * Consumes attack while a shield is raised, including repeats and attempts
     * during cooldown. An exhausted shield must not fall through to sword attacks.
     */
    public static boolean tryShieldBash() {
        if (!ModConfig.battlegearShieldBashOnAttack) {
            return false;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null
                || minecraft.currentScreen != null
                || minecraft.theWorld == null
                || minecraft.gameSettings == null
                || !isHeld(minecraft.gameSettings.keyBindAttack)) {
            return false;
        }

        EntityClientPlayerMP player = minecraft.thePlayer;
        if (player == null
                || !(player.inventory instanceof IInventoryPlayerBattle)
                || !(player instanceof IBattlePlayer)) {
            return false;
        }

        IInventoryPlayerBattle inventory = (IInventoryPlayerBattle) player.inventory;
        if (!inventory.battlegear2$isBattlemode()) {
            return false;
        }

        // The key can be released between input polling and this callback;
        // Battlegear's authoritative state is the reliable fallback. This
        // also prevents sword blocking from winning the same left-click tick.
        if (!isHeld(minecraft.gameSettings.keyBindUseItem)
                && !BattlegearUtils.isBlockingWithShield(player)) {
            return false;
        }

        ItemStack shieldStack = inventory.battlegear2$getCurrentOffhandWeapon();
        if (shieldStack == null || !(shieldStack.getItem() instanceof IShield)) {
            return false;
        }

        if (attackConsumed) return true;
        attackConsumed = true;

        IBattlePlayer battlePlayer = (IBattlePlayer) player;
        if (battlePlayer.battlegear2$getSpecialActionTimer() != 0) {
            return true;
        }

        IShield shield = (IShield) shieldStack.getItem();
        int bashWeight = EnchantmentHelper.getEnchantmentLevel(
                BaseEnchantment.bashWeight,
                shieldStack
        );
        float blockCost = 0.33F - 0.06F * bashWeight;
        if (BattlegearClientTickHandeler.getBlockTime() < blockCost) {
            return true;
        }

        // A main-hand sword can still have vanilla's block-use state active
        // while the Battlegear shield is raised. End that local use before
        // starting the bash so the sword's block action cannot visually or
        // logically win the same click.
        if (player.isBlocking() && player.getItemInUse() != shieldStack) {
            minecraft.playerController.onStoppedUsingItem(player);
        }

        Battlegear.packetHandler.sendPacketToServer(
                new BattlegearAnimationPacket(EnumBGAnimations.SpecialAction, player).generatePacket()
        );
        battlePlayer.battlegear2$setSpecialActionTimer(shield.getBashTimer(shieldStack));
        BattlegearClientTickHandeler.reduceBlockTime(blockCost);
        return true;
    }

    private static boolean isHeld(KeyBinding binding) {
        if (binding == null) {
            return false;
        }
        int keyCode = binding.getKeyCode();
        return keyCode < 0
                ? Mouse.isButtonDown(keyCode + 100)
                : keyCode > 0 && Keyboard.isKeyDown(keyCode);
    }
}
