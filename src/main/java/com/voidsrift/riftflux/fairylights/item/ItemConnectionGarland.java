package com.voidsrift.riftflux.fairylights.item;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.connection.ConnectionType;

import net.minecraft.block.Block;

public class ItemConnectionGarland extends ItemConnection {
	public ItemConnectionGarland() {
		setTextureName(FairyLights.MODID + ":garland");
	}

	@Override
	public ConnectionType getConnectionType() {
		return ConnectionType.GARLAND;
	}
}
