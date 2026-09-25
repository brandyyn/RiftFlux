package invmod.common.entity;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.palaria.PalariaMobDrops;
import com.voidsrift.riftflux.terramine.DemonEyeFlightOrientation;
import invmod.common.mod_Invasion;
import invmod.common.nexus.INexusAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityIMDemonEye extends EntityIMLiving {
	private static final double PLAYER_TARGET_RANGE = 32.0D;
	private static final float FLIGHT_SPEED = 0.52F;
	private int targetModeTicks;
	private boolean targetingPlayer;

	public EntityIMDemonEye(World world) {
		this(world, null);
	}

	public EntityIMDemonEye(World world, INexusAccess nexus) {
		super(world, nexus);
		setName("Demon Eye");
		setSize(0.75F, 0.75F);
		setBaseMoveSpeedStat(FLIGHT_SPEED);
		this.attackStrength = 3;
		setMaxHealthAndHealth(getConfiguredHealth());
		this.experienceValue = 8;
		this.isImmuneToFire = false;
		this.targetModeTicks = 0;
		this.targetingPlayer = false;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		DemonEyeFlightOrientation.update(this);
	}

	@Override
	protected void updateAITasks() {
		super.updateAITasks();
		if (this.worldObj.isRemote) {
			return;
		}

		EntityPlayer player = this.worldObj.getClosestVulnerablePlayerToEntity(this, PLAYER_TARGET_RANGE);
		if (--this.targetModeTicks <= 0) {
			this.targetingPlayer = player != null && this.rand.nextInt(3) == 0;
			this.targetModeTicks = 60 + this.rand.nextInt(61);
		}

		if (this.targetingPlayer && player != null && !player.isDead && player.getHealth() > 0.0F) {
			flyToward(player.posX, player.posY + player.height * 0.5D, player.posZ);
			attackPlayerOnContact(player);
		} else if (hasValidNexus()) {
			this.targetingPlayer = false;
			double dx = this.targetNexus.getXCoord() + 0.5D - this.posX;
			double dz = this.targetNexus.getZCoord() + 0.5D - this.posZ;
			double horizontalDistanceSq = dx * dx + dz * dz;
			double targetY = this.targetNexus.getYCoord() + (horizontalDistanceSq > 36.0D ? 5.5D : 0.5D);
			flyToward(this.targetNexus.getXCoord() + 0.5D, targetY, this.targetNexus.getZCoord() + 0.5D);
			explodeOnNexusContact();
		} else if (player != null) {
			flyToward(player.posX, player.posY + player.height * 0.5D, player.posZ);
			attackPlayerOnContact(player);
		}
	}

	private boolean hasValidNexus() {
		return this.targetNexus != null
				&& this.worldObj.getBlock(
						this.targetNexus.getXCoord(),
						this.targetNexus.getYCoord(),
						this.targetNexus.getZCoord()) == mod_Invasion.blockNexus;
	}

	private void flyToward(double targetX, double targetY, double targetZ) {
		double dx = targetX - this.posX;
		double dy = targetY - this.posY;
		double dz = targetZ - this.posZ;
		double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (distance < 0.001D) {
			return;
		}

		double desiredX = dx / distance * FLIGHT_SPEED;
		double desiredY = dy / distance * FLIGHT_SPEED;
		double desiredZ = dz / distance * FLIGHT_SPEED;
		this.motionX += (desiredX - this.motionX) * 0.18D;
		this.motionY += (desiredY - this.motionY) * 0.18D;
		this.motionZ += (desiredZ - this.motionZ) * 0.18D;
		if (this.isCollidedHorizontally) {
			this.motionY += 0.16D;
		}

		float yaw = (float) (Math.atan2(this.motionZ, this.motionX) * 180.0D / Math.PI) - 90.0F;
		this.rotationYaw += MathHelper.wrapAngleTo180_float(yaw - this.rotationYaw) * 0.35F;
		this.renderYawOffset = this.rotationYaw;
		double horizontalSpeed = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
		this.rotationPitch = (float) -(Math.atan2(this.motionY, horizontalSpeed) * 180.0D / Math.PI);
	}

	private void attackPlayerOnContact(EntityPlayer player) {
		if (this.attackTime <= 0 && this.boundingBox.expand(0.3D, 0.3D, 0.3D).intersectsWith(player.boundingBox)) {
			attackEntityAsMob(player);
			this.attackTime = 20;
			this.targetingPlayer = false;
			this.targetModeTicks = 30;
			this.motionX *= -0.65D;
			this.motionY = Math.max(0.2D, -this.motionY * 0.65D);
			this.motionZ *= -0.65D;
		}
	}

	protected void explodeOnNexusContact() {
		AxisAlignedBB nexusBounds = AxisAlignedBB.getBoundingBox(
				this.targetNexus.getXCoord(),
				this.targetNexus.getYCoord(),
				this.targetNexus.getZCoord(),
				this.targetNexus.getXCoord() + 1.0D,
				this.targetNexus.getYCoord() + 1.0D,
				this.targetNexus.getZCoord() + 1.0D
		);
		if (!this.boundingBox.expand(0.25D, 0.25D, 0.25D).intersectsWith(nexusBounds)) {
			return;
		}

		int nexusDamage = Math.max(0, getConfiguredNexusDamage());
		if (nexusDamage > 0) {
			this.targetNexus.attackNexus(nexusDamage);
		}
		this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 1.25F, false, false);
		if (!this.isDead) {
			attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
			if (this.getHealth() > 0.0F) {
				setHealth(0.0F);
			}
		}
	}

	protected float getConfiguredHealth() {
		return Math.max(1.0F, ModConfig.invasionDemonEyeT1Health);
	}

	protected int getConfiguredNexusDamage() {
		return ModConfig.invasionDemonEyeNexusDamage;
	}

	protected String[] getConfiguredDropEntries() {
		return ModConfig.invasionDemonEyeT1DropEntries;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		moveEntity(this.motionX, this.motionY, this.motionZ);
		this.motionX *= 0.93D;
		this.motionY *= 0.93D;
		this.motionZ *= 0.93D;
	}

	@Override
	public boolean getCanSpawnHere() {
		return this.worldObj.checkNoEntityCollision(this.boundingBox)
				&& this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
				&& !this.worldObj.isAnyLiquid(this.boundingBox);
	}

	@Override
	public int getPreferredSpawnHeightOffset() {
		return 6;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	protected void collideWithEntity(Entity entity) {
	}

	@Override
	protected void collideWithNearbyEntities() {
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	protected void updateFallState(double y, boolean onGround) {
	}

	@Override
	protected void sunlightDamageTick() {
	}

	@Override
	protected boolean usesUniversalNexusContactAttack() {
		return false;
	}

	@Override
	protected void dropFewItems(boolean recentlyHit, int looting) {
		if (ModConfig.demonEyeDropsRequirePlayerKill && !recentlyHit) {
			return;
		}

		super.dropFewItems(recentlyHit, looting);
		PalariaMobDrops.dropConfigured(this, getConfiguredDropEntries());
	}

	@Override
	public String getSpecies() {
		return "Demon Eye";
	}

	@Override
	public int getTier() {
		return 1;
	}

	@Override
	public String toString() {
		return "IMDemonEye-T1";
	}
}
