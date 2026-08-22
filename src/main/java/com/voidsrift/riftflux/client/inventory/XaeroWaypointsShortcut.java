package com.voidsrift.riftflux.client.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import xaero.common.XaeroMinimapSession;
import xaero.common.gui.GuiWaypoints;
import xaero.common.minimap.waypoints.WaypointsManager;
import xaero.minimap.XaeroMinimap;

final class XaeroWaypointsShortcut {
    private static GuiScreen inventoryParent;
    private static GuiScreen inventoryWaypointsScreen;

    private XaeroWaypointsShortcut() {
    }

    static void open(GuiScreen parent) {
        XaeroMinimap mod = XaeroMinimap.instance;
        XaeroMinimapSession session = XaeroMinimapSession.getCurrentSession();
        if (mod == null || session == null || mod.getSettings() == null) {
            return;
        }

        WaypointsManager waypointsManager = session.getWaypointsManager();
        if (waypointsManager == null || !mod.getSettings().waypointsGUI(waypointsManager)) {
            return;
        }

        GuiScreen screen = new GuiWaypoints(mod, session, parent, null);
        inventoryWaypointsScreen = screen;
        inventoryParent = parent instanceof net.minecraft.client.gui.inventory.GuiInventory ? parent : null;
        Minecraft.getMinecraft().displayGuiScreen(screen);
    }

    static boolean returnToInventory(GuiScreen screen) {
        if (screen != inventoryWaypointsScreen || inventoryParent == null) {
            return false;
        }
        Minecraft.getMinecraft().displayGuiScreen(inventoryParent);
        inventoryWaypointsScreen = null;
        inventoryParent = null;
        return true;
    }
}
