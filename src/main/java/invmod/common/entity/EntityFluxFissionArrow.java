package invmod.common.entity;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityFluxFissionArrow extends EntityArrow implements IEntityAdditionalSpawnData {
	public static final byte EFFECT_NONE = 0;
	public static final byte EFFECT_BLAZING = 1;
	public static final byte EFFECT_ENDER = 2;
	public static final byte EFFECT_FROSTBITE = 3;
	public static final byte EFFECT_CRYSTAL = 4;

	private byte bowEffect;

	public EntityFluxFissionArrow(World world) {
		super(world);
	}

	public EntityFluxFissionArrow(World world, EntityLivingBase shooter, float velocity, byte bowEffect) {
		super(world, shooter, velocity);
		this.bowEffect = bowEffect;
		if (bowEffect == EFFECT_BLAZING) {
			setFire(100);
		}
	}

	public byte getBowEffect() {
		return this.bowEffect;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!this.worldObj.isRemote
				|| this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ < 0.001D) {
			return;
		}

		String particle = null;
		switch (this.bowEffect) {
		case EFFECT_BLAZING:
			particle = "flame";
			break;
		case EFFECT_ENDER:
			particle = "portal";
			break;
		case EFFECT_FROSTBITE:
			particle = "snowballpoof";
			break;
		case EFFECT_CRYSTAL:
			particle = "magicCrit";
			break;
		default:
			break;
		}
		if (particle != null) {
			this.worldObj.spawnParticle(
					particle,
					this.posX - this.motionX * 0.25D,
					this.posY - this.motionY * 0.25D,
					this.posZ - this.motionZ * 0.25D,
					-this.motionX * 0.05D,
					-this.motionY * 0.05D,
					-this.motionZ * 0.05D
			);
		}
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound tag) {
		super.writeEntityToNBT(tag);
		tag.setByte("FluxFissionEffect", this.bowEffect);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound tag) {
		super.readEntityFromNBT(tag);
		this.bowEffect = tag.getByte("FluxFissionEffect");
	}

	@Override
	public void writeSpawnData(ByteBuf buffer) {
		buffer.writeByte(this.bowEffect);
		buffer.writeInt(this.shootingEntity == null ? -1 : this.shootingEntity.getEntityId());
	}

	@Override
	public void readSpawnData(ByteBuf buffer) {
		this.bowEffect = buffer.readByte();
		Entity shooter = this.worldObj.getEntityByID(buffer.readInt());
		if (shooter instanceof EntityLivingBase) {
			this.shootingEntity = shooter;
		}
	}
}
