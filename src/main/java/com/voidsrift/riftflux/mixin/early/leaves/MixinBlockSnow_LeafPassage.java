package com.voidsrift.riftflux.mixin.early.leaves;

import com.voidsrift.riftflux.leaves.LeafPassage;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Snow layers on leaves are passable like the leaves under them, as Tree Climbing's snow patch does. Registered only
 * when the module is enabled.
 */
@Mixin(BlockSnow.class)
public abstract class MixinBlockSnow_LeafPassage extends Block {
    protected MixinBlockSnow_LeafPassage(Material material) {
        super(material);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
            Entity entity) {
        if (LeafPassage.passesSnow(world, x, y, z, entity)) {
            return;
        }
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }
}
