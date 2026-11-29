package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import terraWorld.terraArts.Network.Proxy.ClientProxy;
import terraWorld.terraArts.Network.TAPacketIMSG;

public final class TAClientTickHandler {
    private boolean jumpDown;
    private boolean wasGrounded = true;
    /** Last held-flight state reported to the server. */
    private boolean flightHeld;
    private net.minecraft.world.World lastWorld;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || RFNetwork.CH == null) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityClientPlayerMP player = minecraft.thePlayer;
        if (minecraft.theWorld == null || player == null) {
            TAUtils.clearClientInventory();
            lastWorld = null;
            flightHeld = false;
            jumpDown = false;
            wasGrounded = true;
            return;
        }
        // A client player can survive a save/dimension transition while the
        // old accessory cache is still populated.  Bind the cache to the
        // actual world instance and drop the edge-triggered input state at
        // that boundary; no tick-side effect can leak into the next world.
        if (lastWorld != minecraft.theWorld) {
            TAUtils.clearClientInventory();
            lastWorld = minecraft.theWorld;
            flightHeld = false;
            jumpDown = false;
            wasGrounded = true;
        }
        terraWorld.terraArts.Common.Inventory.InventoryArtifacts inventory = TAUtils.getInventory(player);
        if (inventory.getLoadout().artifactCount() == 0) {
            // Nothing equipped: no accessory state can change.  Release any
            // held flight once so the server stops lifting.
            setFlightHeld(false);
            jumpDown = minecraft.currentScreen == null && isKeyDown(minecraft.gameSettings.keyBindJump);
            return;
        }
        // Fluid-walking collision is resolved by the client's own movement, so
        // the local allowance timer must advance here as well as on the server.
        TAPlayerTickHandler.updateFluidWalkingTimers(player, inventory);
        // Vanilla decrements air on both sides; mirroring the diving reserve
        // keeps the client bubble meter from fighting the server value.
        TAPlayerTickHandler.updateBreathing(player, inventory);
        // Mirror the lava protection pool so the HUD can show it without a packet;
        // the server copy remains authoritative for damage.
        TAPlayerTickHandler.updateLavaCharm(player, inventory);
        boolean grounded = player.onGround || player.isInWater() || player.isOnLadder();
        if (grounded) {
            TAUtils.resetGroundState(player, inventory);
            wasGrounded = true;
        }
        if (inventory.getLoadout().has(terraWorld.terraArts.Common.Inventory.AccessoryLoadout.HERMES_SPEED)) {
            TAUtils.updateHermesSpeed(player, inventory);
        }
        TAPlayerTickHandler.updateSwimming(player, inventory);
        TAPlayerTickHandler.updateIceSkates(player, inventory);
        if (inventory.getLoadout().has(terraWorld.terraArts.Common.Inventory.AccessoryLoadout.HERMES_SPEED)) {
            ClientProxy.spawnHermesFeedback(player);
        }
        if (minecraft.currentScreen != null) {
            jumpDown = false;
            setFlightHeld(false);
            return;
        }

        boolean currentJump = isKeyDown(minecraft.gameSettings.keyBindJump);
        if (currentJump && !jumpDown && !grounded && !wasGrounded) {
            int jumpStyle = TAUtils.getDoubleJumpStyle(player);
            // Do not emit a gameplay packet for an empty loadout.  The old
            // client sent this on every airborne jump press, which allowed a
            // stale server-side cache to grant a double jump after a world
            // transition even though the new client world had no accessory.
            if (jumpStyle != 0) {
                if (TAUtils.performDoubleJump(player)) ClientProxy.spawnDoubleJumpFeedback(player, jumpStyle);
                RFNetwork.CH.sendToServer(new TAPacketIMSG(TAPacketIMSG.DOUBLE_JUMP));
            }
        }
        boolean flying = currentJump && !player.onGround && TAUtils.applyHeldFlight(player);
        setFlightHeld(flying);
        if (flying) ClientProxy.spawnFlightFeedback(player);
        jumpDown = currentJump;
        if (!grounded) wasGrounded = false;
    }

    /**
     * Flight is reported on its edges only; the server repeats the lift each
     * tick while held.  Sending a packet every flying tick was 20 packets a
     * second per player for a single boolean.
     */
    private void setFlightHeld(boolean held) {
        if (held == flightHeld) return;
        flightHeld = held;
        RFNetwork.CH.sendToServer(new TAPacketIMSG(held ? TAPacketIMSG.HOLD_FLIGHT : TAPacketIMSG.RELEASE_FLIGHT));
    }

    private static boolean isKeyDown(KeyBinding binding) {
        int keyCode = binding.getKeyCode();
        if (keyCode == Keyboard.KEY_NONE) return false;
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100) : Keyboard.isKeyDown(keyCode);
    }
}
