package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.compat.CQStaminaActivity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_CQStaminaActivity implements CQStaminaActivity {
    @Unique private boolean riftflux$cqStaminaDeficit;
    @Unique private int riftflux$cqLastStaminaTick;
    public boolean riftflux$hasStaminaDeficit() { return riftflux$cqStaminaDeficit; }
    public void riftflux$setStaminaDeficit(boolean active) { riftflux$cqStaminaDeficit = active; }
    public int riftflux$takeStaminaTicks() {
        int now = ((EntityPlayer) (Object) this).ticksExisted;
        int elapsed = now - riftflux$cqLastStaminaTick;
        riftflux$cqLastStaminaTick = now;
        return elapsed;
    }
}
