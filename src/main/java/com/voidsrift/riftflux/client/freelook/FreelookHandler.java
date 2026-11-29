package com.voidsrift.riftflux.client.freelook;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;

/**
 * Third-person freelook: while the key is held in third person, mouse input orbits the camera
 * instead of turning the player. The keybind, overlay handler and renderer mixin are only
 * registered when {@link ModConfig#enableFreelook} is true.
 */
public final class FreelookHandler {

    private static final KeyBinding FREELOOK_KEY = new KeyBinding("key.riftflux.freelook", Keyboard.KEY_LMENU, "RiftFlux");
    private static boolean registered;

    private static boolean active;
    private static float cameraYaw;
    private static float cameraPitch;

    // Saved entity angles while the camera angles are swapped in.
    private static float savedYaw;
    private static float savedPrevYaw;
    private static float savedPitch;
    private static float savedPrevPitch;
    private static int swapDepth;

    private FreelookHandler() {
    }

    public static void bootstrap() {
        if (registered) {
            return;
        }
        ClientRegistry.registerKeyBinding(FREELOOK_KEY);
        if (ModConfig.freelookHideCrosshair) {
            MinecraftForge.EVENT_BUS.register(new FreelookHandler());
        }
        registered = true;
    }

    public static boolean isActive() {
        return active;
    }

    /** Called once per frame before mouse input is applied. */
    public static void updateFrame(Minecraft mc) {
        boolean wanted = registered
                && mc.thePlayer != null
                && mc.currentScreen == null
                && mc.inGameHasFocus
                && mc.gameSettings.thirdPersonView != 0
                && FREELOOK_KEY.getIsKeyPressed();
        if (wanted && !active) {
            cameraYaw = mc.thePlayer.rotationYaw;
            cameraPitch = mc.thePlayer.rotationPitch;
        }
        active = wanted;
    }

    /** Mirrors {@link Entity#setAngles(float, float)} on the camera angles. */
    public static void turnCamera(float yaw, float pitch) {
        cameraYaw += yaw * 0.15F;
        cameraPitch = MathHelper.clamp_float(cameraPitch - pitch * 0.15F, -90.0F, 90.0F);
    }

    /** Temporarily replaces the view entity's angles with the camera angles. Pair with {@link #restoreAngles}. */
    public static void swapInCameraAngles(Entity entity) {
        if (swapDepth++ != 0) {
            return;
        }
        savedYaw = entity.rotationYaw;
        savedPrevYaw = entity.prevRotationYaw;
        savedPitch = entity.rotationPitch;
        savedPrevPitch = entity.prevRotationPitch;
        entity.rotationYaw = entity.prevRotationYaw = cameraYaw;
        entity.rotationPitch = entity.prevRotationPitch = cameraPitch;
    }

    public static void restoreAngles(Entity entity) {
        if (--swapDepth != 0) {
            return;
        }
        entity.rotationYaw = savedYaw;
        entity.prevRotationYaw = savedPrevYaw;
        entity.rotationPitch = savedPitch;
        entity.prevRotationPitch = savedPrevPitch;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (active && event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            event.setCanceled(true);
        }
    }
}
