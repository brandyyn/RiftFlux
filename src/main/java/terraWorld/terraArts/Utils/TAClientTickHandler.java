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
    private net.minecraft.world.World lastWorld;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || RFNetwork.CH == null) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityClientPlayerMP player = minecraft.thePlayer;
        if (minecraft.theWorld == null || player == null) {
            TAUtils.clearClientInventory();
            lastWorld = null;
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
            jumpDown = false;
            wasGrounded = true;
        }
        terraWorld.terraArts.Common.Inventory.InventoryArtifacts inventory = TAUtils.getInventory(player);
        TAUtils.updateInnateEffects(player, inventory.getLoadout());
        boolean grounded = player.onGround || player.isInWater() || player.isOnLadder();
        if (grounded) {
            TAUtils.resetGroundState(player);
            wasGrounded = true;
        }
        if (inventory.getLoadout().has(terraWorld.terraArts.Common.Inventory.AccessoryLoadout.HERMES_SPEED)) {
            TAUtils.updateHermesSpeed(player);
        }
        TAPlayerTickHandler.updateFluidWalking(player, inventory);
        TAPlayerTickHandler.updateSwimming(player, inventory);
        TAPlayerTickHandler.updateIceSkates(player, inventory);
        if (inventory.getLoadout().has(terraWorld.terraArts.Common.Inventory.AccessoryLoadout.HERMES_SPEED)) {
            ClientProxy.spawnHermesFeedback(player);
        }
        if (minecraft.currentScreen != null) {
            jumpDown = false;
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
        if (currentJump && !player.onGround && TAUtils.applyHeldFlight(player)) {
            RFNetwork.CH.sendToServer(new TAPacketIMSG(TAPacketIMSG.HOLD_FLIGHT));
            ClientProxy.spawnFlightFeedback(player);
        }
        jumpDown = currentJump;
        if (!grounded) wasGrounded = false;
    }

    private static boolean isKeyDown(KeyBinding binding) {
        int keyCode = binding.getKeyCode();
        if (keyCode == Keyboard.KEY_NONE) return false;
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100) : Keyboard.isKeyDown(keyCode);
    }
}
