package com.voidsrift.riftflux.mixin.late.witchery;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Avoids allocating a new EntitySizeInfo (ExtendedPlayer HashMap lookup + getEntityData()) on
 * every DrawBlockHighlightEvent frame when the player is neither affected by Witchery's Resizing
 * potion nor transformed into a non-default creature size, while preserving BlockBeartrap hiding.
 */
@Pseudo
@Mixin(targets = "com.emoniph.witchery.brewing.potions.WitcheryPotions$ClientEventHooks", remap = false)
public abstract class MixinWitcheryDrawBlockHighlight_FastDefaultSize {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_POTIONS = riftflux$resolvePotionsGetter();

    @Unique
    private static final MethodHandle RIFTFLUX$GET_RESIZING = riftflux$resolveResizingGetter();

    @Unique
    private static final MethodHandle RIFTFLUX$GET_EXTENDED_PLAYER = riftflux$resolveExtendedPlayer();

    @Unique
    private static final MethodHandle RIFTFLUX$GET_CREATURE_TYPE = riftflux$resolveCreatureType();

    @Unique
    private static final MethodHandle RIFTFLUX$CHECK_HIDDEN_TRAP = riftflux$resolveCheckHiddenTrap();

    @Unique
    private static WeakReference<EntityPlayer> riftflux$cachedPlayer = new WeakReference<EntityPlayer>(null);

    @Unique
    private static Object riftflux$cachedExtPlayer;

    @Unique
    private static MethodHandle riftflux$resolvePotionsGetter() {
        try {
            Class<?> witchery = Class.forName("com.emoniph.witchery.Witchery");
            Field potionsField = witchery.getField("Potions");
            return MethodHandles.publicLookup().unreflectGetter(potionsField)
                    .asType(MethodType.methodType(Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveResizingGetter() {
        try {
            Class<?> potionsCls = Class.forName("com.emoniph.witchery.brewing.potions.WitcheryPotions");
            Field f = potionsCls.getField("RESIZING");
            return MethodHandles.publicLookup().unreflectGetter(f)
                    .asType(MethodType.methodType(Potion.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveExtendedPlayer() {
        try {
            Class<?> ext = Class.forName("com.emoniph.witchery.common.ExtendedPlayer");
            return MethodHandles.publicLookup()
                    .findStatic(ext, "get", MethodType.methodType(ext, EntityPlayer.class))
                    .asType(MethodType.methodType(Object.class, EntityPlayer.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveCreatureType() {
        try {
            Class<?> ext = Class.forName("com.emoniph.witchery.common.ExtendedPlayer");
            Class<?> tc = Class.forName("com.emoniph.witchery.util.TransformCreature");
            return MethodHandles.publicLookup()
                    .findVirtual(ext, "getCreatureType", MethodType.methodType(tc))
                    .asType(MethodType.methodType(Enum.class, Object.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Unique
    private static MethodHandle riftflux$resolveCheckHiddenTrap() {
        try {
            Class<?> trap = Class.forName("com.emoniph.witchery.blocks.BlockBeartrap");
            return MethodHandles.publicLookup()
                    .findStatic(trap, "checkForHiddenTrap",
                            MethodType.methodType(boolean.class, EntityPlayer.class, MovingObjectPosition.class));
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(
            method = "onDrawBlockHighlight(Lnet/minecraftforge/client/event/DrawBlockHighlightEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$skipDefaultPlayerSizeHighlight(DrawBlockHighlightEvent event, CallbackInfo ci) {
        if (event == null || event.isCanceled() || event.player == null) {
            ci.cancel();
            return;
        }
        if (RIFTFLUX$GET_POTIONS == null || RIFTFLUX$GET_RESIZING == null
                || RIFTFLUX$GET_EXTENDED_PLAYER == null
                || RIFTFLUX$GET_CREATURE_TYPE == null
                || RIFTFLUX$CHECK_HIDDEN_TRAP == null) {
            return;
        }
        try {
            EntityPlayer player = event.player;
            Object potions = RIFTFLUX$GET_POTIONS.invokeExact();
            if (potions == null) {
                return;
            }
            Potion resizing = (Potion) RIFTFLUX$GET_RESIZING.invokeExact(potions);
            if (resizing != null && player.isPotionActive(resizing)) {
                return;
            }
            Object ext = (riftflux$cachedPlayer.get() == player) ? riftflux$cachedExtPlayer : null;
            if (ext == null) {
                ext = RIFTFLUX$GET_EXTENDED_PLAYER.invokeExact(player);
                riftflux$cachedPlayer = new WeakReference<EntityPlayer>(player);
                riftflux$cachedExtPlayer = ext;
            }
            if (ext == null) {
                return;
            }
            Enum<?> creature = (Enum<?>) RIFTFLUX$GET_CREATURE_TYPE.invokeExact(ext);
            // TransformCreature.NONE (0) and WOLFMAN (1) both set EntitySizeInfo.isDefault = true.
            if (creature != null && creature.ordinal() <= 1) {
                if ((boolean) RIFTFLUX$CHECK_HIDDEN_TRAP.invokeExact(player, event.target)) {
                    event.setCanceled(true);
                }
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }
}
