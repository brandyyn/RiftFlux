package com.voidsrift.riftflux.mixin.early;

import java.util.Iterator;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Explosions in 1.7.10 push entities directly and ignore the knockback
 * resistance attribute, so the shield accessories' attribute does not cover
 * them.  Explosion records each player's exact push in its player-knockback
 * map, which the server also sends to that client in S27.  For shielded
 * players the push is subtracted again and the entry removed, so neither the
 * server nor the client applies it.  Damage is unaffected.
 */
@Mixin(Explosion.class)
public abstract class MixinExplosion_TerraArtsKnockback {
    @Inject(method = "doExplosionA", at = @At("TAIL"))
    private void riftflux$cancelShieldedKnockback(CallbackInfo ci) {
        Map<?, ?> pushes = ((Explosion) (Object) this).func_77277_b();
        if (pushes.isEmpty()) return;
        Iterator<? extends Map.Entry<?, ?>> iterator = pushes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<?, ?> entry = iterator.next();
            if (!(entry.getKey() instanceof EntityPlayer)) continue;
            EntityPlayer player = (EntityPlayer) entry.getKey();
            if (player.worldObj.isRemote || !TAUtils.hasKnockbackImmunity(player)) continue;
            Vec3 push = (Vec3) entry.getValue();
            player.motionX -= push.xCoord;
            player.motionY -= push.yCoord;
            player.motionZ -= push.zCoord;
            iterator.remove();
        }
    }
}
