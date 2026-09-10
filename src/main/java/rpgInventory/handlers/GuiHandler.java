/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.IGuiHandler
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.world.World
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import rpgInventory.block.te.GuiMF;
import rpgInventory.block.te.MoldContainer;
import rpgInventory.block.te.TEMold;

public class GuiHandler
implements IGuiHandler {
    public static final int MOLD_FORGE_ID = 15001;

    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == MOLD_FORGE_ID) {
            return new GuiMF(player.inventory, (TEMold)world.getTileEntity(x, y, z));
        }
        return null;
    }

    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == MOLD_FORGE_ID) {
            return new MoldContainer(player.inventory, (TEMold)world.getTileEntity(x, y, z));
        }
        return null;
    }
}
