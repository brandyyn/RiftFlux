package com.voidsrift.riftflux.mixin.late.armourersworkshop;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import riskyken.armourersWorkshop.client.gui.controls.GuiTabPanel;
import riskyken.armourersWorkshop.client.gui.controls.GuiTabbed;

@Mixin(value = GuiTabbed.class, remap = false)
public interface GuiTabbedAccessor {
    @Accessor("tabList")
    ArrayList<GuiTabPanel> riftflux$getTabList();
}
