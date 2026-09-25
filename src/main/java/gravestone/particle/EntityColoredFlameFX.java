package gravestone.particle;

import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class EntityColoredFlameFX extends EntityFlameFX {
   public EntityColoredFlameFX(World world, double x, double y, double z,
         double motionX, double motionY, double motionZ, int color) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleRed = (float)(color >> 16 & 0xFF) / 255.0F;
      this.particleGreen = (float)(color >> 8 & 0xFF) / 255.0F;
      this.particleBlue = (float)(color & 0xFF) / 255.0F;
      IIcon icon = CandleParticleIcons.hueFlame;
      if (icon != null) {
         this.particleIcon = icon;
      }
   }

   public int getFXLayer() {
      return this.particleIcon == null ? 0 : 1;
   }
}
