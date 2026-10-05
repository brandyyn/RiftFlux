package com.voidsrift.riftflux.tweaks;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.oredict.OreDictionary;

/**
 * Survival progression tweaks: experience scaling by source, mining speed, restricted mob drops, item and
 * orb lifespans, armor weight, and silverfish block disguise. Each piece only hooks in when it is configured
 * away from vanilla.
 *
 * <p>All state here is touched only on the server thread (natural spawning, deaths, block breaks, orb
 * creation), so plain static fields are safe.
 */
public final class SurvivalTweaks {
    public static final int VANILLA_LIFESPAN = 6000;

    /** Experience sources, in config key order. */
    public static final int XP_MOBS = 0;
    public static final int XP_PLAYERS = 1;
    public static final int XP_BLOCKS = 2;
    public static final int XP_SMELTING = 3;
    public static final int XP_FISHING = 4;
    public static final int XP_BREEDING = 5;
    public static final int XP_TRADING = 6;
    public static final int XP_BOTTLES = 7;
    public static final int XP_OTHER = 8;
    private static final String[] XP_SOURCE_NAMES = {
            "mobs", "players", "blocks", "smelting", "fishing", "breeding", "trading", "bottles", "other"
    };
    private static final int[] XP_SOURCE_PERCENT = new int[XP_SOURCE_NAMES.length];

    private static final UUID ARMOR_WEIGHT_MODIFIER_ID = UUID.fromString("5d3b2c1e-7f4a-4e8b-9c6d-2a1f0e3b4c5d");
    private static final int WILDCARD_META = OreDictionary.WILDCARD_VALUE;

    private static final ReferenceOpenHashSet<Item> RESTRICTED_ANY_META = new ReferenceOpenHashSet<Item>();
    private static final Reference2ObjectOpenHashMap<Item, IntOpenHashSet> RESTRICTED_META =
            new Reference2ObjectOpenHashMap<Item, IntOpenHashSet>();

    /** Experience source of the code currently spawning orbs; orbs spawned outside a tagged source count as other. */
    private static int xpSource = XP_OTHER;
    /** True while a player is collecting an orb, whose value already had its source percentage applied. */
    private static boolean collectingOrb;
    /** Lifespan for items created while an explosion drops blocks; 0 outside explosions. */
    private static int explosionLifespan;
    /**
     * Non-player mob currently inside onDeath. Lets restricted drops also catch items a mob spawns straight
     * into the world instead of through Forge's drop capture.
     */
    private static EntityLivingBase dyingMob;

    private static boolean armorWeightPlayers;
    private static boolean armorWeightMobs;

    private SurvivalTweaks() {
    }

    public static void init() {
        if (ModConfig.lessObviousSilverfish) {
            Blocks.monster_egg.setHardness(1.5F).setResistance(10.0F).setStepSound(Block.soundTypePiston);
            Blocks.monster_egg.setHarvestLevel("pickaxe", 0);
        }

        Arrays.fill(XP_SOURCE_PERCENT, 100);
        for (String raw : ModConfig.experienceSourcePercentages) {
            parseExperienceSource(raw);
        }

        String appliesTo = ModConfig.armorWeightAppliesTo == null ? "" : ModConfig.armorWeightAppliesTo.trim();
        armorWeightPlayers = !"mobs".equalsIgnoreCase(appliesTo);
        armorWeightMobs = !"players".equalsIgnoreCase(appliesTo);

        if (ModConfig.blockHardnessMultiplier != 1.0D
                || ModConfig.itemLifespanMobDeath != VANILLA_LIFESPAN
                || ModConfig.itemLifespanPlayerDeath != VANILLA_LIFESPAN
                || ModConfig.itemLifespanTossed != VANILLA_LIFESPAN
                || isRestrictedDropsActive()) {
            MinecraftForge.EVENT_BUS.register(new ForgeEvents());
        }
    }

    /** Resolves restricted drops once every mod has registered its items and ore dictionary entries. */
    public static void loadComplete() {
        RESTRICTED_ANY_META.clear();
        RESTRICTED_META.clear();
        if (!isRestrictedDropsActive()) {
            return;
        }
        for (String raw : ModConfig.restrictedMobDrops) {
            addRestrictedDrop(raw);
        }
    }

    public static boolean isRestrictedDropsActive() {
        return ModConfig.restrictedMobDropsEnabled
                && ModConfig.restrictedMobDrops != null && ModConfig.restrictedMobDrops.length > 0;
    }

    // ---- Experience ----

    /** @return the previous source, to restore when the tagged code returns */
    public static int beginExperienceSource(int source) {
        int previous = xpSource;
        xpSource = source;
        return previous;
    }

    public static void endExperienceSource(int previous) {
        xpSource = previous;
    }

    /** Applies the current source's percentage to a new orb; unbiased random rounding keeps the average exact. */
    public static int scaleNewOrb(int value, Random random) {
        int percent = XP_SOURCE_PERCENT[xpSource];
        return percent == 100 ? value : scaleRandomly(value, percent, random);
    }

    public static void setCollectingOrb(boolean collecting) {
        collectingOrb = collecting;
    }

    /** Combined percentage for points being added to a player: global, plus other for direct grants. */
    public static float experienceFactor() {
        float factor = ModConfig.experiencePercentage / 100.0F;
        return collectingOrb ? factor : factor * XP_SOURCE_PERCENT[XP_OTHER] / 100.0F;
    }

    static int scaleRandomly(int amount, int percentage, Random random) {
        float scaled = amount * percentage / 100.0F;
        int whole = (int) scaled;
        return random.nextFloat() < scaled - whole ? whole + 1 : whole;
    }

    private static void parseExperienceSource(String raw) {
        if (raw == null || raw.trim().isEmpty() || raw.trim().startsWith("#")) {
            return;
        }
        int separator = raw.indexOf('|');
        String name = (separator < 0 ? raw : raw.substring(0, separator)).trim();
        int source = -1;
        for (int i = 0; i < XP_SOURCE_NAMES.length; i++) {
            if (XP_SOURCE_NAMES[i].equalsIgnoreCase(name)) {
                source = i;
                break;
            }
        }
        if (source < 0 || separator < 0) {
            FMLLog.warning("[RiftFlux] Skipping experienceSourcePercentages entry '%s': expected source|percent.", raw);
            return;
        }
        try {
            XP_SOURCE_PERCENT[source] = Math.max(0, Integer.parseInt(raw.substring(separator + 1).trim()));
        } catch (NumberFormatException e) {
            FMLLog.warning("[RiftFlux] Skipping experienceSourcePercentages entry '%s': invalid percent.", raw);
        }
    }

    // ---- Item lifespans ----

    /** @param lifespan lifespan for drops of the explosion now breaking blocks, or 0 when it finishes */
    public static void setExplosionLifespan(int lifespan) {
        explosionLifespan = lifespan;
    }

    /** Lifespan for a newly created item entity that has the vanilla default lifespan. */
    public static int newItemLifespan() {
        return explosionLifespan > 0 ? explosionLifespan : ModConfig.itemLifespanGround;
    }

    // ---- Armor weight ----

    /** Called when an entity's equipment changes or a player's game mode changes; never polled. */
    public static void updateArmorWeight(EntityLivingBase entity) {
        boolean player = entity instanceof EntityPlayer;
        if (player ? !armorWeightPlayers : !armorWeightMobs) {
            return;
        }
        IAttributeInstance speed = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (speed == null) {
            return;
        }
        double penalty = player && ((EntityPlayer) entity).capabilities.isCreativeMode ? 0.0D
                : Math.min(1.0D, entity.getTotalArmorValue() * ModConfig.armorSpeedPenaltyPerPoint / 100.0D);
        AttributeModifier current = speed.getModifier(ARMOR_WEIGHT_MODIFIER_ID);
        if (current != null) {
            if (current.getAmount() == -penalty) {
                return;
            }
            speed.removeModifier(current);
        }
        if (penalty > 0.0D) {
            // Operation 2 multiplies the final speed, so the penalty scales speed potions and accessories evenly.
            speed.applyModifier(new AttributeModifier(ARMOR_WEIGHT_MODIFIER_ID, "RiftFlux armor weight", -penalty, 2)
                    .setSaved(false));
        }
    }

    // ---- Restricted drops ----

    /** @return the mob that was dying before this one, to restore when this death finishes */
    public static EntityLivingBase beginMobDeath(EntityLivingBase entity) {
        EntityLivingBase previous = dyingMob;
        dyingMob = entity;
        return previous;
    }

    public static void endMobDeath(EntityLivingBase previous) {
        dyingMob = previous;
    }

    static boolean isRestrictedDrop(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item item = stack.getItem();
        if (RESTRICTED_ANY_META.contains(item)) {
            return true;
        }
        IntOpenHashSet metas = RESTRICTED_META.get(item);
        return metas != null && metas.contains(stack.getItemDamage());
    }

    private static void addRestrictedDrop(String raw) {
        if (raw == null) {
            return;
        }
        String entry = raw.trim();
        if (entry.isEmpty() || entry.startsWith("#")) {
            return;
        }

        if (entry.startsWith("ore:")) {
            List<ItemStack> ores = OreDictionary.getOres(entry.substring(4).trim());
            if (ores.isEmpty()) {
                FMLLog.warning("[RiftFlux] restrictedMobDrops entry '%s' matches no ore dictionary items.", raw);
            }
            for (ItemStack ore : ores) {
                if (ore != null && ore.getItem() != null) {
                    addRestrictedItem(ore.getItem(), ore.getItemDamage());
                }
            }
            return;
        }

        int meta = WILDCARD_META;
        int metaIndex = entry.lastIndexOf('@');
        if (metaIndex >= 0) {
            try {
                meta = Integer.parseInt(entry.substring(metaIndex + 1).trim());
            } catch (NumberFormatException e) {
                meta = -1;
            }
            entry = entry.substring(0, metaIndex).trim();
            if (meta < 0 || meta > Short.MAX_VALUE) {
                FMLLog.warning("[RiftFlux] Skipping restrictedMobDrops entry '%s': invalid metadata.", raw);
                return;
            }
        }

        Item item = resolveItem(entry);
        if (item == null) {
            FMLLog.warning("[RiftFlux] Skipping restrictedMobDrops entry '%s': unknown item.", raw);
            return;
        }
        addRestrictedItem(item, meta);
    }

    private static void addRestrictedItem(Item item, int meta) {
        if (meta == WILDCARD_META) {
            RESTRICTED_ANY_META.add(item);
            return;
        }
        IntOpenHashSet metas = RESTRICTED_META.get(item);
        if (metas == null) {
            metas = new IntOpenHashSet();
            RESTRICTED_META.put(item, metas);
        }
        metas.add(meta);
    }

    private static Item resolveItem(String id) {
        String namespaced = id.indexOf(':') >= 0 ? id : "minecraft:" + id;
        int separator = namespaced.indexOf(':');
        String modId = namespaced.substring(0, separator).toLowerCase(Locale.ROOT);
        String name = namespaced.substring(separator + 1);
        Item item = GameRegistry.findItem(modId, name);
        if (item == null) {
            Block block = GameRegistry.findBlock(modId, name);
            if (block != null) {
                item = Item.getItemFromBlock(block);
            }
        }
        return item;
    }

    public static final class ForgeEvents {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onLivingDrops(LivingDropsEvent event) {
            if (event.entityLiving == null || event.entityLiving.worldObj.isRemote) {
                return;
            }
            boolean player = event.entityLiving instanceof EntityPlayer;
            boolean filter = !player && (!RESTRICTED_ANY_META.isEmpty() || !RESTRICTED_META.isEmpty());
            int lifespan = player ? ModConfig.itemLifespanPlayerDeath : ModConfig.itemLifespanMobDeath;
            boolean relife = lifespan != VANILLA_LIFESPAN;
            if (!filter && !relife) {
                return;
            }

            List<EntityItem> drops = event.drops;
            for (int i = drops.size() - 1; i >= 0; i--) {
                EntityItem drop = drops.get(i);
                if (drop == null) {
                    continue;
                }
                if (filter && isRestrictedDrop(drop.getEntityItem())) {
                    drops.remove(i);
                } else if (relife && drop.lifespan == ModConfig.itemLifespanGround) {
                    drop.lifespan = lifespan;
                }
            }
        }

        /** Catches restricted items a dying mob spawns directly into the world, bypassing drop capture. */
        @SubscribeEvent
        public void onEntityJoinWorld(EntityJoinWorldEvent event) {
            if (dyingMob != null && event.entity instanceof EntityItem
                    && isRestrictedDrop(((EntityItem) event.entity).getEntityItem())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public void onItemToss(ItemTossEvent event) {
            if (ModConfig.itemLifespanTossed != VANILLA_LIFESPAN
                    && event.entityItem.lifespan == ModConfig.itemLifespanGround) {
                event.entityItem.lifespan = ModConfig.itemLifespanTossed;
            }
        }

        /** Runs last and divides the final speed, so it composes with other mining speed changes. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onBreakSpeed(PlayerEvent.BreakSpeed event) {
            if (ModConfig.blockHardnessMultiplier != 1.0D) {
                event.newSpeed /= (float) ModConfig.blockHardnessMultiplier;
            }
        }
    }
}
