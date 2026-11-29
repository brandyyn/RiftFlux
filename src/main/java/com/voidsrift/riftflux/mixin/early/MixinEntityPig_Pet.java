package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.IPetPig;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.pigs.EntityAIPigAttack;
import com.voidsrift.riftflux.pigs.EntityAIPigDefendOwner;
import com.voidsrift.riftflux.pigs.EntityAIPigHurtByTarget;
import com.voidsrift.riftflux.pigs.EntityAIPigSit;
import com.voidsrift.riftflux.pigs.PigHelmets;
import com.voidsrift.riftflux.pigs.PigTaming;
import com.voidsrift.riftflux.pigs.PigsConfig;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pigs module: pigs can be tamed with the configured items and become ordinary pets ({@link IEntityOwnable}), so the
 * pet roster gives them follow/wander/sit, knockdown and pet health. A pet pig wears a helmet in its vanilla head
 * slot (saved and synced by vanilla), protected like a player, and fights for its owner when allowed.
 */
@Mixin(EntityPig.class)
public abstract class MixinEntityPig_Pet extends EntityAnimal implements IEntityOwnable, IPetPig {
    @Unique
    private static final String riftflux$OWNER_TAG = "RiftFluxOwner";

    /** Owner's UUID once tamed; empty while wild. */
    @Unique
    private String riftflux$owner = "";
    @Unique
    private UUID riftflux$ownerUuid;

    public MixinEntityPig_Pet(World world) {
        super(world);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/World;)V", at = @At("RETURN"))
    private void riftflux$addPetTasks(World world, CallbackInfo ci) {
        EntityPig self = (EntityPig)(Object)this;
        this.tasks.addTask(0, new EntityAIPigSit(self));
        this.tasks.addTask(0, new EntityAIPigAttack(self));
        this.targetTasks.addTask(1, new EntityAIPigDefendOwner(self, true));
        this.targetTasks.addTask(2, new EntityAIPigDefendOwner(self, false));
        this.targetTasks.addTask(3, new EntityAIPigHurtByTarget(self));
    }

    @Override
    public boolean riftflux$isTamed() {
        return riftflux$owner != null && !riftflux$owner.isEmpty();
    }

    @Override
    public void riftflux$setOwner(UUID owner) {
        riftflux$owner = owner == null ? "" : owner.toString();
        riftflux$ownerUuid = owner;
    }

    @Override
    public String func_152113_b() {
        return riftflux$owner;
    }

    @Override
    public Entity getOwner() {
        return riftflux$ownerUuid == null ? null : worldObj.func_152378_a(riftflux$ownerUuid);
    }

    /** Carrot-on-a-stick top speed (vanilla 0.3F, the only 0.3F in the constructor). */
    @ModifyConstant(method = "<init>(Lnet/minecraft/world/World;)V", constant = @Constant(floatValue = 0.3F))
    private float riftflux$carrotStickSpeed(float vanillaSpeed) {
        return PigsConfig.carrotStickSpeed;
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void riftflux$petInteract(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) {
            return;
        }
        EntityPig self = (EntityPig)(Object)this;
        if (!riftflux$isTamed()) {
            double chance = PigTaming.getTameChance(held);
            if (chance < 0.0D) {
                return;
            }
            if (!worldObj.isRemote) {
                riftflux$consume(player, held);
                if (rand.nextDouble() < chance) {
                    riftflux$setOwner(player.getUniqueID());
                    setAttackTarget(null);
                    getNavigator().clearPathEntity();
                    worldObj.setEntityState(this, (byte)7);
                    PetRosterService.track(self);
                } else {
                    worldObj.setEntityState(this, (byte)6);
                }
            }
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        if (!player.getUniqueID().toString().equals(riftflux$owner)) {
            return;
        }
        if (PigHelmets.canWear(self, held)) {
            if (!worldObj.isRemote) {
                ItemStack previous = PigHelmets.getHelmet(self);
                ItemStack helmet = held.copy();
                helmet.stackSize = 1;
                setCurrentItemOrArmor(PigHelmets.HEAD_SLOT, helmet);
                // Always drop a helmet the player gave it, like an item a mob picked up.
                setEquipmentDropChance(PigHelmets.HEAD_SLOT, 2.0F);
                riftflux$consume(player, held);
                if (previous != null) {
                    entityDropItem(previous, 0.5F);
                }
            }
            cir.setReturnValue(Boolean.TRUE);
        } else if (held.getItem() == Items.shears && PigHelmets.getHelmet(self) != null) {
            if (!worldObj.isRemote) {
                entityDropItem(PigHelmets.getHelmet(self), 0.5F);
                setCurrentItemOrArmor(PigHelmets.HEAD_SLOT, null);
            }
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    /**
     * Taming feedback like a wolf's ({@code EntityTameable.playTameEffect}): 7 = tamed (hearts), 6 = the item was
     * eaten but did not tame it (smoke). Client only; nothing calls it on a server.
     */
    @Override
    public void handleHealthUpdate(byte id) {
        if (id != 6 && id != 7) {
            super.handleHealthUpdate(id);
            return;
        }
        String particle = id == 7 ? "heart" : "smoke";
        for (int i = 0; i < 7; ++i) {
            worldObj.spawnParticle(particle,
                    posX + (rand.nextFloat() * 2.0F - 1.0F) * width,
                    posY + 0.5D + rand.nextFloat() * height,
                    posZ + (rand.nextFloat() * 2.0F - 1.0F) * width,
                    rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
        }
    }

    @Unique
    private static void riftflux$consume(EntityPlayer player, ItemStack held) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        --held.stackSize;
        if (held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    /** Pigs have no attack damage of their own; a tamed pig bites for the configured damage. */
    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!riftflux$isTamed()) {
            return super.attackEntityAsMob(target);
        }
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), PigsConfig.attackDamage);
    }

    /**
     * A helmet protects a pet pig the way it protects a player: Forge's player armour calculation, which also handles
     * special (modded) armour and wears the helmet down. Mobs otherwise only count plain armour points.
     */
    @Override
    protected float applyArmorCalculations(DamageSource source, float damage) {
        ItemStack helmet = PigHelmets.getHelmet((EntityPig)(Object)this);
        if (helmet == null || !riftflux$isTamed()) {
            return super.applyArmorCalculations(source, damage);
        }
        if (source.isUnblockable()) {
            return damage;
        }
        // Player armour slots run boots..helmet; the helmet is slot 3.
        ItemStack[] armor = new ItemStack[]{null, null, null, helmet};
        float result = ISpecialArmor.ArmorProperties.ApplyArmor(this, armor, source, damage);
        if (armor[3] == null || armor[3].stackSize <= 0) {
            setCurrentItemOrArmor(PigHelmets.HEAD_SLOT, null);
        }
        return result;
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void riftflux$writeOwner(NBTTagCompound tag, CallbackInfo ci) {
        if (riftflux$isTamed()) {
            tag.setString(riftflux$OWNER_TAG, riftflux$owner);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$readOwner(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$owner = tag.getString(riftflux$OWNER_TAG);
        riftflux$ownerUuid = null;
        if (!riftflux$owner.isEmpty()) {
            try {
                riftflux$ownerUuid = UUID.fromString(riftflux$owner);
            } catch (IllegalArgumentException invalidOwner) {
                // Preserve the saved string and tame flag; invalid owner IDs still resolve to no player.
            }
        }
    }
}
