package com.voidsrift.riftflux.vortex.hexxitgear.core;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import addonBasic.RpgBaseAddon;
import addonArchmage.RpgArchmageAddon;

public enum HexxitGearSet {
    TRIBAL("gui.hexxitgear.set.tribal", "ability.hexxitgear.knockback",
            new String[]{
                    "tooltip.hexxitgear.set.tribal.strength",
                    "tooltip.hexxitgear.set.tribal.nightVision",
                    "tooltip.hexxitgear.set.tribal.jumpBoost"
            }, "tooltip.hexxitgear.ability.knockback", "brownrags.png", 0, 200),
    THIEF("gui.hexxitgear.set.thief", "ability.hexxitgear.invisibility",
            new String[]{
                    "tooltip.hexxitgear.set.thief.strength",
                    "tooltip.hexxitgear.set.thief.nightVision",
                    "tooltip.hexxitgear.set.thief.speed",
                    "tooltip.hexxitgear.set.thief.movement"
            }, "tooltip.hexxitgear.ability.invisibility", "redcape.png", 200, 100),
    SCALE("gui.hexxitgear.set.scale", "ability.hexxitgear.shield",
            new String[]{
                    "tooltip.hexxitgear.set.scale.strength",
                    "tooltip.hexxitgear.set.scale.fireResistance",
                    "tooltip.hexxitgear.set.scale.resistance"
            }, "tooltip.hexxitgear.ability.shield", "purplecape.png", 100, 200),
    MAGICIAN("gui.hexxitgear.set.magician", "ability.hexxitgear.regeneration",
            new String[]{
                    "tooltip.hexxitgear.set.magician.fireResistance",
                    "tooltip.hexxitgear.set.magician.nightVision"
            }, "tooltip.hexxitgear.ability.regeneration", "magiccape.png", 200, 100);

    private static final int MIN_SET_PIECES = 3;
    private static final HexxitGearSet[] SETS = values();

    private final String tooltipKey;
    private final String abilityKey;
    private final String[] bonusKeys;
    private final String abilityDescriptionKey;
    private final String capeFile;
    private final int activeTicks;
    private final int cooldownTicks;

    HexxitGearSet(String tooltipKey, String abilityKey, String[] bonusKeys,
                  String abilityDescriptionKey, String capeFile,
                  int activeTicks, int cooldownTicks) {
        this.tooltipKey = tooltipKey;
        this.abilityKey = abilityKey;
        this.bonusKeys = bonusKeys;
        this.abilityDescriptionKey = abilityDescriptionKey;
        this.capeFile = capeFile;
        this.activeTicks = activeTicks;
        this.cooldownTicks = cooldownTicks;
    }

    public String getTooltipKey() {
        return tooltipKey;
    }

    public String[] getBonusKeys() {
        return bonusKeys;
    }

    public String getAbilityKey() {
        return abilityKey;
    }

    public String getAbilityDescriptionKey() {
        return abilityDescriptionKey;
    }

    public String getCapeFile() {
        return capeFile;
    }

    public int getActiveTicks() {
        int seconds;
        switch (this) {
            case TRIBAL: seconds = ModConfig.vortexGearTribalAbilityDurationSeconds; break;
            case THIEF: seconds = ModConfig.vortexGearThiefAbilityDurationSeconds; break;
            case SCALE: seconds = ModConfig.vortexGearScaleAbilityDurationSeconds; break;
            case MAGICIAN: seconds = ModConfig.vortexGearMagicianAbilityDurationSeconds; break;
            default: seconds = activeTicks / 20;
        }
        return Math.max(0, seconds) * 20;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public void applySetBonus(EntityPlayer player) {
        switch (this) {
            case TRIBAL:
                add(player, Potion.damageBoost, 20, 0);
                add(player, Potion.nightVision, 420, 0);
                add(player, Potion.jump, 40, 2);
                break;
            case THIEF:
                add(player, Potion.damageBoost, 20, 0);
                add(player, Potion.nightVision, 420, 0);
                break;
            case SCALE:
                add(player, Potion.damageBoost, 20, 0);
                add(player, Potion.fireResistance, 20, 1);
                add(player, Potion.resistance, 20, 0);
                break;
            case MAGICIAN:
                add(player, Potion.fireResistance, 20, 0);
                add(player, Potion.nightVision, 420, 0);
                break;
            default:
                break;
        }
    }

    public static HexxitGearSet find(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        for (HexxitGearSet set : SETS) {
            if (set.matches(player)) {
                return set;
            }
        }
        return null;
    }

    private boolean matches(EntityPlayer player) {
        int pieces = 0;
        if (is(player.getCurrentArmor(3), helmet())) pieces++;
        if (is(player.getCurrentArmor(2), chestplate())) pieces++;
        if (is(player.getCurrentArmor(1), leggings())) pieces++;
        if (is(player.getCurrentArmor(0), boots())) pieces++;
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        if (inventory != null && is(inventory.getCloak(), cape())) pieces++;
        if (this == MAGICIAN && inventory != null && isMagicalRpgAccessory(inventory.getShield())) pieces++;
        return pieces >= MIN_SET_PIECES;
    }

    private static boolean isMagicalRpgAccessory(ItemStack stack) {
        return stack != null && (stack.getItem() == RpgBaseAddon.talisman
                || stack.getItem() == RpgArchmageAddon.archBook);
    }

    /**
     * Whether the player wears any Hexxit armour piece. A set needs 3 pieces and at most 2 come from the cape and
     * shield slots, so a player wearing none cannot have any set equipped.
     */
    public static boolean wearsAnyArmorPiece(EntityPlayer player) {
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = player.getCurrentArmor(slot);
            if (stack == null) {
                continue;
            }
            Item item = stack.getItem();
            for (HexxitGearSet set : VALUES) {
                if (item == set.helmet() || item == set.chestplate() || item == set.leggings() || item == set.boots()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static final HexxitGearSet[] VALUES = values();

    public boolean isEquipped(EntityPlayer player) {
        return matches(player);
    }

    private Item cape() {
        switch (this) {
            case TRIBAL: return HexxitGearItems.tribalCape;
            case THIEF: return HexxitGearItems.thiefCape;
            case SCALE: return HexxitGearItems.scaleCape;
            case MAGICIAN: return HexxitGearItems.magicCape;
            default: throw new IllegalStateException(name());
        }
    }

    private Item helmet() {
        switch (this) {
            case TRIBAL: return HexxitGearItems.tribalHelmet;
            case THIEF: return HexxitGearItems.thiefHelmet;
            case SCALE: return HexxitGearItems.scaleHelmet;
            case MAGICIAN: return HexxitGearItems.magicHelmet;
            default: throw new IllegalStateException(name());
        }
    }

    private Item chestplate() {
        switch (this) {
            case TRIBAL: return HexxitGearItems.tribalChest;
            case THIEF: return HexxitGearItems.thiefChest;
            case SCALE: return HexxitGearItems.scaleChest;
            case MAGICIAN: return HexxitGearItems.magicChest;
            default: throw new IllegalStateException(name());
        }
    }

    private Item leggings() {
        switch (this) {
            case TRIBAL: return HexxitGearItems.tribalLeggings;
            case THIEF: return HexxitGearItems.thiefLeggings;
            case SCALE: return HexxitGearItems.scaleLeggings;
            case MAGICIAN: return HexxitGearItems.magicLeggings;
            default: throw new IllegalStateException(name());
        }
    }

    private Item boots() {
        switch (this) {
            case TRIBAL: return HexxitGearItems.tribalBoots;
            case THIEF: return HexxitGearItems.thiefBoots;
            case SCALE: return HexxitGearItems.scaleBoots;
            case MAGICIAN: return HexxitGearItems.magicBoots;
            default: throw new IllegalStateException(name());
        }
    }

    private static boolean is(ItemStack stack, Item item) {
        return stack != null && stack.getItem() == item;
    }

    private static void add(EntityPlayer player, Potion potion, int duration, int amplifier) {
        PotionEffect active = player.getActivePotionEffect(potion);
        if (active != null
                && active.getAmplifier() == amplifier
                && active.getDuration() > Math.max(1, duration / 2)) {
            return;
        }
        player.addPotionEffect(new PotionEffect(potion.id, duration, amplifier));
    }
}
