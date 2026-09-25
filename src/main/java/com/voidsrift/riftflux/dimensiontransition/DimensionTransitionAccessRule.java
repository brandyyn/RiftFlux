package com.voidsrift.riftflux.dimensiontransition;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

final class DimensionTransitionAccessRule {
    enum RequirementMode {
        INVENTORY,
        ACQUIRED_ONCE
    }

    final RequirementMode requirementMode;
    final int sourceDimension;
    final String configuredItemId;
    final int metadata;
    final String unlockKey;
    final DimensionTransitionRoute fallbackRoute;
    private final String modId;
    private final String itemName;
    private Item resolvedItem;
    private boolean runtimeResolutionAttempted;

    DimensionTransitionAccessRule(
            RequirementMode requirementMode,
            int sourceDimension,
            String modId,
            String itemName,
            int metadata,
            DimensionTransitionRoute fallbackRoute
    ) {
        this.requirementMode = requirementMode;
        this.sourceDimension = sourceDimension;
        this.modId = modId;
        this.itemName = itemName;
        this.configuredItemId = modId + ":" + itemName + (metadata < 0 ? "" : "@" + metadata);
        this.metadata = metadata;
        this.unlockKey = sourceDimension + "|" + this.configuredItemId;
        this.fallbackRoute = fallbackRoute;
        // Do not touch GameRegistry while Forge is still loading config. Some
        // early mixins target GameRegistry and require it to remain unloaded
        // until the normal startup phase has completed.
        this.resolvedItem = null;
        this.runtimeResolutionAttempted = false;
    }

    boolean matches(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        Item item = resolvedItem;
        if (item == null && !runtimeResolutionAttempted) {
            item = GameRegistry.findItem(modId, itemName);
            resolvedItem = item;
            runtimeResolutionAttempted = true;
        }
        return stack.getItem() == item && (metadata < 0 || stack.getItemDamage() == metadata);
    }
}
