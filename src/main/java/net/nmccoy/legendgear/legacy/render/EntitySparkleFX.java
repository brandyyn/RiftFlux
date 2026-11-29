package net.nmccoy.legendgear.legacy.render;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySparkleFX extends EntityFX {

	double hue;
	float baseScale;
	
	
	public EntitySparkleFX(World par1World, double par2, double par4,
			double par6, double par8, double par10, double par12, float scale)
	{
		this(par1World, par2, par4, par6, par8, par10, par12);
		baseScale = scale;
	}
	
	public EntitySparkleFX(World par1World, double par2, double par4,
			double par6, double par8, double par10, double par12) {
		super(par1World, par2, par4, par6, par8, par10, par12);
		// TODO Auto-generated constructor stub
		this.motionX = par8;
        this.motionY = par10;
        this.motionZ = par12;
        this.posX = par2;
        this.posY = par4;
        this.posZ = par6;
        this.setParticleTextureIndex(72/8*16+5);
        this.noClip = true;
        this.particleMaxAge = 6;
        this.particleAge = 0;
        this.hue = Math.random()*Math.PI*2;
        this.particleScale = 1.5F;
	}
	public float getBrightness(float par1)
    {
		return 1.0F;
    }
	
	@Override
	public void renderParticle(Tessellator par1Tessellator, float par2,
			float par3, float par4, float par5, float par6, float par7) {
		// TODO Auto-generated method stub
		super.renderParticle(par1Tessellator, par2, par3, par4, par5, par6, par7);
		
	}
	
	public void onUpdate()
    {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (this.particleAge++ >= this.particleMaxAge)
        {
            this.setDead();
        }

        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        
        this.hue += 0.3;
        float r = (float)Math.sin(hue)/2 + 0.5f;
        float g = (float)Math.sin(hue+Math.PI*2/3)/2 + 0.5f;
        float b = (float)Math.sin(hue-Math.PI*2/3)/2 + 0.5f;
        float freshness = 1 - this.particleAge *1.0F/this.particleMaxAge;
        this.particleAlpha = 1;//freshness;
        if (this.tintRgb >= 0) {
            // Glint Rune tint: fade from white toward the rune colour as the sparkle ages.
            float tint = 1 - freshness * 0.5F;
            this.particleRed = 1 - tint + tint * ((this.tintRgb >> 16 & 255) / 255.0F);
            this.particleGreen = 1 - tint + tint * ((this.tintRgb >> 8 & 255) / 255.0F);
            this.particleBlue = 1 - tint + tint * ((this.tintRgb & 255) / 255.0F);
        } else {
            this.particleRed = 1;
            this.particleGreen = 1;
            this.particleBlue = freshness;
        }
        
        this.particleScale = freshness * baseScale;
    }
    private int tintRgb = -1;

    /** Sets a Glint Rune RGB tint, or -1 for the default white-yellow sparkle. */
    public void setTint(int rgb) {
        this.tintRgb = rgb;
    }

	public int getBrightnessForRender(float par1)
    {
		return 240;    
	}
}


