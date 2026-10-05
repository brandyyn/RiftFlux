package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.combat.torohealth.client.event.ToroHealthEventHandler;
import com.voidsrift.riftflux.combat.torohealth.mixins.EntityLivingBaseExt;
import com.voidsrift.riftflux.pets.PetKnockdownHealthAccess;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * One hook for entity metadata the client receives from the server. A remote entity's health (and tame/owner data)
 * only changes here, never through setHealth, so features that react to those changes listen here instead of polling
 * every entity every tick:
 * <ul>
 *     <li>pet knockdown refreshes its cached knocked-down flag;</li>
 *     <li>ToroHealth shows healing numbers when the update carries health.</li>
 * </ul>
 * Each listener is only reached when its own mixin is applied to the entity (checked by interface).
 */
@Mixin(DataWatcher.class)
public abstract class MixinDataWatcher_EntitySync {
    /** Data watcher id of EntityLivingBase health. */
    @Unique
    private static final int RIFTFLUX_HEALTH_ID = 6;

    @Shadow
    @Final
    private Entity field_151511_a;

    @Inject(method = "updateWatchedObjectsFromList(Ljava/util/List;)V", at = @At("TAIL"))
    private void riftflux$onServerMetadata(List<?> list, CallbackInfo ci) {
        Entity owner = this.field_151511_a;
        if (owner instanceof PetKnockdownHealthAccess) {
            ((PetKnockdownHealthAccess) owner).riftflux$refreshKnockdownHealth();
        }
        if (owner instanceof EntityLivingBaseExt && riftflux$containsHealth(list)) {
            ToroHealthEventHandler.onClientHealthChanged((EntityLivingBase) owner);
        }
    }

    @Unique
    private static boolean riftflux$containsHealth(List<?> list) {
        for (int i = 0; i < list.size(); i++) {
            if (((DataWatcher.WatchableObject) list.get(i)).getDataValueId() == RIFTFLUX_HEALTH_ID) {
                return true;
            }
        }
        return false;
    }
}
