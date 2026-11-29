package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.IExtendedEntityProperties;

/**
 * Birds perched on a player's shoulders (1.12 parrot behaviour). A perched bird leaves the world: its full NBT is held
 * here, saved with the player, and the bird is respawned when it hops off. The client copy only holds what the
 * shoulder renderer needs (kind and variant per shoulder).
 */
public final class ShoulderBirds implements IExtendedEntityProperties {
    public static final String KEY = "riftflux_shoulder_birds";
    private static final String TAG_LEFT = "Left";
    private static final String TAG_RIGHT = "Right";

    /** Server: saved bird NBT per shoulder, or null when empty. */
    private NBTTagCompound left;
    private NBTTagCompound right;
    /** Kind (0 empty, 1 parrot, 2 crow) and variant per shoulder; on the client these come from MsgShoulderBirds. */
    int leftKind;
    int leftVariant;
    int rightKind;
    int rightVariant;
    /** Baby birds render small on the shoulder too. */
    boolean leftChild;
    boolean rightChild;

    public static ShoulderBirds get(EntityPlayer player) {
        return ((ShoulderBirdsHolder) player).riftflux$getShoulderBirds();
    }

    public boolean hasBirds() {
        return leftKind != 0 || rightKind != 0;
    }

    public int leftKind() {
        return leftKind;
    }

    public int leftVariant() {
        return leftVariant;
    }

    public int rightKind() {
        return rightKind;
    }

    public boolean leftChild() {
        return leftChild;
    }

    public boolean rightChild() {
        return rightChild;
    }

    public int rightVariant() {
        return rightVariant;
    }

    @Override
    public void saveNBTData(NBTTagCompound root) {
        if (left == null && right == null) return;
        NBTTagCompound tag = new NBTTagCompound();
        if (left != null) tag.setTag(TAG_LEFT, left);
        if (right != null) tag.setTag(TAG_RIGHT, right);
        root.setTag(KEY, tag);
    }

    @Override
    public void loadNBTData(NBTTagCompound root) {
        if (!root.hasKey(KEY, 10)) return;
        NBTTagCompound tag = root.getCompoundTag(KEY);
        left = tag.hasKey(TAG_LEFT, 10) ? tag.getCompoundTag(TAG_LEFT) : null;
        right = tag.hasKey(TAG_RIGHT, 10) ? tag.getCompoundTag(TAG_RIGHT) : null;
        refreshDisplay();
    }

    @Override
    public void init(Entity entity, World world) {
    }

    void copyFrom(ShoulderBirds other) {
        left = other.left;
        right = other.right;
        refreshDisplay();
    }

    private void refreshDisplay() {
        leftKind = kindOf(left);
        leftVariant = left == null ? 0 : left.getInteger(EntityRiftBird.NBT_VARIANT);
        rightKind = kindOf(right);
        rightVariant = right == null ? 0 : right.getInteger(EntityRiftBird.NBT_VARIANT);
        leftChild = left != null && left.getInteger("Age") < 0;
        rightChild = right != null && right.getInteger("Age") < 0;
    }

    private static int kindOf(NBTTagCompound tag) {
        if (tag == null) return 0;
        Class<?> type = (Class<?>) EntityList.stringToClassMapping.get(tag.getString("id"));
        if (type == EntityParrot.class) return EntityParrot.KIND;
        if (type == EntityCrow.class) return EntityCrow.KIND;
        return 0;
    }

    /** Server: moves {@code bird} onto a free shoulder of {@code owner}; false when both are taken. */
    static boolean perch(EntityRiftBird bird, EntityPlayer owner) {
        ShoulderBirds data = get(owner);
        if (data == null || bird.isDead || (data.left != null && data.right != null)) return false;
        NBTTagCompound tag = new NBTTagCompound();
        if (!bird.writeToNBTOptional(tag)) return false;
        if (data.left == null) {
            data.left = tag;
        } else {
            data.right = tag;
        }
        data.refreshDisplay();
        if (ModConfig.enablePetRosterSystem) {
            // The shoulder owns the bird's data until it hops off; the roster keeps its settings meanwhile.
            PetRosterService.suspendStoredPet(bird);
        }
        bird.setDead();
        sync(owner);
        return true;
    }

    /** Server: every perched bird hops off next to the player. */
    static void dismountAll(EntityPlayer player) {
        ShoulderBirds data = get(player);
        if (data == null || !data.hasBirds()) return;
        release(player, data.left);
        release(player, data.right);
        data.left = null;
        data.right = null;
        data.refreshDisplay();
        sync(player);
    }

    private static void release(EntityPlayer player, NBTTagCompound tag) {
        if (tag == null) return;
        Entity entity = EntityList.createEntityFromNBT(tag, player.worldObj);
        if (!(entity instanceof EntityRiftBird)) return;
        entity.setLocationAndAngles(player.posX, player.posY + 0.7D, player.posZ, player.rotationYaw, 0.0F);
        ((EntityRiftBird) entity).onLeftShoulder();
        player.worldObj.spawnEntityInWorld(entity);
    }

    /** Server: sends this player's shoulders to the player and everyone tracking them. */
    static void sync(EntityPlayer player) {
        if (!(player.worldObj instanceof WorldServer)) return;
        MsgShoulderBirds message = new MsgShoulderBirds(player, get(player));
        if (player instanceof EntityPlayerMP) {
            RFNetwork.CH.sendTo(message, (EntityPlayerMP) player);
        }
        ((WorldServer) player.worldObj).getEntityTracker().func_151247_a(player, RFNetwork.CH.getPacketFrom(message));
    }
}
