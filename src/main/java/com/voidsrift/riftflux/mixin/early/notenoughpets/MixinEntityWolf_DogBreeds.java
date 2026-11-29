package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.notenoughpets.NepRules;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import com.voidsrift.riftflux.notenoughpets.WolfBreed;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NotEnoughPets wolf colours and dog breeds on the vanilla wolf (see {@link WolfBreed} for storage), with configured
 * taming and healing items and puppies taking after a parent.
 */
@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf_DogBreeds extends EntityTameable {
    private MixinEntityWolf_DogBreeds(World world) {
        super(world);
    }

    @Shadow
    public abstract boolean isAngry();

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void riftflux$configuredFood(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held == null) return;
        EntityWolf wolf = (EntityWolf) (Object) this;
        if (isTamed()) {
            // Vanilla wolf food still heals through the vanilla path; this adds DogHealingItems.
            if (getHealth() >= getMaxHealth()) return;
            float heal = NepRules.dogHealAmount(held);
            if (heal < 0.0F) return;
            NepRules.consumeHeld(player, held);
            if (!worldObj.isRemote) heal(heal);
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        double chance = NepRules.dogTameChance(held);
        if (chance < 0.0D || isAngry()) return;
        NepRules.consumeHeld(player, held);
        if (!worldObj.isRemote) {
            if (rand.nextDouble() < chance) {
                setTamed(true);
                PetBreeds.Dog current = PetBreeds.Dog.byId(WolfBreed.get(wolf));
                if (ModConfig.nepTamedWolvesBecomeRandomDog && (current == null || current.wolf)) {
                    int breed = PetBreeds.randomDog(rand);
                    if (breed >= 0) WolfBreed.set(wolf, breed);
                }
                setPathToEntity(null);
                setAttackTarget(null);
                aiSit.setSitting(true);
                setHealth(getMaxHealth());
                func_152115_b(player.getUniqueID().toString());
                playTameEffect(true);
                worldObj.setEntityState(this, (byte) 7);
            } else {
                playTameEffect(false);
                worldObj.setEntityState(this, (byte) 6);
            }
        }
        cir.setReturnValue(Boolean.TRUE);
    }

    /** Vanilla bone taming is replaced by DogTamingItems (handled above). */
    @Redirect(method = "interact", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;bone:Lnet/minecraft/item/Item;"))
    private Item riftflux$noVanillaBoneTaming() {
        return null;
    }

    @Inject(method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityWolf;",
            at = @At("RETURN"))
    private void riftflux$inheritBreed(EntityAgeable other, CallbackInfoReturnable<EntityWolf> cir) {
        EntityWolf puppy = cir.getReturnValue();
        if (puppy == null) return;
        EntityWolf self = (EntityWolf) (Object) this;
        int breed = other instanceof EntityWolf && rand.nextBoolean() ? WolfBreed.get((EntityWolf) other) : WolfBreed.get(self);
        WolfBreed.set(puppy, breed);
        NepRules.applyNewbornOwner(this, other, puppy, ModConfig.nepNewbornOwnerDog);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void riftflux$writeBreed(NBTTagCompound tag, CallbackInfo ci) {
        int breed = WolfBreed.get((EntityWolf) (Object) this);
        if (breed != 0) tag.setByte(WolfBreed.NBT_KEY, (byte) breed);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$readBreed(NBTTagCompound tag, CallbackInfo ci) {
        WolfBreed.set((EntityWolf) (Object) this, tag.getByte(WolfBreed.NBT_KEY) & 0xFF);
    }

    @Inject(method = "getLivingSound", at = @At("RETURN"), cancellable = true)
    private void riftflux$quieterTamedDogs(CallbackInfoReturnable<String> cir) {
        if (isTamed() && rand.nextInt(100) >= ModConfig.nepDogIdleSoundPercent) {
            cir.setReturnValue(null);
        }
    }

    /**
     * Wild Wolf / Wild Dog until tamed, then Wolf / Dog, by whether the breed is a wolf colour or a dog breed.
     * EntityWolf has no name method of its own, so this adds the override to EntityWolf only.
     */
    @Override
    public String getCommandSenderName() {
        if (hasCustomNameTag()) return super.getCommandSenderName();
        PetBreeds.Dog breed = PetBreeds.Dog.byId(WolfBreed.get((EntityWolf) (Object) this));
        boolean dog = breed != null && !breed.wolf;
        String key = isTamed() ? (dog ? "entity.riftflux.Dog.name" : "entity.riftflux.Wolf.name")
                : (dog ? "entity.riftflux.WildDog.name" : "entity.riftflux.WildWolf.name");
        return StatCollector.translateToLocal(key);
    }
}
