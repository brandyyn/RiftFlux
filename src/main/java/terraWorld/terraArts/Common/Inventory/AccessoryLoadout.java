package terraWorld.terraArts.Common.Inventory;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Common.Item.*;

/** Cached equipment classification. Rebuilt only when Baubles slots change or a world boundary reloads it. */
public final class AccessoryLoadout {
    public static final String BAUBLE_SLOT_TYPE = "accessories";
    public static final long SANDSTORM_JUMP = 1L << 0;
    public static final long BLIZZARD_JUMP = 1L << 1;
    public static final long CLOUD_JUMP = 1L << 2;
    public static final long WINGS = 1L << 3;
    public static final long BALLOON = 1L << 4;
    public static final long HERMES_SPEED = 1L << 5;
    public static final long KNOCKBACK = 1L << 6;
    public static final long ROCKET_FLIGHT = 1L << 7;
    public static final long AGLET = 1L << 8;
    public static final long WIND_BRACER = 1L << 9;
    public static final long SOFT_ROCKET_FLIGHT = 1L << 10;
    public static final long ANKH_CLEANSE = 1L << 11;
    public static final long FIRE_CLEANSE = 1L << 12;
    public static final long WATER_WALK = 1L << 13;
    public static final long LAVA_WALK = 1L << 14;
    public static final long DIVING = 1L << 15;
    public static final long JELLY_LIGHT = 1L << 16;
    public static final long LAVA_CHARM = 1L << 17;
    public static final long ICE_SKATES = 1L << 18;
    public static final long SWIM = 1L << 19;
    public static final long MAGMA_STONE = 1L << 20;
    public static final long STAR_VEIL = 1L << 21;
    /** Passive combat/defence states formerly represented by vanilla potions. */
    public static final long SUN_STONE = 1L << 22;
    public static final long MOON_STONE = 1L << 23;
    public static final long CELESTIAL_STONE = 1L << 24;
    public static final long NIGHT_VISION = 1L << 25;
    /** Individual Ankh variants; ANKH_CLEANSE remains the shared capability bit. */
    public static final long ANKH_CHARM = 1L << 26;
    public static final long ANKH_SHIELD = 1L << 27;
    public static final long REGEN = 1L << 28;

    private ItemStack[] artifacts = new ItemStack[0];
    private long effects;
    private int artifactCount;

    public void rebuild(IInventory baubles) {
        effects = 0L;
        artifactCount = 0;
        artifacts = new ItemStack[0];
        if (baubles == null) return;

        ItemStack[] found = new ItemStack[baubles.getSizeInventory()];
        for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
            ItemStack stack = baubles.getStackInSlot(slot);
            // A few 1.7.10 containers represent a removed stack as a
            // non-null ItemStack with stackSize == 0 for one update.  It is
            // not equipped and must not keep movement capabilities alive.
            if (stack == null || stack.stackSize <= 0) continue;
            Item item = stack.getItem();
            if (!(item instanceof IArtifact) || !isValidBaubleSlot(item, stack, slot)) continue;
            found[artifactCount++] = stack;

            if (item instanceof ItemArtifact_SandstormInABottle || item instanceof ItemArtifact_SandstormInABaloon) effects |= SANDSTORM_JUMP;
            if (item instanceof ItemArtifact_BlizzardInABottle || item instanceof ItemArtifact_BlizzardInABaloon) effects |= BLIZZARD_JUMP;
            if (item instanceof ItemArtifact_CloudInABottle || item instanceof ItemArtifact_CloudInABaloon) effects |= CLOUD_JUMP;
            if (item instanceof ItemArtifact_Wings) effects |= WINGS;
            if (item instanceof ItemArtifact_ShinyRedBaloon || item instanceof ItemArtifact_CloudInABaloon
                    || item instanceof ItemArtifact_BlizzardInABaloon || item instanceof ItemArtifact_SandstormInABaloon) effects |= BALLOON;
            if (item instanceof ItemArtifact_HermesBoots || item instanceof ItemArtifact_FluffyBoots
                    || item instanceof ItemArtifact_ArcticDivingGear) effects |= HERMES_SPEED;
            if (item instanceof ItemArtifact_CobaltShield || item instanceof ItemArtifact_ObsidianShield
                    || item instanceof ItemArtifact_AnkhShield) effects |= KNOCKBACK;
            if (item instanceof ItemArtifact_RocketBoots || item instanceof ItemArtifact_FluffyBoots
                    || item instanceof ItemArtifact_ArcticDivingGear) effects |= ROCKET_FLIGHT;
            if (item instanceof ItemArtifact_Aglet) effects |= AGLET;
            if (item instanceof ItemArtifact_BracerOfWind) effects |= WIND_BRACER;
            if (item instanceof ItemArtifact_FluffyBoots || item instanceof ItemArtifact_ArcticDivingGear) effects |= SOFT_ROCKET_FLIGHT;
            if (item instanceof ItemArtifact_Ankh || item instanceof ItemArtifact_AnkhShield) effects |= ANKH_CLEANSE;
            if (item instanceof ItemArtifact_Ankh) effects |= ANKH_CHARM;
            if (item instanceof ItemArtifact_AnkhShield) effects |= ANKH_SHIELD;
            if (item instanceof ItemArtifact_AnkhShield || item instanceof ItemArtifact_ObsidianShield
                    || item instanceof ItemArtifact_ObsidianSkull || item instanceof ItemArtifact_ObsidianHorseshoe) effects |= FIRE_CLEANSE;
            if (item instanceof ItemArtifact_WaterWalkers || item instanceof ItemArtifact_LavaWalkers) effects |= WATER_WALK;
            if (item instanceof ItemArtifact_LavaWalkers) effects |= LAVA_WALK;
            if (item instanceof ItemArtifact_DivingGear || item instanceof ItemArtifact_JellyfishDivingGear
                    || item instanceof ItemArtifact_ArcticDivingGear) effects |= DIVING;
            if (item instanceof ItemArtifact_JellyfishDivingGear || item instanceof ItemArtifact_ArcticDivingGear) effects |= JELLY_LIGHT;
            if (item instanceof ItemArtifact_LavaAmulet) effects |= LAVA_CHARM;
            if (item instanceof ItemArtifact_IseSkates || item instanceof ItemArtifact_FluffyBoots
                    || item instanceof ItemArtifact_ArcticDivingGear) effects |= ICE_SKATES;
            if (item instanceof ItemArtifact_Flippers || item instanceof ItemArtifact_DivingGear
                    || item instanceof ItemArtifact_JellyfishDivingGear || item instanceof ItemArtifact_ArcticDivingGear) effects |= SWIM;
            if (item instanceof ItemArtifact_MagmaStone) effects |= MAGMA_STONE;
            if (item instanceof ItemArtifact_BandOfRegen) effects |= REGEN;
            if (item instanceof ItemArtifact_StarVeil) effects |= STAR_VEIL;
            if (item instanceof ItemArtifact_SunStone) effects |= SUN_STONE;
            if (item instanceof ItemArtifact_MoonStone) effects |= MOON_STONE;
            if (item instanceof ItemArtifact_CelestialStone) effects |= CELESTIAL_STONE;
            if (item instanceof ItemArtifact_JellyfishNeclase
                    || item instanceof ItemArtifact_JellyfishDivingGear
                    || item instanceof ItemArtifact_ArcticDivingGear) effects |= NIGHT_VISION;
        }

        if (artifactCount == found.length) {
            artifacts = found;
        } else {
            artifacts = new ItemStack[artifactCount];
            System.arraycopy(found, 0, artifacts, 0, artifactCount);
        }
    }

    private static boolean isValidBaubleSlot(Item item, ItemStack stack, int slot) {
        String slotType = BaubleExpandedSlots.getSlotType(slot);
        if (slotType == null || "unknown".equals(slotType) || !(item instanceof IBaubleExpanded)) return false;
        String[] allowedTypes = ((IBaubleExpanded) item).getBaubleTypes(stack);
        if (allowedTypes == null) return false;
        for (String allowedType : allowedTypes) {
            if (slotType.equals(allowedType)) return true;
        }
        return false;
    }

    public void clear() {
        effects = 0L;
        artifactCount = 0;
        artifacts = new ItemStack[0];
    }

    public boolean has(long effect) {
        return (effects & effect) != 0L;
    }

    public long effects() {
        return effects;
    }

    public int artifactCount() {
        return artifactCount;
    }

    public ItemStack artifactAt(int index) {
        return artifacts[index];
    }
}
