package com.voidsrift.riftflux.mixin.late.opencomputers;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import java.lang.reflect.Method;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eliminates OpenComputers HoverBootsHandler$.onLivingUpdate's per-tick Scala StringBuilder,
 * Range$Inclusive, IndexedSeq, closure, and getEntityData() allocations for players who neither
 * wear HoverBoots nor have the oc:hasHoverBoots flag set.
 */
@Pseudo
@Mixin(targets = "li.cil.oc.common.event.HoverBootsHandler$", remap = false)
public abstract class MixinOCHoverBootsHandler_FastPlayerTick {

    @Unique
    private static final Class<?> RIFTFLUX$HOVER_BOOTS_CLASS = riftflux$resolveHoverBootsClass();

    @Unique
    private static final String RIFTFLUX$HAS_HOVER_BOOTS_KEY = riftflux$resolveHasHoverBootsKey();

    @Unique
    private static Class<?> riftflux$resolveHoverBootsClass() {
        try {
            return Class.forName("li.cil.oc.common.item.HoverBoots");
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Unique
    private static String riftflux$resolveHasHoverBootsKey() {
        try {
            Class<?> settingsCls = Class.forName("li.cil.oc.Settings$");
            Object module = settingsCls.getField("MODULE$").get(null);
            Method namespace = settingsCls.getMethod("namespace");
            Object ns = namespace.invoke(module);
            if (ns instanceof String) {
                return ((String) ns) + "hasHoverBoots";
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Inject(
            method = "onLivingUpdate(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$fastOnLivingUpdate(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        if (event == null) {
            return;
        }
        Entity entity = event.entity;
        if (!(entity instanceof EntityPlayer) || entity instanceof FakePlayer) {
            ci.cancel();
            return;
        }
        Class<?> bootsCls = RIFTFLUX$HOVER_BOOTS_CLASS;
        String nbtKey = RIFTFLUX$HAS_HOVER_BOOTS_KEY;
        if (bootsCls == null || nbtKey == null) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        NBTTagCompound custom = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (custom != null && custom.getBoolean(nbtKey)) {
            return;
        }
        if (player.inventory != null && player.inventory.armorInventory != null) {
            ItemStack[] armor = player.inventory.armorInventory;
            for (int i = 0; i < armor.length; i++) {
                ItemStack stack = armor[i];
                if (stack != null && bootsCls.isInstance(stack.getItem())) {
                    return;
                }
            }
        }
        ci.cancel();
    }
}
