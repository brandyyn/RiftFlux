package com.voidsrift.riftflux.riftexplorer;

import com.voidsrift.riftflux.compat.BattlegearCompat;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryArrowEvents;
import mods.battlegear2.api.quiver.IArrowFireHandler;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import zairus.worldexplorer.archery.entity.EntitySpecialArrow;
import zairus.worldexplorer.archery.items.SpecialArrow;
import zairus.worldexplorer.archery.items.WEArcheryItems;

/** Registers Rift Explorer's subtype arrows with Battlegear's regular-bow path. */
public final class RiftExplorerArrowCompat {
    private static boolean registered;

    private RiftExplorerArrowCompat() {
    }

    public static void register() {
        if (registered
                || !BattlegearCompat.isAvailable()
                || WEArcheryItems.specialarrow == null) {
            return;
        }

        registered = true;
        // Register the item rather than one stack per subtype.  All subtypes
        // share EntitySpecialArrow; per-subtype registration would overwrite
        // Battlegear's reverse class-to-stack entry on every iteration.
        QuiverArrowRegistry.addArrowToRegistry(WEArcheryItems.specialarrow, EntitySpecialArrow.class);
        BattlegearInventoryArrowEvents.registerBattlegearArrowTypes();
        QuiverArrowRegistry.addArrowFireHandler(new SpecialArrowFireHandler());
    }


    public static boolean isUsable(ItemStack stack) {
        return isRiftExplorerArrow(stack)
                && SpecialArrow.isArrowTypeEnabled(stack.getItemDamage());
    }

    public static boolean isRiftExplorerArrow(ItemStack stack) {
        return stack != null
                && (stack.getItem() instanceof SpecialArrow
                || (WEArcheryItems.specialarrow != null
                && stack.getItem() == WEArcheryItems.specialarrow));
    }

    /**
     * Creates a Rift Explorer projectile without relying on Battlegear's
     * legacy reflection constructor. Returns null for non-Rift stacks or
     * disabled arrow subtypes so callers can continue trying other handlers.
     */
    public static EntityArrow createArrow(ItemStack stack, World world, EntityPlayer player, float charge) {
        return isUsable(stack) ? new EntitySpecialArrow(world, player, charge, stack) : null;
    }

    private static final class SpecialArrowFireHandler implements IArrowFireHandler {
        @Override
        public boolean canFireArrow(ItemStack stack, World world, EntityPlayer player, float charge) {
            return isUsable(stack);
        }

        @Override
        public EntityArrow getFiredArrow(
                ItemStack stack,
                World world,
                EntityPlayer player,
                float charge
        ) {
            return isUsable(stack)
                    ? new EntitySpecialArrow(world, player, charge, stack)
                    : null;
        }
    }
}
