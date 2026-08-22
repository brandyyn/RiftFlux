package terraWorld.terraArts.Network.Proxy;

import com.voidsrift.riftflux.terraarts.TerraArtsContent;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import terraWorld.terraArts.Common.Inventory.ContainerChest;
import terraWorld.terraArts.Common.Inventory.ContainerCombinery;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Common.Tile.TileEntityTACombiner;

public class CommonProxy implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != TerraArtsContent.BLOCK_GUI_ID) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityTAChest) return new ContainerChest(player.inventory, (TileEntityTAChest) tile);
        if (tile instanceof TileEntityTACombiner) return new ContainerCombinery(player.inventory, tile);
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
