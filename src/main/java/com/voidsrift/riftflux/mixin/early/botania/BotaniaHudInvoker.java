package com.voidsrift.riftflux.mixin.early.botania;

import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "vazkii.botania.client.core.handler.HUDHandler", remap = false)
public interface BotaniaHudInvoker {
    @Invoker("renderManaInvBar")
    void riftflux$renderManaInvBar(ScaledResolution resolution, boolean creative, int mana, int maxMana);
}
