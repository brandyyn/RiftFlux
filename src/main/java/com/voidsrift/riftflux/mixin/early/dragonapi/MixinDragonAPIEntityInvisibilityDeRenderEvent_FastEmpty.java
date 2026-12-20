package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.ListenerList;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * Short-circuits DragonAPI's EntityInvisibilityDeRenderEvent.fire(Entity, EntityPlayer)
 * when no Forge EventBus listeners are registered, returning the exact default visibility
 * check without allocating an event object on every Entity.isInvisibleToPlayer call.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.Client.EntityInvisibilityDeRenderEvent", remap = false)
public abstract class MixinDragonAPIEntityInvisibilityDeRenderEvent_FastEmpty {

    @Shadow(remap = false)
    private static ListenerList LISTENER_LIST;

    @Unique
    private static volatile int riftflux$checkedGen = -1;

    @Unique
    private static volatile boolean riftflux$noListeners;

    @WrapMethod(
            method = "fire(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/player/EntityPlayer;)Z",
            remap = false
    )
    private static boolean riftflux$fastFire(
            Entity entity, EntityPlayer caller, Operation<Boolean> original) {
        int gen = FastEventBusState.GENERATION.get();
        if (gen != riftflux$checkedGen) {
            ListenerList list = LISTENER_LIST;
            if (list != null) {
                riftflux$noListeners = FastEventBusState.hasNoRealForgeListeners(list);
                riftflux$checkedGen = gen;
            } else {
                // Allow one call to run setup() so LISTENER_LIST is populated with its parent chain.
                return original.call(entity, caller);
            }
        }
        if (riftflux$noListeners) {
            if (entity instanceof EntityPlayer) {
                if (!entity.isInvisible()) {
                    return false;
                }
                Team team = ((EntityPlayer) entity).getTeam();
                if (team != null && caller != null && caller.getTeam() == team && team.func_98297_h()) {
                    return false;
                }
                return true;
            }
            return entity.isInvisible();
        }
        return original.call(entity, caller);
    }
}
