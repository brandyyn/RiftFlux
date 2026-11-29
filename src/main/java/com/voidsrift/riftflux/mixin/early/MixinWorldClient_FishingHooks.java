package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.fishing.client.ClientFishingHooks;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldClient.class)
public abstract class MixinWorldClient_FishingHooks implements ClientFishingHooks {
    @Unique
    private ReferenceArrayList<EntityFishHook> riftflux$fishingHooks;

    @Inject(method = "onEntityAdded", at = @At("HEAD"), require = 1)
    private void riftflux$indexFishingHook(Entity entity, CallbackInfo ci) {
        if (!(entity instanceof EntityFishHook)) {
            return;
        }
        if (riftflux$fishingHooks == null) {
            riftflux$fishingHooks = new ReferenceArrayList<>(2);
        }
        riftflux$fishingHooks.add((EntityFishHook) entity);
    }

    @Inject(method = "onEntityRemoved", at = @At("HEAD"), require = 1)
    private void riftflux$removeFishingHook(Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityFishHook && riftflux$fishingHooks != null) {
            riftflux$fishingHooks.remove(entity);
        }
    }

    @Override
    public boolean riftflux$hasAttachedFishingHook(EntityPlayer player) {
        ReferenceArrayList<EntityFishHook> hooks = riftflux$fishingHooks;
        if (hooks == null) {
            return false;
        }
        for (int i = 0; i < hooks.size(); i++) {
            // Owner and attachment can change after the spawn packet.
            if (ClientFishingHooks.isAttached(hooks.get(i), player)) {
                return true;
            }
        }
        return false;
    }
}
