package com.voidsrift.riftflux.mixin.late.chocolatequest;

import com.chocolate.chocolateQuest.utils.PlayerManager;
import com.voidsrift.riftflux.compat.CQStaminaActivity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.chocolate.chocolateQuest.gui.GuiInGameStats", remap = false)
public abstract class MixinGuiInGameStats_IdleStamina {
    @Redirect(method = "onRenderExperienceBar", at = @At(value = "INVOKE",
            target = "Lcom/chocolate/chocolateQuest/utils/PlayerManager;getStamina(Lnet/minecraft/entity/player/EntityPlayer;)F"))
    private float riftflux$onlyReadDepletedStamina(EntityPlayer player) {
        CQStaminaActivity activity = (CQStaminaActivity) player;
        if (!activity.riftflux$hasStaminaDeficit()) return Float.MAX_VALUE;
        float stamina = PlayerManager.getStamina(player);
        return activity.riftflux$hasStaminaDeficit() ? stamina : Float.MAX_VALUE;
    }

    @Redirect(method = "onRenderExperienceBar", at = @At(value = "INVOKE",
            target = "Lcom/chocolate/chocolateQuest/utils/PlayerManager;getMaxStamina(Lnet/minecraft/entity/player/EntityPlayer;)F"))
    private float riftflux$onlyReadActiveStaminaLimit(EntityPlayer player) {
        return ((CQStaminaActivity) player).riftflux$hasStaminaDeficit()
                ? PlayerManager.getMaxStamina(player) : Float.MAX_VALUE;
    }
}
