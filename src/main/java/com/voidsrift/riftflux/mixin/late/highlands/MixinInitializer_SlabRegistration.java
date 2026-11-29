package com.voidsrift.riftflux.mixin.late.highlands;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "highlands.Initializer", remap = false)
public abstract class MixinInitializer_SlabRegistration {
    @Unique private static Block riftflux$doubleSlab;
    @Unique private static Class<? extends ItemBlock> riftflux$doubleSlabItem;

    @WrapOperation(method = "constructBlocks", at = @At(value = "INVOKE",
            target = "Lcpw/mods/fml/common/registry/GameRegistry;registerBlock(Lnet/minecraft/block/Block;Ljava/lang/Class;Ljava/lang/String;)Lnet/minecraft/block/Block;"),
            require = 1)
    private static Block riftflux$registerSlabsAfterConstruction(Block block, Class<? extends ItemBlock> item,
            String name, Operation<Block> original) {
        if ("hl_woodDoubleSlab".equals(name)) {
            // The next registration creates the half slab first. Preserve registry
            // order while allowing both ItemSlab constructor references to resolve.
            riftflux$doubleSlab = block;
            riftflux$doubleSlabItem = item;
            return block;
        }
        if ("hl_woodSlab".equals(name) && riftflux$doubleSlab != null) {
            Block doubleSlab = riftflux$doubleSlab;
            Class<? extends ItemBlock> doubleItem = riftflux$doubleSlabItem;
            riftflux$doubleSlab = null;
            riftflux$doubleSlabItem = null;
            original.call(doubleSlab, doubleItem, "hl_woodDoubleSlab");
        }
        return original.call(block, item, name);
    }
}
