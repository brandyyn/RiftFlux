package com.voidsrift.riftflux.mixin.early.battlegear;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;

/** Prevents menu input from becoming a Battlegear mode toggle when gameplay resumes. */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.BattlegearClientTickHandeler", remap = false)
public abstract class MixinBattlegearClientTick_MenuToggle {
    @Shadow private boolean drawDone;

    @Inject(
            method = "keyDown(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At("HEAD"),
            remap = false
    )
    private void riftflux$consumeDrawWeaponsInputInMenu(ClientTickEvent event, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.currentScreen != null) {
            // Battlegear skips key handling while a screen is open. Keep its
            // toggle disarmed until the key is released in gameplay, including
            // when a screen closes mid-tick (for example during a teleport).
            drawDone = true;
        }
    }
}
