package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * Invisible second seat of an {@link EntityAnimalCart}: a 1.7.10 entity has one rider, so the cart's second passenger
 * rides this seat instead (the pattern Appa's {@code EntityBisonSeat} uses). The cart creates it when a second passenger
 * boards and removes it once empty.
 *
 * <p>Saving follows Appa too: a ridden 1.7.10 entity is saved inside its rider's "Riding" tag, so the passenger carries
 * this seat, which stores its cart's UUID. After loading, the seat looks for that cart near its saved position every
 * {@value #RELINK_INTERVAL} ticks (the cart may load later, from another chunk) and gives up after
 * {@value #RELINK_TIMEOUT} ticks, leaving the passenger where it is. Entity IDs do not survive a reload, so clients
 * learn the relinked cart through {@link EntitySyncHelper}.</p>
 */
public final class EntityCartSeat extends Entity implements IEntityAdditionalSpawnData, IEntitySyncData {
    private static final int RELINK_INTERVAL = 10;
    private static final int RELINK_TIMEOUT = 100;
    private static final double RELINK_RANGE = 4.0D;

    private EntityAnimalCart parent;
    private int parentId = -1;
    /** Server: the cart this seat belongs to, kept for saving and for relinking after a load. */
    private UUID parentUUID;

    public EntityCartSeat(World world) {
        super(world);
        this.noClip = true;
        setSize(0.0F, 0.0F);
    }

    EntityCartSeat(World world, EntityAnimalCart parent) {
        this(world);
        this.parent = parent;
        this.parentId = parent.getEntityId();
        this.parentUUID = parent.getUniqueID();
        copyLocationAndAnglesFrom(parent);
    }

    @Override
    protected void entityInit() {
    }

    /** Nullable. */
    public EntityAnimalCart getParent() {
        if (this.parent == null && this.parentId >= 0) {
            Entity entity = this.worldObj.getEntityByID(this.parentId);
            if (entity instanceof EntityAnimalCart) {
                link((EntityAnimalCart) entity);
            }
        }
        return this.parent;
    }

    private void link(EntityAnimalCart cart) {
        this.parent = cart;
        this.parentId = cart.getEntityId();
        cart.attachSeat(this);
    }

    /** Server, after a load: finds the saved cart near this seat. */
    private void relink() {
        List<?> carts = this.worldObj.getEntitiesWithinAABB(EntityAnimalCart.class,
                this.boundingBox.expand(RELINK_RANGE, RELINK_RANGE, RELINK_RANGE));
        for (int i = 0; i < carts.size(); i++) {
            EntityAnimalCart cart = (EntityAnimalCart) carts.get(i);
            if (cart.isDead || !this.parentUUID.equals(cart.getUniqueID())) {
                continue;
            }
            if (cart.hasOtherSeat(this)) {
                // The cart took a new second passenger before this one was relinked.
                setDead();
                return;
            }
            link(cart);
            EntitySyncHelper.sync(this);
            return;
        }
    }

    @Override
    public void onUpdate() {
        EntityAnimalCart cart = getParent();
        if (cart == null && !this.worldObj.isRemote) {
            if (this.parentUUID == null || this.ticksExisted > RELINK_TIMEOUT) {
                setDead();
                return;
            }
            if (this.ticksExisted % RELINK_INTERVAL == 0) {
                relink();
            }
            cart = this.parent;
        }
        if (cart == null) {
            return;
        }
        if (cart.isDead) {
            if (!this.worldObj.isRemote) {
                setDead();
            }
            return;
        }
        copyLocationAndAnglesFrom(cart);
    }

    @Override
    public void updateRiderPosition() {
        EntityAnimalCart cart = getParent();
        if (cart != null && this.riddenByEntity != null) {
            cart.positionPassenger(this.riddenByEntity);
        }
    }

    @Override
    public void setDead() {
        if (this.riddenByEntity != null) {
            this.riddenByEntity.mountEntity(null);
        }
        super.setDead();
    }

    @Override
    public void onEntityUpdate() {
    }

    @Override
    public void moveEntity(double x, double y, double z) {
    }

    @Override
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        EntityAnimalCart cart = getParent();
        if (cart != null) {
            copyLocationAndAnglesFrom(cart);
        } else {
            setPosition(x, y, z);
        }
    }

    @Override
    public double getMountedYOffset() {
        return 0.0D;
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return null;
    }

    @Override
    public AxisAlignedBB getCollisionBox(Entity entity) {
        return null;
    }

    @Override
    public boolean isInvisible() {
        return true;
    }

    @Override
    public boolean isInvisibleToPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public boolean shouldRenderInPass(int pass) {
        return false;
    }

    /** An empty seat is never saved (the cart removes it anyway); a ridden one is saved through its passenger. */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound compound) {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasKey("ParentUUIDMost", 4) && compound.hasKey("ParentUUIDLeast", 4)) {
            this.parentUUID = new UUID(compound.getLong("ParentUUIDMost"), compound.getLong("ParentUUIDLeast"));
        }
        // Saved entity IDs are meaningless after a reload: relink by UUID.
        this.parent = null;
        this.parentId = -1;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        if (this.parentUUID != null) {
            compound.setLong("ParentUUIDMost", this.parentUUID.getMostSignificantBits());
            compound.setLong("ParentUUIDLeast", this.parentUUID.getLeastSignificantBits());
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(this.parentId);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.parentId = buffer.readInt();
        this.parent = null;
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        tag.setInteger("Parent", this.parentId);
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        this.parentId = tag.getInteger("Parent");
        this.parent = null;
    }
}
