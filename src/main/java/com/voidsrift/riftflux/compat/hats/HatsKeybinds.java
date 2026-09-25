package com.voidsrift.riftflux.compat.hats;

import cpw.mods.fml.client.registry.ClientRegistry;
import hats.common.Hats;
import hats.common.packet.PacketPing;
import ichun.client.keybind.KeyBind;
import ichun.common.core.network.PacketHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentTranslation;
import org.lwjgl.input.Keyboard;

public final class HatsKeybinds {

    private static final String CATEGORY = "RiftFlux";
    private static final String DESCRIPTION = "Open Hats GUI";
    private static boolean registered = false;
    private static KeyBinding openGui;

    private HatsKeybinds() {
    }

    public static void ensureRegistered() {
        if (registered) {
            return;
        }
        int keyCode = Keyboard.KEY_H;
        try {
            if (Hats.config != null) {
                KeyBind keyBind = Hats.config.getKeyBind("guiKeyBind");
                if (keyBind != null) {
                    keyCode = keyBind.keyIndex;
                }
            }
        } catch (Throwable ignored) {
            // If Hats isn't fully initialized, fall back to the default.
        }
        openGui = new KeyBinding(DESCRIPTION, keyCode, CATEGORY);
        ClientRegistry.registerKeyBinding(openGui);
        registered = true;
    }

    public static boolean isOpenGuiPressed() {
        return registered && openGui != null && openGui.isPressed();
    }

    /** Opens Hats through the same mode checks used by the Hats keybind mixin. */
    public static void openGui() {
        openGui(null);
    }

    /** Opens Hats and remembers a screen to return to when opened from a GUI button. */
    public static void openGui(GuiScreen returnScreen) {
        if (Hats.config == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null) {
            return;
        }

        int mode = Hats.config.getSessionInt("playerHatsMode");
        if (mode == 3) {
            PacketHandler.sendToServer(Hats.channels, new PacketPing(0, false));
            return;
        }
        if (mode == 2) {
            minecraft.thePlayer.addChatMessage(new ChatComponentTranslation("hats.lockedMode"));
            return;
        }
        if (mode == 5) {
            String currentKing = Hats.config.getSessionString("currentKing");
            if (!currentKing.equalsIgnoreCase(minecraft.thePlayer.getCommandSenderName())) {
                minecraft.thePlayer.addChatMessage(new ChatComponentTranslation(
                        "hats.kingOfTheHat.notKing",
                        currentKing
                ));
                return;
            }
        }

        if (returnScreen == null) {
            HatsPetGuiCompat.clearInventoryReturnScreen();
        } else {
            HatsPetGuiCompat.setInventoryReturnScreen(returnScreen);
        }
        Hats.proxy.openHatsGui();
    }
}
