package com.voidsrift.riftflux.mixin.early.leaves;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Thin trunks, as in Tree Climbing: players collide with logs 1/32 block in from each side so they sit against the
 * trunk while climbing. Other entities keep the full box. Registered only when TrunkClimbing and ThinTrunks are on.
 */
@Mixin(BlockLog.class)
public abstract class MixinBlockLog_ThinTrunks extends Block {
    private static final double INSET = 0.03125D;

    protected MixinBlockLog_ThinTrunks(Material material) {
        super(material);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
            Entity entity) {
        if (!(entity instanceof EntityPlayer)) {
            super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
            return;
        }
        AxisAlignedBB box = getCollisionBoundingBoxFromPool(world, x, y, z);
        if (box != null) {
            box = box.contract(INSET, 0.0D, INSET);
            if (mask.intersectsWith(box)) {
                list.add(box);
            }
        }
    }
}
