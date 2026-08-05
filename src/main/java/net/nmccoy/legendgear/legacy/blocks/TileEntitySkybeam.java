package net.nmccoy.legendgear.legacy.blocks;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntitySkybeam extends TileEntity {

	public int powerlevel;
	public static int MAX_POWER = 10;
	public boolean powered;
	
	public TileEntitySkybeam() {
		// TODO Auto-generated constructor stub
		
	}
	@Override
	 public double getMaxRenderDistanceSquared()
	    {
	        return 65536.0D;
	    }

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return INFINITE_EXTENT_AABB;
	}
	
	@Override
	public boolean canUpdate() {
		// TODO Auto-generated method stub
		return true;
	}
	
	@Override
	public void updateEntity() {
		// TODO Auto-generated method stub
		if(worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord))
		{
			if(!powered)
			{
				//do powerup stuff;
			}
			powerlevel = Math.min(powerlevel+1, MAX_POWER);
			powered = true;
		}
		else
		{
			if(powered)
			{
				//do powerdown stuff;
			}
			powerlevel = Math.max(powerlevel-1, 0);
			powered = false;
		}
	}

}


