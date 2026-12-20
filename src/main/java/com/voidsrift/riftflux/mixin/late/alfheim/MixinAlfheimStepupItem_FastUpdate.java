package com.voidsrift.riftflux.mixin.late.alfheim;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.HashSet;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Avoids Alfheim IStepupItem$Companion.updateStep's per-entity per-tick UUID.toString() allocation
 * for non-player living entities that neither wear an IStepupItem nor were previously boosted.
 */
@Pseudo
@Mixin(targets = "alfheim.api.item.IStepupItem$Companion", remap = false)
public abstract class MixinAlfheimStepupItem_FastUpdate {

    @Shadow(remap = false)
    private static HashSet<String> playersWithStepup;

    @Unique
    private static final Class<?> RIFTFLUX$STEPUP_ITEM_CLASS = riftflux$resolveStepupClass();

    @Unique
    private static final IntOpenHashSet RIFTFLUX$TRACKED_NON_PLAYERS = new IntOpenHashSet();

    @Unique
    private static volatile boolean riftflux$hasTrackedNonPlayers;

    @Unique
    private static Class<?> riftflux$resolveStepupClass() {
        try {
            return Class.forName(
                    "alfheim.api.item.IStepupItem",
                    false,
                    MixinAlfheimStepupItem_FastUpdate.class.getClassLoader()
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "updateStep(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipNonStepupMobs(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        if (RIFTFLUX$STEPUP_ITEM_CLASS == null || event == null) {
            return;
        }
        EntityLivingBase entity = event.entityLiving;
        if (entity == null) {
            ci.cancel();
            return;
        }
        if (entity instanceof EntityPlayer) {
            return;
        }
        for (int slot = 0; slot < 5; slot++) {
            ItemStack stack = entity.getEquipmentInSlot(slot);
            if (stack != null && RIFTFLUX$STEPUP_ITEM_CLASS.isInstance(stack.getItem())) {
                synchronized (RIFTFLUX$TRACKED_NON_PLAYERS) {
                    RIFTFLUX$TRACKED_NON_PLAYERS.add(entity.getEntityId());
                    riftflux$hasTrackedNonPlayers = true;
                }
                return;
            }
        }
        if (!riftflux$hasTrackedNonPlayers) {
            ci.cancel();
            return;
        }
        synchronized (RIFTFLUX$TRACKED_NON_PLAYERS) {
            if (playersWithStepup == null || playersWithStepup.isEmpty()) {
                RIFTFLUX$TRACKED_NON_PLAYERS.clear();
                riftflux$hasTrackedNonPlayers = false;
                ci.cancel();
                return;
            }
            if (!RIFTFLUX$TRACKED_NON_PLAYERS.remove(entity.getEntityId())) {
                ci.cancel();
                return;
            }
            if (RIFTFLUX$TRACKED_NON_PLAYERS.isEmpty()) {
                riftflux$hasTrackedNonPlayers = false;
            }
        }
    }
}
