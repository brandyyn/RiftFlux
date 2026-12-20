package com.voidsrift.riftflux.mixin.late.dummycore;

import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.Collection;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips DummyCore DummyEventHandler.onPlayerTickEnd's O(N^2) nested Collection.toArray()
 * allocations when the player carries no DummyCore IAttributeModifier item and has no active
 * "dam." attribute modifiers.
 */
@Pseudo
@Mixin(targets = "DummyCore.Utils.DummyEventHandler", remap = false)
public abstract class MixinDummyEventHandler_FastPlayerTick {

    @Unique
    private static final Class<?> RIFTFLUX$ATTR_MOD_CLASS = riftflux$resolveAttrModClass();

    @Unique
    private static Class<?> riftflux$resolveAttrModClass() {
        try {
            return Class.forName(
                    "DummyCore.Utils.IAttributeModifier",
                    false,
                    MixinDummyEventHandler_FastPlayerTick.class.getClassLoader()
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "onPlayerTickEnd(Lcpw/mods/fml/common/gameevent/TickEvent$PlayerTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipIdleDummyAttributeScan(TickEvent.PlayerTickEvent event, CallbackInfo ci) {
        if (RIFTFLUX$ATTR_MOD_CLASS == null || event == null || event.player == null) {
            return;
        }
        EntityPlayer player = event.player;
        InventoryPlayer inv = player.inventory;
        if (inv != null) {
            int size = inv.getSizeInventory();
            for (int i = 0; i < size; i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack != null && RIFTFLUX$ATTR_MOD_CLASS.isInstance(stack.getItem())) {
                    return;
                }
            }
        }
        BaseAttributeMap attrMap = player.getAttributeMap();
        if (attrMap != null) {
            Collection<?> allAttrs = attrMap.getAllAttributes();
            if (allAttrs != null) {
                for (Object attrObj : allAttrs) {
                    if (!(attrObj instanceof IAttributeInstance)) {
                        continue;
                    }
                    Collection<?> modifiers = ((IAttributeInstance) attrObj).func_111122_c();
                    if (modifiers == null || modifiers.isEmpty()) {
                        continue;
                    }
                    for (Object modObj : modifiers) {
                        if (modObj instanceof AttributeModifier) {
                            String name = ((AttributeModifier) modObj).getName();
                            if (name != null && name.contains("dam.")) {
                                return;
                            }
                        }
                    }
                }
            }
        }
        ci.cancel();
    }
}
