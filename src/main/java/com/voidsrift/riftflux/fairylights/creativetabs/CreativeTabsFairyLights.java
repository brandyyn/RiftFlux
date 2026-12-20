package com.voidsrift.riftflux.fairylights.creativetabs;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.voidsrift.riftflux.fairylights.FairyLights;

public class CreativeTabsFairyLights extends CreativeTabs {
	public CreativeTabsFairyLights() {
		super(FairyLights.MODID);
	}

	@Override
	public Item getTabIconItem() {
		return FairyLights.fairyLights;
	}
}
