package com.voidsrift.riftflux.mixin.late.thaumcraft;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Caches resolved ConfigItems and ConfigBlocks field values in Thaumcraft's ItemApi.getItem and
 * ItemApi.getBlock, eliminating repeated Class.forName and Class.getField reflection on HUD/tick
 * hot paths across Thaumcraft addons (such as ThaumicUtilities' per-frame GuiVisStorage check).
 */
@Pseudo
@Mixin(targets = "thaumcraft.api.ItemApi", remap = false)
public abstract class MixinThaumcraftItemApi_CacheLookup {

    @Unique
    private static final ConcurrentHashMap<String, Object> RIFTFLUX$ITEM_CACHE = new ConcurrentHashMap<String, Object>();

    @Unique
    private static final ConcurrentHashMap<String, Object> RIFTFLUX$BLOCK_CACHE = new ConcurrentHashMap<String, Object>();

    @Unique
    private static volatile Class<?> riftflux$configItemsClass;

    @Unique
    private static volatile Class<?> riftflux$configBlocksClass;

    @Inject(
            method = "getItem(Ljava/lang/String;I)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void riftflux$cachedGetItem(
            String itemString, int meta, CallbackInfoReturnable<ItemStack> cir) {
        if (itemString == null) {
            return;
        }
        Object val = RIFTFLUX$ITEM_CACHE.get(itemString);
        if (val == null) {
            try {
                Class<?> cls = riftflux$configItemsClass;
                if (cls == null) {
                    cls = Class.forName("thaumcraft.common.config.ConfigItems");
                    riftflux$configItemsClass = cls;
                }
                Field f = cls.getField(itemString);
                val = f.get(null);
                if (val instanceof Item || val instanceof ItemStack) {
                    RIFTFLUX$ITEM_CACHE.put(itemString, val);
                } else {
                    return;
                }
            } catch (Throwable ignored) {
                return;
            }
        }
        if (val instanceof Item) {
            cir.setReturnValue(new ItemStack((Item) val, 1, meta));
        } else if (val instanceof ItemStack) {
            cir.setReturnValue((ItemStack) val);
        }
    }

    @Inject(
            method = "getBlock(Ljava/lang/String;I)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void riftflux$cachedGetBlock(
            String itemString, int meta, CallbackInfoReturnable<ItemStack> cir) {
        if (itemString == null) {
            return;
        }
        Object val = RIFTFLUX$BLOCK_CACHE.get(itemString);
        if (val == null) {
            try {
                Class<?> cls = riftflux$configBlocksClass;
                if (cls == null) {
                    cls = Class.forName("thaumcraft.common.config.ConfigBlocks");
                    riftflux$configBlocksClass = cls;
                }
                Field f = cls.getField(itemString);
                val = f.get(null);
                if (val instanceof Block || val instanceof ItemStack) {
                    RIFTFLUX$BLOCK_CACHE.put(itemString, val);
                } else {
                    return;
                }
            } catch (Throwable ignored) {
                return;
            }
        }
        if (val instanceof Block) {
            cir.setReturnValue(new ItemStack((Block) val, 1, meta));
        } else if (val instanceof ItemStack) {
            cir.setReturnValue((ItemStack) val);
        }
    }
}
