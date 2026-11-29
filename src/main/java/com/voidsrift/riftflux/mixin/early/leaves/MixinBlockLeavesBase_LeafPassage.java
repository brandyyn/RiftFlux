package com.voidsrift.riftflux.mixin.early.leaves;

import com.voidsrift.riftflux.leaves.LeafPassage;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Leaf passage on the leaf block itself, where Tree Climbing adds its leaf collision method. With Tree Climbing
 * installed this replaces its version of the same method. Registered only when the module is enabled.
 */
@Mixin(BlockLeavesBase.class)
public abstract class MixinBlockLeavesBase_LeafPassage extends Block {
    protected MixinBlockLeavesBase_LeafPassage(Material material) {
        super(material);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
            Entity entity) {
        if (LeafPassage.passesLeaf(this, world, x, y, z, entity)) {
            return;
        }
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    /** Called for leaf blocks overlapping an entity, which only happens once it has passed into them. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        super.onEntityCollidedWithBlock(world, x, y, z, entity);
        LeafPassage.onLeafContact(this, world, entity);
    }
}
