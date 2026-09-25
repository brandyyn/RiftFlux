package com.voidsrift.riftflux.vortex.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import com.voidsrift.riftflux.vortex.hexxitgear.core.HexxitGearSet;
import com.voidsrift.riftflux.vortex.hexxitgear.network.PacketActivateHexxitArmor;
import com.voidsrift.riftflux.vortex.network.ModPackets;
import net.mcft.copy.betterstorage.BetterStorage;
import net.mcft.copy.betterstorage.item.ItemDrinkingHelmet;
import net.mcft.copy.betterstorage.network.packet.PacketDrinkingHelmetUse;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.ISpecialAbility;
import rpgInventory.utils.RpgUtility;

/** One client key dispatches both optional armour-set ability systems. */
public final class ArmourSetAbilityKeyHandler {
    private static final String RIFT_FLUX_CATEGORY = "RiftFlux";
    private static final KeyBinding KEY = new KeyBinding(
            "key.activateArmourSetAbility", 33, RIFT_FLUX_CATEGORY);
    private static boolean registered;

    private ArmourSetAbilityKeyHandler() {
    }

    public static void register() {
        if (registered || (!ModConfig.enableRpgInventoryModule
                && !HexxitGearContent.isEnabled()
                && !(ModConfig.enableBetterStorageModule && ModConfig.betterStorageDrinkingHelmetEnabled))) {
            return;
        }
        registered = true;
        ClientRegistry.registerKeyBinding(KEY);
        FMLCommonHandler.instance().bus().register(new ArmourSetAbilityKeyHandler());
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        if (!KEY.isPressed() || screen != null || mc.thePlayer == null) {
            return;
        }

        if (ModConfig.enableRpgInventoryModule) {
            activateRpgAbility(mc);
        }
        if (HexxitGearContent.isEnabled() && HexxitGearSet.find(mc.thePlayer) != null) {
            ModPackets.instance.sendToServer(new PacketActivateHexxitArmor());
        }
        if (ModConfig.enableBetterStorageModule && ModConfig.betterStorageDrinkingHelmetEnabled
                && ItemDrinkingHelmet.getDrinkingHelmet(mc.thePlayer) != null) {
            BetterStorage.networkChannel.sendToServer(new PacketDrinkingHelmetUse());
        }
    }

    public static String getKeyDisplayString() {
        return GameSettings.getKeyDisplayString(KEY.getKeyCode());
    }

    private static void activateRpgAbility(Minecraft mc) {
        ItemStack item = mc.thePlayer.getCurrentEquippedItem();
        if (item == null) {
            return;
        }
        Item heldItem = item.getItem();
        ISpecialAbility ability = RpgUtility.allAbilities.get(heldItem);
        if (ability != null && RpgUtility.canSpecial(mc.thePlayer, heldItem)) {
            ability.specialAbility(item);
        }
    }
}
