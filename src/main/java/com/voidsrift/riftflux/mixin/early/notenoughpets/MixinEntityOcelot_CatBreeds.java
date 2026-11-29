package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.notenoughpets.CatCollar;
import com.voidsrift.riftflux.notenoughpets.NepRules;
import com.voidsrift.riftflux.notenoughpets.PetBreeds;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NotEnoughPets cats on the vanilla ocelot: the breed is the vanilla tame skin (ids above 3 are the extra breeds),
 * taming and healing use the configured item lists, kittens take after a parent, tamed cats wear a dyeable collar,
 * and cats use the NotEnoughPets sounds.
 */
@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot_CatBreeds extends EntityTameable implements CatCollar {
    @Unique
    private int riftflux$collarColor = CatCollar.DEFAULT_COLOR;

    private MixinEntityOcelot_CatBreeds(World world) {
        super(world);
    }

    @Shadow
    private EntityAITempt aiTempt;

    @Shadow
    public abstract int getTameSkin();

    @Shadow
    public abstract void setTameSkin(int skin);

    @Override
    public int riftflux$getCollarColor() {
        return riftflux$collarColor;
    }

    @Override
    public void riftflux$setCollarColor(int color) {
        riftflux$collarColor = color & 15;
    }

    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void riftflux$configuredFood(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held == null) return;
        if (isTamed()) {
            if (ModConfig.nepCatCollars && func_152114_e(player)) {
                int color = CatCollar.dyeColor(held);
                if (color >= 0 && color != riftflux$collarColor) {
                    NepRules.consumeHeld(player, held);
                    if (!worldObj.isRemote) {
                        CatCollar.set((EntityOcelot) (Object) this, color);
                        playSound("riftflux:pets.dye", 1.0F, 1.0F);
                    }
                    cir.setReturnValue(Boolean.TRUE);
                    return;
                }
            }
            if (getHealth() >= getMaxHealth()) return;
            float heal = NepRules.catHealAmount(held);
            if (heal < 0.0F) return;
            NepRules.consumeHeld(player, held);
            if (!worldObj.isRemote) {
                heal(heal);
                riftflux$eatSound();
                playTameEffect(true);
            }
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        double chance = NepRules.catTameChance(held);
        if (chance < 0.0D || player.getDistanceSqToEntity(this) >= 9.0D) return;
        NepRules.consumeHeld(player, held);
        if (!worldObj.isRemote) {
            riftflux$eatSound();
            if (rand.nextDouble() < chance) {
                setTamed(true);
                if (getTameSkin() == PetBreeds.Cat.OCELOT.ordinal() && ModConfig.nepTamedOcelotsBecomeRandomCat) {
                    int breed = PetBreeds.randomCat(rand);
                    if (breed >= 0) setTameSkin(breed);
                }
                func_152115_b(player.getUniqueID().toString());
                playTameEffect(true);
                aiSit.setSitting(true);
                worldObj.setEntityState(this, (byte) 7);
            } else {
                playTameEffect(false);
                worldObj.setEntityState(this, (byte) 6);
            }
        }
        cir.setReturnValue(Boolean.TRUE);
    }

    @Unique
    private void riftflux$eatSound() {
        if (ModConfig.nepCatSounds) playSound("riftflux:pets.cat.eat", getSoundVolume(), getSoundPitch());
    }

    /** Vanilla raw-fish taming is replaced by CatTamingItems (handled above). */
    @Redirect(method = "interact", at = @At(value = "FIELD", target = "Lnet/minecraft/init/Items;fish:Lnet/minecraft/item/Item;"))
    private Item riftflux$noVanillaFishTaming() {
        return null;
    }

    @Inject(method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityOcelot;",
            at = @At("RETURN"))
    private void riftflux$inheritBreed(EntityAgeable other, CallbackInfoReturnable<EntityOcelot> cir) {
        EntityOcelot kitten = cir.getReturnValue();
        if (kitten == null) return;
        int skin = other instanceof EntityOcelot && rand.nextBoolean() ? ((EntityOcelot) other).getTameSkin() : getTameSkin();
        kitten.setTameSkin(skin);
        NepRules.applyNewbornOwner(this, other, kitten, ModConfig.nepNewbornOwnerCat);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void riftflux$writeCollar(NBTTagCompound tag, CallbackInfo ci) {
        if (riftflux$collarColor != CatCollar.DEFAULT_COLOR) tag.setByte(CatCollar.NBT_KEY, (byte) riftflux$collarColor);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$readCollar(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$collarColor = tag.hasKey(CatCollar.NBT_KEY) ? tag.getByte(CatCollar.NBT_KEY) & 15 : CatCollar.DEFAULT_COLOR;
    }

    /**
     * NotEnoughPets idle sounds: tamed cats meow (ocelots use ocelot calls) at TamedCatIdleSoundPercent of the
     * vanilla rate, wild cats beg while tempted, and untamed strays meow. Wild ocelots stay silent as in vanilla.
     */
    @Inject(method = "getLivingSound", at = @At("HEAD"), cancellable = true)
    private void riftflux$catSounds(CallbackInfoReturnable<String> cir) {
        boolean ocelot = getTameSkin() == PetBreeds.Cat.OCELOT.ordinal();
        if (isTamed()) {
            if (rand.nextInt(100) >= ModConfig.nepCatIdleSoundPercent) {
                cir.setReturnValue(null);
            } else if (ModConfig.nepCatSounds && ocelot && !isInLove()) {
                cir.setReturnValue("riftflux:pets.cat.ocelot.idle");
            }
            return;
        }
        if (!ModConfig.nepCatSounds) return;
        if (aiTempt != null && aiTempt.isRunning()) {
            cir.setReturnValue("riftflux:pets.cat.beg");
        } else if (!ocelot) {
            cir.setReturnValue("riftflux:pets.cat.stray");
        }
    }

    @Inject(method = "getDeathSound", at = @At("HEAD"), cancellable = true)
    private void riftflux$ocelotDeath(CallbackInfoReturnable<String> cir) {
        if (ModConfig.nepCatSounds && getTameSkin() == PetBreeds.Cat.OCELOT.ordinal() && !isTamed()) {
            cir.setReturnValue("riftflux:pets.cat.ocelot.death");
        }
    }

    /** Wild ocelots wearing a cat breed are stray cats; every tamed ocelot is a cat. The plain wild ocelot keeps its name. */
    @Inject(method = "getCommandSenderName", at = @At("HEAD"), cancellable = true)
    private void riftflux$catName(CallbackInfoReturnable<String> cir) {
        if (hasCustomNameTag()) return;
        if (isTamed()) {
            cir.setReturnValue(StatCollector.translateToLocal("entity.riftflux.Cat.name"));
        } else if (getTameSkin() != PetBreeds.Cat.OCELOT.ordinal()) {
            cir.setReturnValue(StatCollector.translateToLocal("entity.riftflux.StrayCat.name"));
        }
    }
}
