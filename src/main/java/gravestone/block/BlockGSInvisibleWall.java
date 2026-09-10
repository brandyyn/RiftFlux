package gravestone.block;

import gravestone.core.GSBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockGSInvisibleWall extends Block {
   public BlockGSInvisibleWall() {
      // Helper blocks are only a server/client interaction target for the
      // multi-block render. Air material prevents suffocation, pathing, and
      // other solid-block behavior even when another system queries the block
      // directly instead of using World#getCollidingBoundingBoxes.
      super(Material.air);
      this.setBlockName("GSInvisibleWall");
      this.setResistance(100500.0F);
      this.setStepSound(Block.soundTypeStone);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
   }

   public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
      // These blocks only extend a memorial's interaction/selection volume. The
      // old full cube made the entire memorial footprint physically solid and
      // trapped players outside an invisible square.
      return null;
   }

   public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end) {
      // Give the helper block a real raytrace volume, then redirect the hit to
      // the memorial that owns this generated helper block.
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      MovingObjectPosition wallHit = super.collisionRayTrace(world, x, y, z, start, end);
      if (wallHit == null) {
         return null;
      }

      int ownerX = 0;
      int ownerY = 0;
      int ownerZ = 0;
      double nearest = Double.MAX_VALUE;
      for (int dx = -1; dx <= 1; ++dx) {
         for (int dy = 0; dy <= 4; ++dy) {
            for (int dz = -1; dz <= 1; ++dz) {
               int candidateX = x + dx;
               int candidateY = y - dy;
               int candidateZ = z + dz;
               Block ownerBlock = world.getBlock(candidateX, candidateY, candidateZ);
               if (ownerBlock != GSBlock.memorial && ownerBlock != GSBlock.graveStone) {
                  continue;
               }

               double distance = dx * dx + dy * dy + dz * dz;
               if (distance < nearest) {
                  nearest = distance;
                  ownerX = candidateX;
                  ownerY = candidateY;
                  ownerZ = candidateZ;
               }
            }
         }
      }

      return nearest == Double.MAX_VALUE
              ? null
              : new MovingObjectPosition(ownerX, ownerY, ownerZ, wallHit.sideHit, wallHit.hitVec);
   }

   public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      // Interaction helpers are deliberately invisible. Leaving the Block
      // default here makes RenderBlocks draw an untextured purple cube.
      return false;
   }

   public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
      return false;
   }

   public float getExplosionResistance(Entity entity) {
      return 1.8E7F;
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return false;
   }

   public int getRenderType() {
      return -1;
   }
}
