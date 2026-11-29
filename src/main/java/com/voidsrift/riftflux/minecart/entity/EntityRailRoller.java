package com.voidsrift.riftflux.minecart.entity;

import com.voidsrift.riftflux.minecart.CartLooks;
import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.MinecartContent;
import com.voidsrift.riftflux.minecart.RoadKill;
import com.voidsrift.riftflux.minecart.client.CartRollingSounds;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import com.voidsrift.riftflux.net.MsgSyncGhostPet;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.GhostPetState;
import cpw.mods.fml.common.network.NetworkRegistry;

import java.util.List;

/**
 * A minecart riding on the inside of an octagonal wheel of rails: driving the cart up the inner track turns the wheel,
 * so it needs no track of its own. It handles like a wheel: forward and back roll it, left and right turn it (the
 * rider's view turns with it), it builds up speed slowly, coasts, and flies off ledges with its momentum. The wheel
 * leans into turns and pitches in the air, and the cart swings up the inside as it speeds up and slows down. It climbs
 * one-block steps, skims across water and lava when fast enough (and sinks when not), is fireproof, and plows through
 * living things. Made with powered rails it is faster.
 */
public class EntityRailRoller extends Entity implements IEntityAdditionalSpawnData {
    /** Rail pieces around the wheel; each is one block long. */
    public static final int SIDES = 8;
    /** Distance from the hub to the middle of each outer face. */
    public static final float APOTHEM = (float) (0.5D / Math.tan(Math.PI / SIDES));
    /** Distance from the hub to each outer corner. */
    public static final float CIRCUMRADIUS = (float) (0.5D / Math.sin(Math.PI / SIDES));
    /** Thickness of the rail band. */
    public static final float RING_THICKNESS = 0.125F;
    /** The cart model's centre sits this far above the track it rides on. */
    private static final float CART_CENTRE_ABOVE_TRACK = 0.31F;
    /** Distance from the hub to the cart model's centre. */
    public static final float CART_RADIUS = APOTHEM - RING_THICKNESS - CART_CENTRE_ABOVE_TRACK;
    /** Average distance from hub to ground while rolling, for turning distance into wheel rotation. */
    private static final double ROLL_RADIUS = (APOTHEM + CIRCUMRADIUS) * 0.5D;

    /** Fraction of the gap to the target speed closed per tick while driving: the wheel is heavy. */
    private static final double DRIVE_RESPONSE = 0.05D;
    /** Speed kept per tick while coasting on the ground. */
    private static final double COAST = 0.985D;
    /** Speed kept per tick on the ground with nobody inside. */
    private static final double IDLE_FRICTION = 0.9D;
    /** Sideways speed kept per tick on the ground: the wheel grips, but skids a little in sharp turns. */
    private static final double SIDE_GRIP = 0.15D;
    private static final double AIR_DRAG = 0.99D;
    /** Speed lost per tick while coasting, in blocks per tick, on top of the drag. */
    private static final double ROLLING_RESISTANCE = 0.002D;
    /** Fastest turn, in degrees per tick, at a standstill; halved at top speed. */
    private static final float TURN_RATE = 6.0F;
    private static final double LIQUID_LIFT = 0.07D;
    /** Slower than this (blocks per tick) the wheel throws up no wake. */
    private static final double WAKE_SPEED = 0.08D;
    /** Vertical speed kept per tick while sinking through a liquid: it settles slowly to the bottom. */
    private static final double SINK_DRAG = 0.6D;
    /** Speed along the wheel kept per tick while wading or sunk in a liquid. */
    private static final double LIQUID_DRAG = 0.8D;
    private static final int NO_LIQUID = 0;
    private static final int WATER = 1;
    private static final int LAVA = 2;
    private static final int HITS_TO_BREAK = 2;

    private static final float MAX_SWING = 0.3F;
    private static final float MAX_LEAN = 0.5F;
    private static final float MAX_PITCH = 0.6F;

    private boolean powered;
    private boolean ghost;
    /** Item tag holding a ghost roller's glint rune colour (-1 default); present only on ghost rollers. */
    public static final String GHOST_ITEM_TAG = "RiftFluxGhost";
    private int ghostColor = -1;
    private int hits;
    /** Reused for the footprint check while rolling. */
    private final AxisAlignedBB footprint = AxisAlignedBB.getBoundingBox(0, 0, 0, 0, 0, 0);
    /** Rolling speed along the wheel's heading, in blocks per tick; server side. */
    private double rollSpeed;
    /** How far the frames reach past the wheel's corners. */
    private static final double FRAME_REACH = 0.1D;
    /** Half the wheel's length on the ground (its flat-bottomed width) and half its width across the frames. */
    private static final double HITBOX_HALF_LENGTH = APOTHEM;
    private static final double HITBOX_HALF_WIDTH = 0.65D;

    /** Reused for the liquid check each tick, so it allocates nothing. */
    private final AxisAlignedBB liquidProbe = AxisAlignedBB.getBoundingBox(0, 0, 0, 0, 0, 0);

    // Client-side smoothing of server positions, as boats do.
    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    /** Whether lerpYaw holds a heading yet. The server only sends one when the wheel turns, so a wheel that has not
     * turned since it was sent to this client would otherwise be steered towards 0. */
    private boolean lerpYawKnown;
    /** Client tick of the last position update from the server. */
    private int lastUpdateTick = -1;

    /*
     * Client-only visual state in radians (it stays 0 on the server). roll: the wheel's rotation. swing: how far the
     * cart has climbed the inside, positive forwards. lean: banking into turns, positive to the right. pitch: the
     * wheel's tilt in the air, positive nose up. The renderer, the camera and the rider's seat read them.
     */
    public float roll;
    public float prevRoll;
    public float swing;
    public float prevSwing;
    public float lean;
    public float prevLean;
    public float pitch;
    public float prevPitch;
    private float swingVelocity;
    /** Client only: this tick's horizontal movement, which the cart reports as its motion for the rolling sounds. */
    public double clientMotionX;
    public double clientMotionZ;
    private double prevAlongSpeed;
    /** Client only: speed along the wheel, smoothed, so position rounding in the server's updates does not shake the cart. */
    private double smoothedAlong;

    public EntityRailRoller(World world) {
        super(world);
        preventEntitySpawning = true;
        // The wheel reaches well past its box (2.6 blocks long against a 1.5 block box), so culling by the box hid
        // it while still on screen.
        ignoreFrustumCheck = true;
        isImmuneToFire = true;
        stepHeight = 1.0F;
        setSize(1.5F, APOTHEM * 2.0F);
        // setSize made the box square; give it the wheel's shape.
        setPosition(posX, posY, posZ);
    }

    public EntityRailRoller(World world, double x, double y, double z, boolean powered) {
        this(world);
        this.powered = powered;
        setPosition(x, y, z);
        prevPosX = x;
        prevPosY = y;
        prevPosZ = z;
    }

    public boolean isPowered() {
        return powered;
    }

    /**
     * Rolling resistance on top of the coasting drag: drag alone only ever shrinks the speed by a fraction, so a
     * coasting wheel crept on at a crawl that showed as small, jittery hops. This brings it to a clean stop.
     */
    private static double slowDown(double along) {
        return along > ROLLING_RESISTANCE ? along - ROLLING_RESISTANCE : along < -ROLLING_RESISTANCE ? along + ROLLING_RESISTANCE : 0.0D;
    }

    /**
     * Runs living things in the wheel's whole footprint over or aside. The swept-path check in getCollisionBox only
     * sees the entity's box, which is 1.5 blocks while the wheel itself is 2.6 long, so mobs at the front of the wheel
     * were met late or not at all. Only while the wheel rolls; the footprint box is reused.
     */
    private void plowFootprint(double dirX, double dirZ) {
        double halfLength = CIRCUMRADIUS + FRAME_REACH;
        double halfWidth = 0.65D;
        double halfX = Math.abs(dirX) * halfLength + Math.abs(dirZ) * halfWidth;
        double halfZ = Math.abs(dirZ) * halfLength + Math.abs(dirX) * halfWidth;
        footprint.setBounds(posX - halfX, boundingBox.minY, posZ - halfZ, posX + halfX, boundingBox.maxY, posZ + halfZ);
        List<?> hit = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, footprint);
        if (hit.isEmpty()) {
            return;
        }
        Entity driver = driver();
        double topSpeed = topSpeed();
        for (int i = 0; i < hit.size(); i++) {
            RoadKill.hit(this, driver, (Entity) hit.get(i), topSpeed, MinecartConfig.plowThroughMobs);
        }
    }

    /**
     * Boxes cannot turn, so the roller's box is the smallest one around the wheel at its heading: long along the way
     * it faces and narrow across it, instead of one square that left the wheel's ends sticking out and its sides
     * padded. Entity movement keeps the shape (it moves the box), and turning rebuilds it here.
     */
    @Override
    public void setPosition(double x, double y, double z) {
        posX = x;
        posY = y;
        posZ = z;
        double yaw = Math.toRadians(rotationYaw);
        double sin = Math.abs(Math.sin(yaw));
        double cos = Math.abs(Math.cos(yaw));
        double halfX = sin * HITBOX_HALF_LENGTH + cos * HITBOX_HALF_WIDTH;
        double halfZ = cos * HITBOX_HALF_LENGTH + sin * HITBOX_HALF_WIDTH;
        double minY = y - yOffset + ySize;
        boundingBox.setBounds(x - halfX, minY, z - halfZ, x + halfX, minY + height, z + halfZ);
    }

    /** Degrees per tick the wheel turns at full steer: TURN_RATE standing, half that at top speed. */
    private float turnRate(double along) {
        return TURN_RATE * (1.0F - 0.5F * (float) Math.min(1.0D, Math.abs(along) / topSpeed()));
    }

    /** "Rail Roller" or "Powered Rail Roller", for this entity and the cart inside it. */
    @Override
    public String getCommandSenderName() {
        return StatCollector.translateToLocal(powered ? "item.riftflux.powered_rail_roller.name" : "item.riftflux.rail_roller.name");
    }

    /** Top speed in blocks per tick. */
    public double topSpeed() {
        return (powered ? MinecartConfig.poweredRailRollerSpeed : MinecartConfig.railRollerSpeed) / 20.0D;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    /** The real minecart inside the wheel, or null while it has none. */
    public EntityRollerCart cart() {
        return riddenByEntity instanceof EntityRollerCart && !riddenByEntity.isDead ? (EntityRollerCart) riddenByEntity : null;
    }

    /** Whoever sits in the cart and drives the wheel. */
    public Entity driver() {
        EntityRollerCart cart = cart();
        return cart == null ? null : cart.riddenByEntity;
    }

    /** Spawns the cart that rides inside a newly placed roller. Server side. */
    public EntityRollerCart addCart() {
        EntityRollerCart cart = new EntityRollerCart(worldObj, posX, posY + getMountedYOffset(), posZ);
        worldObj.spawnEntityInWorld(cart);
        cart.mountEntity(this);
        return cart;
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        if (entity == riddenByEntity) {
            return null;
        }
        // Queried along the wheel's swept path while it moves, so nothing is skipped at speed. Things in the way of a
        // standing wheel do not move it: nothing pushes the wheel, and it pushes nothing until it rolls.
        Entity driver = driver();
        if (entity == driver || !worldObj.isRemote && RoadKill.hit(this, driver, entity, topSpeed(), MinecartConfig.plowThroughMobs)) {
            return null;
        }
        return entity.boundingBox;
    }

    /**
     * Solid to walk into and stand on, like a boat. It never pushes or gets pushed (canBePushed and
     * applyEntityCollision), which is what used to throw players standing next to it.
     */
    @Override
    public AxisAlignedBB getBoundingBox() {
        return boundingBox;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public void applyEntityCollision(Entity entity) {
    }

    /** Clicks go to the cart inside, so it can be ridden, painted and shaded like any cart; a wheel without one is clickable itself. */
    @Override
    public boolean canBeCollidedWith() {
        return !isDead && cart() == null;
    }

    /** Height of the cart's centre above the ground, upright and at rest. */
    @Override
    public double getMountedYOffset() {
        return APOTHEM - CART_RADIUS;
    }

    /** The cart (and so its rider) swings, leans and pitches with the wheel. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity == null) {
            return;
        }
        double tilt = swing + pitch;
        double forward = Math.sin(tilt) * CART_RADIUS;
        double up = APOTHEM - Math.cos(tilt) * CART_RADIUS;
        double right = up * Math.sin(lean);
        up *= Math.cos(lean);
        double yaw = Math.toRadians(rotationYaw);
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        // A minecart's position is its model's centre.
        riddenByEntity.setPosition(posX - sin * forward - cos * right, posY + up, posZ + cos * forward - sin * right);
    }

    @Override
    protected void fall(float distance) {
        // The wheel takes the landing.
    }

    /** Only reachable while the wheel has no cart: puts a new one in and seats the player. */
    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (!worldObj.isRemote && cart() == null) {
            player.mountEntity(addCart());
        }
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj.isRemote || isDead || isEntityInvulnerable() || source.isFireDamage()) {
            return false;
        }
        boolean creative = source.getEntity() instanceof EntityPlayer
                && ((EntityPlayer) source.getEntity()).capabilities.isCreativeMode;
        EntityRollerCart cart = cart();
        if (!creative && ++hits < HITS_TO_BREAK) {
            setBeenAttacked();
            if (cart != null) {
                cart.setRollingAmplitude(10);
                cart.setRollingDirection(-cart.getRollingDirection());
            }
            return true;
        }
        if (!creative && MinecartContent.railRoller != null) {
            ItemStack drop = new ItemStack(MinecartContent.railRoller, 1, powered ? 1 : 0);
            if (cart != null) {
                // The item remembers the cart's pattern and shader for when the roller is put down again.
                CartLooks.store(drop, CartLooks.capture(cart));
            }
            if (ghost) {
                NBTTagCompound tag = drop.getTagCompound() == null ? new NBTTagCompound() : drop.getTagCompound();
                tag.setInteger(GHOST_ITEM_TAG, ghostColor);
                drop.setTagCompound(tag);
            }
            entityDropItem(drop, 0.0F);
        }
        if (cart != null) {
            if (cart.riddenByEntity != null) {
                cart.riddenByEntity.mountEntity(null);
            }
            // The cart is part of the roller item; it drops nothing of its own.
            cart.setDead();
        }
        setDead();
        return true;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) {
            updateClient();
            return;
        }

        motionY -= 0.04D;
        int liquid = liquidAtBase();
        // Fast enough, the wheel skims over the surface; slower, it sinks to the bottom.
        boolean skimming = liquid != NO_LIQUID && !(liquid == LAVA && MinecartConfig.railRollerSinksInLava)
                && motionX * motionX + motionZ * motionZ > MinecartConfig.railRollerSkimSpeedSq;
        if (skimming) {
            motionY = Math.min(motionY + LIQUID_LIFT, 0.12D) * 0.9D;
        } else if (liquid != NO_LIQUID) {
            motionY *= SINK_DRAG;
        }
        boolean grounded = onGround || liquid != NO_LIQUID;
        double topSpeed = topSpeed();

        // Split the motion into the part along the wheel and the part across it.
        double yaw = Math.toRadians(rotationYaw);
        double dirX = -Math.sin(yaw);
        double dirZ = Math.cos(yaw);
        // On the ground the wheel's own rolling speed is kept separately from its motion: the motion loses whichever
        // axis brushes a block edge, and reading the speed back from it cost speed at every bump and step.
        double along = grounded ? rollSpeed : motionX * dirX + motionZ * dirZ;

        if (grounded) {
            double sideX = motionX - dirX * along;
            double sideZ = motionZ - dirZ * along;
            boolean turning = false;
            Entity rider = driver();
            if (rider instanceof EntityLivingBase) {
                EntityLivingBase driver = (EntityLivingBase) rider;
                // Left and right turn the wheel (strafing is positive to the left).
                turning = driver.moveStrafing != 0.0F;
                rotationYaw -= MathHelper.clamp_float(driver.moveStrafing, -1.0F, 1.0F) * turnRate(along);
                if (turning) {
                    setPosition(posX, posY, posZ);
                }

                double input = driver.moveForward;
                if (input < 0.0D) {
                    // Reverse at half speed.
                    input *= 0.5D;
                }
                along = input != 0.0D ? along + (input * topSpeed - along) * DRIVE_RESPONSE : slowDown(along * COAST);
            } else {
                along = slowDown(along * (rider == null ? IDLE_FRICTION : COAST));
            }
            if (liquid != NO_LIQUID && !skimming) {
                along *= LIQUID_DRAG;
            }
            // The wheel rolls the way it faces; turning carries its speed round with it.
            yaw = Math.toRadians(rotationYaw);
            dirX = -Math.sin(yaw);
            dirZ = Math.cos(yaw);
            // It rolls exactly the way it faces; only while turning does it slide a little round the bend.
            double grip = turning ? SIDE_GRIP : 0.0D;
            motionX = dirX * along + sideX * grip;
            motionZ = dirZ * along + sideZ * grip;
            rollSpeed = along;
        } else {
            // Airborne: keep the momentum it left the ground with.
            motionX *= AIR_DRAG;
            motionZ *= AIR_DRAG;
            rollSpeed = motionX * dirX + motionZ * dirZ;
        }

        if (rollSpeed != 0.0D && (MinecartConfig.plowThroughMobs || MinecartConfig.roadKill)) {
            plowFootprint(dirX, dirZ);
        }
        double startX = posX;
        double startZ = posZ;
        moveEntity(motionX, motionY, motionZ);
        if (isCollidedHorizontally) {
            // Only a real obstacle slows the wheel: to what it actually managed to roll this tick. A step it climbed
            // or a corner it slid past costs nothing.
            double moved = (posX - startX) * dirX + (posZ - startZ) * dirZ;
            if (rollSpeed > 0.0D) {
                rollSpeed = Math.max(0.0D, Math.min(rollSpeed, moved));
            } else if (rollSpeed < 0.0D) {
                rollSpeed = Math.min(0.0D, Math.max(rollSpeed, moved));
            }
            if (liquid != NO_LIQUID && rollSpeed != 0.0D) {
                // Skimming into a bank: hop up onto it, as stepping only works from the ground.
                motionY = Math.max(motionY, 0.3D);
            }
        }
        if (onGround) {
            motionY = 0.0D;
        }

        if (riddenByEntity != null && riddenByEntity.isDead) {
            // The cart was removed with its rider when they logged out; it puts itself back when they return.
            riddenByEntity = null;
        }
    }

    /** The liquid around the bottom of the wheel, if any. */
    private int liquidAtBase() {
        liquidProbe.setBounds(boundingBox.minX, boundingBox.minY, boundingBox.minZ,
                boundingBox.maxX, boundingBox.minY + 0.4D, boundingBox.maxZ);
        if (worldObj.isMaterialInBB(liquidProbe, Material.water)) {
            return WATER;
        }
        return worldObj.isMaterialInBB(liquidProbe, Material.lava) ? LAVA : NO_LIQUID;
    }

    @SideOnly(Side.CLIENT)
    private void updateClient() {
        float prevYaw = rotationYaw;
        if (!lerpYawKnown) {
            // The spawn packet set rotationYaw; that is the server heading until the server says otherwise.
            lerpYaw = rotationYaw;
            lerpYawKnown = true;
        }
        // The local driver's own steering is known here, so their wheel turns from their keys at once instead of
        // following the server's rounded, delayed yaw, which made turning shake.
        Entity driver = driver();
        boolean steeredHere = driver != null && driver == Minecraft.getMinecraft().thePlayer;
        if (lerpSteps > 0) {
            double x = posX + (lerpX - posX) / lerpSteps;
            double y = posY + (lerpY - posY) / lerpSteps;
            double z = posZ + (lerpZ - posZ) / lerpSteps;
            if (!steeredHere) {
                rotationYaw += (float) (MathHelper.wrapAngleTo180_double(lerpYaw - rotationYaw) / lerpSteps);
            }
            --lerpSteps;
            setPosition(x, y, z);
        }
        if (steeredHere) {
            float strafe = MathHelper.clamp_float(((EntityLivingBase) driver).moveStrafing, -1.0F, 1.0F);
            rotationYaw -= strafe * turnRate(smoothedAlong);
            // Ease towards the server's heading so the two never drift apart; jump to it after a teleport.
            float error = (float) MathHelper.wrapAngleTo180_double(lerpYaw - rotationYaw);
            // Only a gentle pull: the server's heading arrives a little late, and pulling hard towards it right after
            // a turn made the wheel snap back.
            rotationYaw += Math.abs(error) > 45.0F ? error : error * 0.02F;
            setPosition(posX, posY, posZ);
        }

        clientMotionX = posX - prevPosX;
        clientMotionZ = posZ - prevPosZ;
        EntityRollerCart cart = cart();
        if (cart != null && MinecartConfig.quietCartSoundStart) {
            // Carts start their rolling sound from movement packets, which a cart riding the wheel never gets.
            CartRollingSounds.onMovementUpdate(cart, clientMotionX, clientMotionZ);
        }

        float yawChange = MathHelper.wrapAngleTo180_float(rotationYaw - prevYaw);

        double yaw = Math.toRadians(rotationYaw);
        double along = -Math.sin(yaw) * clientMotionX + Math.cos(yaw) * clientMotionZ;
        double rise = posY - prevPosY;
        if (Math.abs(along) > WAKE_SPEED) {
            kickUpWake(-Math.sin(yaw), Math.cos(yaw), along);
        }

        prevRoll = roll;
        roll += (float) (along / ROLL_RADIUS);

        // The cart climbs a little way up the front of the wheel to drive it, and leans on speed changes.
        prevSwing = swing;
        smoothedAlong += (along - smoothedAlong) * 0.2D;
        double acceleration = smoothedAlong - prevAlongSpeed;
        prevAlongSpeed = smoothedAlong;
        float swingTarget = MathHelper.clamp_float((float) (smoothedAlong * 0.3D + acceleration * 3.0D), -MAX_SWING, MAX_SWING);
        swingVelocity = (swingVelocity + (swingTarget - swing) * 0.08F) * 0.75F;
        swing = MathHelper.clamp_float(swing + swingVelocity, -MAX_SWING, MAX_SWING);

        // Bank into turns, harder the faster the wheel goes.
        prevLean = lean;
        float turn = (float) Math.toRadians(yawChange);
        float leanTarget = MathHelper.clamp_float((float) (turn * Math.abs(smoothedAlong) * 12.0D), -MAX_LEAN, MAX_LEAN);
        lean += (leanTarget - lean) * 0.1F;

        // Nose follows the flight path off ledges and levels out on the ground.
        prevPitch = pitch;
        float pitchTarget = 0.0F;
        if (Math.abs(rise) > 0.05D) {
            double flight = Math.atan2(rise, Math.max(Math.abs(along), 0.1D));
            pitchTarget = MathHelper.clamp_float((float) (along < 0.0D ? -flight : flight) * 0.7F, -MAX_PITCH, MAX_PITCH);
        }
        pitch += (pitchTarget - pitch) * 0.15F;
    }

    /** Spray thrown up behind the wheel where it runs on water or lava. */
    @SideOnly(Side.CLIENT)
    private void kickUpWake(double dirX, double dirZ, double along) {
        int liquid = liquidAtBase();
        if (liquid == NO_LIQUID) {
            return;
        }
        double back = along > 0.0D ? -1.0D : 1.0D;
        double rearX = posX + dirX * back * APOTHEM;
        double rearZ = posZ + dirZ * back * APOTHEM;
        double y = boundingBox.minY + 0.3D;
        int count = Math.abs(along) > WAKE_SPEED * 3.0D ? 4 : 2;
        for (int i = 0; i < count; i++) {
            double side = (rand.nextDouble() - 0.5D) * 1.0D;
            double px = rearX - dirZ * side;
            double pz = rearZ + dirX * side;
            double vx = dirX * back * 0.1D + (rand.nextDouble() - 0.5D) * 0.1D;
            double vz = dirZ * back * 0.1D + (rand.nextDouble() - 0.5D) * 0.1D;
            if (liquid == WATER) {
                worldObj.spawnParticle("splash", px, y, pz, vx, 0.2D, vz);
            } else {
                worldObj.spawnParticle(i == 0 ? "lava" : "smoke", px, y, pz, vx, 0.05D, vz);
            }
        }
    }

    @SideOnly(Side.CLIENT)
    public float lean(float partialTicks) {
        return prevLean + (lean - prevLean) * partialTicks;
    }

    /** The cart's tilt: the wheel's pitch plus how far the cart has swung up the inside. */
    @SideOnly(Side.CLIENT)
    public float cartTilt(float partialTicks) {
        return prevSwing + (swing - prevSwing) * partialTicks + prevPitch + (pitch - prevPitch) * partialTicks;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yaw;
        lerpYawKnown = true;
        // Ease over the time since the previous update: a slow wheel's updates come every few ticks (each 1/32 of a
        // block moved), and a fixed short ease made it move in small pushes as it slowed.
        int gap = lastUpdateTick < 0 ? 2 : ticksExisted - lastUpdateTick;
        lastUpdateTick = ticksExisted;
        // Glide at the wheel's real speed (the server's velocity, sent on small changes) rather than over the gap
        // between 1/32-block updates, which stepped its speed as it slowed.
        double dx = x - posX;
        double dz = z - posZ;
        double speedSq = motionX * motionX + motionZ * motionZ;
        int ticks = speedSq > 1.0E-8D ? (int) Math.round(Math.sqrt((dx * dx + dz * dz) / speedSq)) : gap;
        lerpSteps = MathHelper.clamp_int(ticks, 1, 10);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeBoolean(powered);
        buffer.writeBoolean(ghost);
        buffer.writeByte(ghostColor);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        powered = buffer.readBoolean();
        boolean spawnedGhost = buffer.readBoolean();
        int color = buffer.readByte();
        // Always applied, so an id recycled from an earlier ghost does not keep its look.
        GhostPetState.applyClientSync(getEntityId(), spawnedGhost, color);
    }

    /** Ghostly look from magic powder, like ghost pets; on the client it comes from the ghost pet sync. */
    public boolean isGhost() {
        return worldObj.isRemote ? GhostPetState.isClientGhost(getEntityId()) : ghost;
    }

    /** Glint rune colour of a ghost (0-15), or -1 for the default glow. */
    public int ghostColor() {
        return worldObj.isRemote ? GhostPetState.getClientGlowColor(getEntityId()) : ghostColor;
    }

    /** Server: sets the ghost look and tells nearby players, through the ghost pets' message. */
    public void setGhost(boolean ghost, int color) {
        this.ghost = ghost;
        this.ghostColor = ghost ? color : -1;
        // Before the roller is in the world, its spawn data carries the look instead.
        if (!worldObj.isRemote && addedToChunk) {
            RFNetwork.CH.sendToAllAround(new MsgSyncGhostPet(getEntityId(), this.ghost, this.ghostColor),
                    new NetworkRegistry.TargetPoint(dimension, posX, posY, posZ, 128.0D));
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        powered = tag.getBoolean("Powered");
        ghost = tag.getBoolean("Ghost");
        ghostColor = ghost && tag.hasKey("GhostColor") ? tag.getInteger("GhostColor") : -1;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        if (powered) {
            tag.setBoolean("Powered", true);
        }
        if (ghost) {
            tag.setBoolean("Ghost", true);
            tag.setInteger("GhostColor", ghostColor);
        }
    }
}
