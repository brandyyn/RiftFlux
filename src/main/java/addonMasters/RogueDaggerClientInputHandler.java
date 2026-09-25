package addonMasters;

import addonMasters.packets.PacketRogueDaggerUseReleased;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Polls dagger attack input edges and re-arms one crouch-click per press. */
public final class RogueDaggerClientInputHandler {
    private boolean wasAttackDown;
    private boolean wasUseDown;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null) {
            this.wasAttackDown = false;
            this.wasUseDown = false;
            return;
        }

        boolean attackDown = isKeyDown(minecraft.gameSettings.keyBindAttack);
        boolean useDown = isKeyDown(minecraft.gameSettings.keyBindUseItem);
        if (minecraft.currentScreen == null) {
            if (attackDown && !this.wasAttackDown) {
                RogueDaggerLunge.startClientLeftClickAttackAnimation(player);
            }
            if (useDown && !this.wasUseDown && player.isSneaking()) {
                RogueDaggerLunge.startClientDualDaggerAttackAnimation(player);
            }
        }
        if (!useDown && RogueDaggerLunge.releaseClientSneakClick(player)) {
            RpgMastersAddon.SNW.sendToServer(new PacketRogueDaggerUseReleased());
        }
        this.wasAttackDown = attackDown;
        this.wasUseDown = useDown;
    }

    private static boolean isKeyDown(KeyBinding binding) {
        int keyCode = binding.getKeyCode();
        if (keyCode == Keyboard.KEY_NONE) {
            return false;
        }
        return keyCode < 0 ? Mouse.isButtonDown(keyCode + 100) : Keyboard.isKeyDown(keyCode);
    }
}
