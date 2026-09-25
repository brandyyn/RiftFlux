package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

/**
 * Routes number-key selection back to the ordinary hotbar while Battlegear is
 * in battle mode.  The early Minecraft hook is the authoritative path; this
 * event handler remains a fallback for loaders where the early hook cannot be
 * transformed, and its pending selection is applied after Battlegear's tick.
 */
public final class BattlegearNumberKeyHandler {
    private static final BattlegearNumberKeyHandler INSTANCE =
            new BattlegearNumberKeyHandler();
    private static boolean registered;
    private static int pendingNormalHotbarSelection = -1;

    private BattlegearNumberKeyHandler() {
    }

    /**
     * Records a vanilla hotbar key until Battlegear's client tick has
     * finished. Battlegear restores its battle slot at the end of that tick,
     * so the selection must be applied after its transition code.
     */
    public static void markNormalHotbarSelection(int hotbarIndex) {
        if (hotbarIndex >= 0 && hotbarIndex < 9) {
            pendingNormalHotbarSelection = hotbarIndex;
        }
    }

    public static int consumePendingNormalHotbarSelection() {
        int selection = pendingNormalHotbarSelection;
        pendingNormalHotbarSelection = -1;
        return selection;
    }

    public static void bootstrap() {
        if (registered
                || !BattlegearCompat.isAvailable()) {
            return;
        }
        registered = true;
        // KeyInputEvent is posted on FML's common event bus.  Keep the Forge
        // registration as well for forks that forward input there; the
        // handler is idempotent because it only writes the same hotbar index.
        FMLCommonHandler.instance().bus().register(INSTANCE);
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        // The handler can remain registered after a live config reload.  Check
        // the setting at the event boundary as well as during bootstrap so
        // disabling the option immediately restores Battlegear's native key
        // handling instead of leaving the old behavior latched on.
        if (!ModConfig.battlegearNumberKeysSelectInventory || !Keyboard.getEventKeyState()) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null
                || minecraft.currentScreen != null
                || minecraft.thePlayer == null
                || minecraft.gameSettings == null
                || !BattlegearCompat.isBattlemode(minecraft.thePlayer)) {
            return;
        }

        int hotbarIndex = getHotbarIndex(minecraft.gameSettings.keyBindsHotbar,
                Keyboard.getEventKey());
        if (hotbarIndex < 0) {
            return;
        }

        EntityPlayer player = minecraft.thePlayer;
        markNormalHotbarSelection(hotbarIndex);
        if (player.inventory.currentItem == hotbarIndex) {
            return;
        }

        player.inventory.currentItem = hotbarIndex;
        if (minecraft.playerController != null) {
            minecraft.playerController.updateController();
        }
    }

    private static int getHotbarIndex(KeyBinding[] hotbarKeys, int keyCode) {
        if (hotbarKeys == null) {
            return -1;
        }
        for (int index = 0; index < hotbarKeys.length && index < 9; index++) {
            KeyBinding key = hotbarKeys[index];
            if (key != null && key.getKeyCode() == keyCode) {
                return index;
            }
        }
        return -1;
    }
}
