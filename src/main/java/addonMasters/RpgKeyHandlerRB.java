/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.gameevent.InputEvent$KeyInputEvent
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.item.ItemStack
 */
package addonMasters;

import addonMasters.RpgMastersAddon;
import cpw.mods.fml.common.gameevent.InputEvent;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.minecraft.item.ItemStack;
import rpgInventory.handlers.RPGKeyHandler;

public class RpgKeyHandlerRB
extends RPGKeyHandler {
    @Override
    public void keys(InputEvent.KeyInputEvent evt) {
        // Shared ArmourSetAbilityKeyHandler owns combined ability dispatch.
    }

    @Override
    public void specialAbility(ItemStack item) {
        try {
            if (item.getItem().equals(RpgMastersAddon.daggers)) {
                ByteArrayOutputStream bt = new ByteArrayOutputStream();
                DataOutputStream out = new DataOutputStream(bt);
                try {
                    out.writeInt(14);
                }
                catch (IOException ex) {
                    Logger.getLogger(RPGKeyHandler.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}
