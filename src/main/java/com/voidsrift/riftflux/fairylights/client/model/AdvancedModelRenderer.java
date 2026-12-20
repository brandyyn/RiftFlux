package com.voidsrift.riftflux.fairylights.client.model;

import java.util.List;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.TextureOffset;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

import com.google.common.collect.Lists;
import com.voidsrift.riftflux.fairylights.util.MathUtils;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class AdvancedModelRenderer extends ModelRenderer {
	protected int textureOffsetX;

	protected int textureOffsetY;

	public boolean compiled;

	protected int displayList;

	private boolean glowCompiled;

	private int glowDisplayList;

	protected ModelBase modelBase;

	public float scaleX;

	public float scaleY;

	public float scaleZ;

	public float aftMoveX;

	public float aftMoveY;

	public float aftMoveZ;

	public RotationOrder rotationOrder;

	public float secondaryRotateAngleX;

	public float secondaryRotateAngleY;

	public float secondaryRotateAngleZ;

	protected RotationOrder secondaryRotationOrder;

	public boolean isGlowing = false;

	public boolean shouldntGlow;

	public boolean isMeteorLightGlow;

	public List<AdvancedModelRenderer> childModels;

	public AdvancedModelRenderer(ModelBase modelBase) {
		this(modelBase, (String) null);
	}

	public AdvancedModelRenderer(ModelBase modelBase, int textureOffsetX, int textureOffsetY) {
		this(modelBase);
		setTextureOffset(textureOffsetX, textureOffsetY);
	}

	public AdvancedModelRenderer(ModelBase modelBase, String name) {
		super(modelBase, name);
		this.modelBase = modelBase;
		setTextureSize(modelBase.textureWidth, modelBase.textureHeight);
		scaleX = scaleY = scaleZ = 1;
		rotationOrder = RotationOrder.ZYX;
		secondaryRotationOrder = RotationOrder.ZYX;
	}

	public void addChild(AdvancedModelRenderer modelRenderer) {
		if (childModels == null) {
			childModels = Lists.newArrayList();
		}
		childModels.add(modelRenderer);
	}

	@Override
	public AdvancedModelRenderer addBox(float posX, float posY, float posZ, int width, int height, int depth) {
		cubeList.add(new ModelBox(this, textureOffsetX, textureOffsetY, posX, posY, posZ, width, height, depth, 0));
		return this;
	}

	@Override
	public void addBox(float posX, float posY, float posZ, int width, int height, int depth, float scale) {
		cubeList.add(new ModelBox(this, textureOffsetX, textureOffsetY, posX, posY, posZ, width, height, depth, scale));
	}

	@Override
	public AdvancedModelRenderer addBox(String name, float posX, float posY, float posZ, int width, int height, int depth) {
		name = boxName + "." + name;
		TextureOffset textureoffset = modelBase.getTextureOffset(name);
		setTextureOffset(textureoffset.textureOffsetX, textureoffset.textureOffsetY);
		cubeList.add(new ModelBox(this, textureOffsetX, textureOffsetY, posX, posY, posZ, width, height, depth, 0.0F).func_78244_a(name));
		return this;
	}

	public AdvancedModelRenderer add3DTexture(float posX, float posY, float posZ, int width, int height) {
		cubeList.add(new Model3DTexture(this, textureOffsetX, textureOffsetY, width, height));
		return this;
	}

	public void addMeteorLightBox(float posX, float posY, float posZ, int width, int height, int depth, int type) {
		cubeList.add(new ModelMeteorLightBox(this, textureOffsetX, textureOffsetY, posX, posY, posZ, width, height, depth, type));
	}

	@SideOnly(Side.CLIENT)
	protected void compileDisplayList(float scale) {
		displayList = GLAllocation.generateDisplayLists(1);
		GL11.glNewList(displayList, GL11.GL_COMPILE);
		for (int i = 0; i < cubeList.size(); i++) {
			((ModelBox) cubeList.get(i)).render(Tessellator.instance, scale);
		}
		GL11.glEndList();
		compiled = true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void postRender(float scale) {
		if (!isHidden) {
			if (showModel) {
				if (!compiled) {
					compileDisplayList(scale);
				}
				GL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
				rotationOrder.rotate(rotateAngleX * MathUtils.RAD_TO_DEG, rotateAngleY * MathUtils.RAD_TO_DEG, rotateAngleZ * MathUtils.RAD_TO_DEG);
				secondaryRotationOrder.rotate(secondaryRotateAngleX * MathUtils.RAD_TO_DEG, secondaryRotateAngleY * MathUtils.RAD_TO_DEG, secondaryRotateAngleZ * MathUtils.RAD_TO_DEG);
				GL11.glTranslatef(aftMoveX, aftMoveY, aftMoveZ);
				GL11.glScalef(scaleX, scaleY, scaleZ);
			}
		}
	}

	@SideOnly(Side.CLIENT)
	private void compileGlowDisplayList(float scale) {
		glowDisplayList = GLAllocation.generateDisplayLists(1);
		GL11.glNewList(glowDisplayList, GL11.GL_COMPILE);
		List<ModelBox> boxModels = cubeList;
		float expand = 0.45F;
		for (int b = 0; b < boxModels.size(); b++) {
			ModelBox box = boxModels.get(b);
			float width = box.posX2 - box.posX1;
			float height = box.posY2 - box.posY1;
			float depth = box.posZ2 - box.posZ1;
			float newWidth = width + 2F * expand;
			float newHeight = height + (isMeteorLightGlow ? 0F : 2F * expand);
			float newDepth = depth + 2F * expand;
			float sx = newWidth / width;
			float sy = newHeight / height;
			float sz = newDepth / depth;
			GL11.glPushMatrix();
			GL11.glTranslatef(
					(box.posX1 - expand - sx * box.posX1) / 16F,
					(box.posY1 - (isMeteorLightGlow ? 0F : expand) - sy * box.posY1) / 16F,
					(box.posZ1 - expand - sz * box.posZ1) / 16F);
			GL11.glScalef(sx, sy, sz);
			box.render(Tessellator.instance, scale);
			GL11.glPopMatrix();
		}
		GL11.glEndList();
		glowCompiled = true;
	}

	private void baseRender(float scale) {
		if (isGlowing && shouldntGlow) {
			return;
		}
		if (isGlowing) {
			if (!glowCompiled) {
				compileGlowDisplayList(scale);
			}
			GL11.glCallList(glowDisplayList);
		} else {
			GL11.glCallList(displayList);
		}
		if (childModels != null) {
			for (int i = 0; i < childModels.size(); i++) {
				AdvancedModelRenderer modelRenderer = childModels.get(i);
				modelRenderer.isGlowing = isGlowing;
				modelRenderer.render(scale);
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void render(float scale) {
		if (!isHidden) {
			if (showModel) {
				if (!compiled) {
					compileDisplayList(scale);
				}
				GL11.glTranslatef(offsetX, offsetY, offsetZ);
				int i;
				if (rotateAngleX == 0 && rotateAngleY == 0 && rotateAngleZ == 0) {
					if (rotationPointX == 0 && rotationPointY == 0 && rotationPointZ == 0) {
						if (scaleX == 1 && scaleY == 1 && scaleZ == 1) {
							GL11.glPushMatrix();
							secondaryRotationOrder.rotate(secondaryRotateAngleX * MathUtils.RAD_TO_DEG, secondaryRotateAngleY * MathUtils.RAD_TO_DEG, secondaryRotateAngleZ * MathUtils.RAD_TO_DEG);
							GL11.glTranslatef(aftMoveX, aftMoveY, aftMoveZ);
							baseRender(scale);
							GL11.glPopMatrix();
						} else {
							GL11.glPushMatrix();
							secondaryRotationOrder.rotate(secondaryRotateAngleX * MathUtils.RAD_TO_DEG, secondaryRotateAngleY * MathUtils.RAD_TO_DEG, secondaryRotateAngleZ * MathUtils.RAD_TO_DEG);
							GL11.glTranslatef(aftMoveX, aftMoveY, aftMoveZ);
							GL11.glScalef(scaleX, scaleY, scaleZ);
							baseRender(scale);
							GL11.glPopMatrix();
						}
					} else {
						GL11.glPushMatrix();
						GL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
						secondaryRotationOrder.rotate(secondaryRotateAngleX * MathUtils.RAD_TO_DEG, secondaryRotateAngleY * MathUtils.RAD_TO_DEG, secondaryRotateAngleZ * MathUtils.RAD_TO_DEG);
						GL11.glTranslatef(aftMoveX, aftMoveY, aftMoveZ);
						GL11.glScalef(scaleX, scaleY, scaleZ);
						baseRender(scale);
						GL11.glPopMatrix();
					}
				} else {
					GL11.glPushMatrix();
					GL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
					rotationOrder.rotate(rotateAngleX * MathUtils.RAD_TO_DEG, rotateAngleY * MathUtils.RAD_TO_DEG, rotateAngleZ * MathUtils.RAD_TO_DEG);
					secondaryRotationOrder.rotate(secondaryRotateAngleX * MathUtils.RAD_TO_DEG, secondaryRotateAngleY * MathUtils.RAD_TO_DEG, secondaryRotateAngleZ * MathUtils.RAD_TO_DEG);
					GL11.glTranslatef(aftMoveX, aftMoveY, aftMoveZ);
					GL11.glScalef(scaleX, scaleY, scaleZ);
					baseRender(scale);
					GL11.glPopMatrix();
				}
				GL11.glTranslatef(-offsetX, -offsetY, -offsetZ);
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void renderWithRotation(float scale) {
		if (!isHidden) {
			if (showModel) {
				if (!compiled) {
					compileDisplayList(scale);
				}
				GL11.glPushMatrix();
				GL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
				rotationOrder.rotate(rotateAngleX * MathUtils.RAD_TO_DEG, rotateAngleY * MathUtils.RAD_TO_DEG, rotateAngleZ * MathUtils.RAD_TO_DEG);
				GL11.glScalef(scaleX, scaleY, scaleZ);
				baseRender(scale);
				GL11.glPopMatrix();
			}
		}
	}

	@Override
	public void setRotationPoint(float rotationPointX, float rotationPointY, float rotationPointZ) {
		this.rotationPointX = rotationPointX;
		this.rotationPointY = rotationPointY;
		this.rotationPointZ = rotationPointZ;
	}

	public void setRotationAngles(float rotateAngleX, float rotateAngleY, float rotateAngleZ) {
		this.rotateAngleX = rotateAngleX;
		this.rotateAngleY = rotateAngleY;
		this.rotateAngleZ = rotateAngleZ;
	}

	@Override
	public AdvancedModelRenderer setTextureOffset(int textureOffsetX, int textureOffsetY) {
		this.textureOffsetX = textureOffsetX;
		this.textureOffsetY = textureOffsetY;
		return this;
	}

	@Override
	public AdvancedModelRenderer setTextureSize(int textureWidth, int textureHeight) {
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		return this;
	}

	public void setRotationOrder(RotationOrder rotationOrder) {
		this.rotationOrder = rotationOrder;
	}

	public RotationOrder getRotationOrder() {
		return rotationOrder;
	}
}
