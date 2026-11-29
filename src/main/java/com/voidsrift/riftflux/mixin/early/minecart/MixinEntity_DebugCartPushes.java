package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Diagnostic, loaded only with DebugCartPushes: logs who pushes an empty cart (vanilla and Railcraft both push carts
 * through addVelocity), with the call stack, for the first 30 pushes. For tracking down carts that move when nobody
 * should be pushing them.
 */
@Mixin(Entity.class)
public abstract class MixinEntity_DebugCartPushes {
    @Unique
    private static final Logger RIFTFLUX$LOG = LogManager.getLogger("RiftFlux Cart Pushes");
    @Unique
    private static int riftflux$logged;

    @Shadow
    public Entity riddenByEntity;

    @Inject(method = "addVelocity", at = @At("HEAD"))
    private void riftflux$logCartPush(double x, double y, double z, CallbackInfo ci) {
        if (!((Object) this instanceof EntityMinecart) || riddenByEntity != null || riftflux$logged >= 30) {
            return;
        }
        Entity cart = (Entity) (Object) this;
        riftflux$logged++;
        RIFTFLUX$LOG.warn(String.format("Push %d on %s at (%.2f, %.2f, %.2f), %s side: velocity (%.4f, %.4f, %.4f)",
                riftflux$logged, cart.getClass().getName(), cart.posX, cart.posY, cart.posZ,
                cart.worldObj.isRemote ? "client" : "server", x, y, z), new Throwable("pushed from"));
    }
}
