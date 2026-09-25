package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearNumberKeyHandler;
import com.voidsrift.riftflux.battlegear.BattlegearShieldBash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Battlegear's END client-tick transition restores the previous battle slot
 * whenever vanilla changes currentItem to 0-8. Cancel that transition when
 * the RiftFlux number-key path intentionally selected a normal hotbar slot;
 * restoring it and correcting the slot afterward causes a visible battle-slot
 * flash and can also send the wrong held-item packet.
 */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.BattlegearClientTickHandeler", remap = false)
public abstract class MixinBattlegearClientTick_NumberKeys {
    @Inject(
            method = "keyDown(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void riftflux$resetShieldBashClickLatch(ClientTickEvent event, CallbackInfo ci) {
        if (event != null && event.phase == Phase.START) {
            BattlegearShieldBash.beginClientTick();
        }
    }

    @Inject(
            method = "keyDown(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$cancelBattlegearRestore(ClientTickEvent event, CallbackInfo ci) {
        if (event == null || event.phase != Phase.END) {
            return;
        }
        int hotbarIndex = BattlegearNumberKeyHandler.consumePendingNormalHotbarSelection();
        if (!ModConfig.battlegearNumberKeysSelectInventory
                || hotbarIndex < 0
                || hotbarIndex >= 9) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityClientPlayerMP player = minecraft.thePlayer;
        if (player == null || minecraft.currentScreen != null || player.inventory == null) {
            return;
        }

        player.inventory.currentItem = hotbarIndex;
        PlayerControllerMP controller = minecraft.playerController;
        if (controller != null) {
            controller.updateController();
        }
        // The only END-phase work in Battlegear's keyDown method is the
        // battle-slot restoration that we must suppress for this selection.
        ci.cancel();
    }
}
