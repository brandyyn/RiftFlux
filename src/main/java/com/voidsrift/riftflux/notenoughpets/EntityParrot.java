package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigItemRules;
import java.util.List;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** 1.12 parrot: jungle bird that imitates nearby mobs and is poisoned by cookies. */
public class EntityParrot extends EntityRiftBird {
    public static final int KIND = 1;

    public EntityParrot(World world) {
        super(world);
    }

    @Override
    public int birdKind() {
        return KIND;
    }

    @Override
    protected ConfigItemRules tamingItems() {
        return NepRules.parrotTaming;
    }

    @Override
    protected ConfigItemRules healingItems() {
        return NepRules.parrotHealing;
    }

    @Override
    protected float defaultHealAmount() {
        return ModConfig.nepParrotHealDefault;
    }

    @Override
    protected int randomVariant() {
        return PetBreeds.randomParrot(rand);
    }

    @Override
    protected EntityRiftBird createBird(World world) {
        return new EntityParrot(world);
    }

    @Override
    protected String idleSound() {
        // 1.12: one idle call in a thousand is a random mimic sound instead.
        if (ModConfig.nepParrotMimicry && rand.nextInt(100 * 1000) < ModConfig.nepParrotImitatePercent) {
            NepRules.Mimic mimic = NepRules.randomMimic(rand);
            if (mimic != null) return mimic.sound;
        }
        return "riftflux:pets.parrot.idle";
    }

    @Override
    protected void onServerLivingUpdate() {
        if (ModConfig.nepParrotMimicry && rand.nextInt(100 * 50) < ModConfig.nepParrotImitatePercent) {
            imitateNearbyMob();
        }
    }

    /** Rare (about once every few minutes): imitate a random nearby mob that has a configured mimic sound. */
    private void imitateNearbyMob() {
        List<EntityLiving> nearby = nearbyLiving(20.0D);
        int candidates = 0;
        for (EntityLiving living : nearby) {
            if (NepRules.mimicFor(living) != NepRules.Mimic.NONE) candidates++;
        }
        if (candidates == 0) return;
        int pick = rand.nextInt(candidates);
        for (EntityLiving living : nearby) {
            NepRules.Mimic mimic = NepRules.mimicFor(living);
            if (mimic == NepRules.Mimic.NONE) continue;
            if (pick-- == 0) {
                worldObj.playSoundEffect(posX, posY, posZ, mimic.sound, 0.7F,
                        ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) * mimic.pitch * pitchScale());
                return;
            }
        }
    }

    @Override
    protected boolean onSpecialItem(EntityPlayer player, ItemStack held) {
        if (held.getItem() != Items.cookie || !ModConfig.nepParrotCookiePoison) return false;
        NepRules.consumeHeld(player, held);
        if (!worldObj.isRemote) {
            addPotionEffect(new PotionEffect(Potion.poison.id, 900));
            if (ModConfig.nepParrotCookieKills && (player.capabilities.isCreativeMode || !isEntityInvulnerable())) {
                attackEntityFrom(DamageSource.causePlayerDamage(player), Float.MAX_VALUE);
            }
        }
        return true;
    }
}
