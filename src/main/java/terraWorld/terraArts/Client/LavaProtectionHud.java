package terraWorld.terraArts.Client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;
import terraWorld.terraArts.Common.Inventory.TAPlayerState;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Extra Utilities 2-style resource bar for the shared lava protection pool of
 * the Lava Charm and Lava Waders. It draws the vanilla jump-bar sprites,
 * tinted, over the experience bar.
 *
 * Rendering in the EXPERIENCE Post event at normal priority keeps it inside
 * the Dual Hotbar's EXPERIENCE translation (pushed at HIGHEST Pre, popped at
 * LOWEST Post), so the bar follows the experience bar for every hotbar
 * layout without duplicating that offset. When a mount replaces the
 * experience bar with its jump bar, Forge does not fire EXPERIENCE and the
 * bar stays hidden, as in Extra Utilities 2.
 */
public final class LavaProtectionHud extends Gui {
    private static final int BAR_WIDTH = 182;

    @SubscribeEvent
    public void onExperience(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE || !ModConfig.terraArtsLavaProtectionHud) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.playerController == null || !mc.playerController.shouldDrawHUD()) return;
        int max = ModConfig.terraArtsLavaCharmProtectionTicks;
        if (max <= 0) return;
        InventoryArtifacts inventory = TAUtils.getInventory(mc.thePlayer);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (!loadout.has(AccessoryLoadout.LAVA_CHARM) && !loadout.has(AccessoryLoadout.LAVA_WALK)) return;
        int ticks = inventory.state().lavaTicks;
        // FULL means the pool has never been drawn on or has refilled.
        if (ticks == TAPlayerState.FULL) return;
        int remaining = Math.max(0, Math.min(max, ticks));
        if (remaining >= max) return;

        ScaledResolution res = event.resolution;
        int x = res.getScaledWidth() / 2 - 91;
        int y = res.getScaledHeight() - 29;
        int filled = (int) ((float) remaining / max * (BAR_WIDTH + 1));

        mc.getTextureManager().bindTexture(Gui.icons);
        GL11.glColor4f(1.0F, 0.42F, 0.08F, 1.0F);
        drawTexturedModalRect(x, y, 0, 84, BAR_WIDTH, 5);
        if (filled > 0) drawTexturedModalRect(x, y, 0, 89, filled, 5);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
