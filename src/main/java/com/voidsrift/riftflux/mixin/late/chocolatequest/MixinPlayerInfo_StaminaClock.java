package com.voidsrift.riftflux.mixin.late.chocolatequest;

import com.chocolate.chocolateQuest.utils.PlayerManager;
import com.voidsrift.riftflux.compat.CQStaminaActivity;
import com.voidsrift.riftflux.compat.CQStaminaClock;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "com.chocolate.chocolateQuest.utils.PlayerInfo", remap = false)
public abstract class MixinPlayerInfo_StaminaClock implements CQStaminaClock {
    @Shadow public float stamina;
    public void riftflux$recoverStamina(EntityPlayer player) {
        // CQ's integrated-server singleton can be shared by several players. Each
        // caller owns its tick clock; one player's lookup must not reset another's.
        int elapsed = ((CQStaminaActivity) player).riftflux$takeStaminaTicks();
        if (elapsed > 0) {
            float max = PlayerManager.getMaxStamina(player);
            // Preserve CQ's repeated float additions, not elapsed * 0.075 rounding.
            // Stop once full (or float precision prevents further recovery).
            while (elapsed-- > 0 && stamina < max) {
                float next = Math.min(max, Math.max(0.0F, stamina + 0.075F));
                if (next == stamina) break;
                stamina = next;
            }
            stamina = Math.min(max, stamina);
            ((CQStaminaActivity) player).riftflux$setStaminaDeficit(stamina < max);
        }
    }
}
