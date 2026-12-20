package zairus.worldexplorer.archery.items;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import com.voidsrift.riftflux.util.CaseInsensitiveString;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.registry.GameData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.oredict.OreDictionary;

public final class SlingshotAmmoHelper {
    private static final int ANY_META = OreDictionary.WILDCARD_VALUE;
    private static final String ACTION_CAPTURE = "capture";
    private static final String ACTION_RELEASE = "release";
    private static final String ACTION_TELEPORT = "teleport";
    private static final String ACTION_ENDER_PEARL = "enderpearl";
    private static final String ACTION_SWAP = "swap";
    private static final SpecialAmmoBehavior RELEASE_BEHAVIOR =
            new SpecialAmmoBehavior(0.0D, 0.0f, 0.0f, ACTION_RELEASE, 0.0D, 1.0D);
    private static volatile boolean exactAmmoCacheInitialized;
    private static volatile String[] exactAmmoConfig;
    private static volatile Item exactAmmoPebble;
    private static volatile List<AmmoEntry> exactAmmoEntries = Collections.emptyList();
    private static volatile boolean specialAmmoCacheInitialized;
    private static volatile String[] specialAmmoConfig;
    private static volatile List<SpecialAmmoEntry> specialAmmoEntries = Collections.emptyList();
    private static volatile boolean mobAmmoCacheInitialized;
    private static volatile String[] mobAmmoConfig;
    private static volatile List<MobAmmoEntry> mobAmmoEntries = Collections.emptyList();
    private static volatile boolean oreNameCacheInitialized;
    private static volatile String[] oreNameConfig;
    private static volatile Set<String> acceptedOreNames = Collections.emptySet();
    private static volatile boolean disabledAmmoCacheInitialized;
    private static volatile String[] disabledAmmoConfig;
    private static volatile List<AmmoMatcher> disabledAmmoMatchers = Collections.emptyList();

    private SlingshotAmmoHelper() {
    }

    public static boolean hasAmmo(EntityPlayer player) {
        return peekAmmo(player) != null;
    }

    public static AmmoSelection peekAmmo(EntityPlayer player) {
        return findAmmoSelection(player, false);
    }

    public static AmmoSelection consumeOneAmmo(EntityPlayer player) {
        return findAmmoSelection(player, true);
    }

    public static boolean isValidAmmoStack(ItemStack stack) {
        return stack != null && stack.getItem() != null && stack.stackSize > 0
                && !isDisabledAmmoStack(stack)
                && (matchesExactAmmo(stack) || matchesOreDictionaryAmmo(stack) || getSpecialBehaviorUnchecked(stack) != null);
    }

    public static boolean isDisabledAmmoStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
            return false;
        }
        List<AmmoMatcher> matchers = getDisabledAmmoMatchers();
        for (int i = 0; i < matchers.size(); i++) {
            if (matchers.get(i).matches(stack)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPebbleAllowed() {
        return WEArcheryItems.pebble != null && isValidAmmoStack(new ItemStack(WEArcheryItems.pebble, 1, 0));
    }

    public static boolean isCobblestoneAllowed() {
        return isValidAmmoStack(new ItemStack(Blocks.cobblestone, 1, 0));
    }

    public static ItemStack defaultPickupStack() {
        ItemStack configured = firstExactAmmoStack();
        if (configured != null) {
            return configured;
        }
        return new ItemStack(Blocks.cobblestone, 1, 0);
    }

    public static boolean isMobUsableAmmo(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.stackSize <= 0 || isDisabledAmmoStack(stack)) {
            return false;
        }
        SpecialAmmoBehavior behavior = getSpecialBehaviorUnchecked(stack);
        if (behavior != null) {
            return !behavior.isCapture();
        }
        return matchesExactAmmo(stack) || matchesOreDictionaryAmmo(stack);
    }

    public static ItemStack randomMobAmmo(Random random) {
        Random rng = random == null ? new Random() : random;
        List<ItemStack> rolledCandidates = rollConfiguredMobAmmoCandidates(rng);
        if (!rolledCandidates.isEmpty()) {
            ItemStack selected = rolledCandidates.get(rng.nextInt(rolledCandidates.size()));
            return selected == null ? null : selected.copy();
        }

        List<ItemStack> configuredCandidates = getConfiguredMobAmmoCandidates();
        if (!configuredCandidates.isEmpty()) {
            ItemStack selected = configuredCandidates.get(rng.nextInt(configuredCandidates.size()));
            return selected == null ? null : selected.copy();
        }

        List<ItemStack> candidates = getFallbackMobAmmoCandidates();
        if (candidates.isEmpty()) {
            if (WEArcheryItems.pebble != null) {
                ItemStack pebble = new ItemStack(WEArcheryItems.pebble, 1, 0);
                if (isMobUsableAmmo(pebble)) {
                    return pebble;
                }
            }
            ItemStack fallback = new ItemStack(Blocks.cobblestone, 1, 0);
            return isMobUsableAmmo(fallback) ? fallback : null;
        }
        ItemStack selected = candidates.get(rng.nextInt(candidates.size()));
        return selected == null ? null : selected.copy();
    }

    public static SpecialAmmoBehavior getSpecialBehavior(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
            return null;
        }
        if (isDisabledAmmoStack(stack)) {
            return null;
        }
        return getSpecialBehaviorUnchecked(stack);
    }

    private static SpecialAmmoBehavior getSpecialBehaviorUnchecked(ItemStack stack) {
        if (stack.getItem() == WEArcheryItems.captured_ender_chest && CapturedEnderChestItem.hasCapturedEntity(stack)) {
            return RELEASE_BEHAVIOR;
        }
        List<SpecialAmmoEntry> entries = getSpecialAmmoEntries();
        for (int i = 0; i < entries.size(); i++) {
            SpecialAmmoEntry entry = entries.get(i);
            if (entry.matches(stack)) {
                return entry.behavior;
            }
        }
        return null;
    }

    public static void addSlingshotAmmoTooltip(ItemStack stack, List tooltip) {
        if (tooltip == null || !isValidAmmoStack(stack)) {
            return;
        }

        addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.slingshot_ammo"));
        SpecialAmmoBehavior behavior = getSpecialBehaviorUnchecked(stack);
        if (behavior == null) {
            if (ModConfig.riftExplorerSlingshotBaseDamage > 0.0F) {
                addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.worldexplorer.slingshot.base_damage", formatNumber(ModConfig.riftExplorerSlingshotBaseDamage)));
            }
            return;
        }

        if (behavior.getDamage() > 0.0D) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.worldexplorer.slingshot.damage", formatNumber(behavior.getDamage())));
        }
        if (behavior.getDamageMultiplierChance() > 0.0D && behavior.getDamageMultiplier() > 0.0D) {
            addTooltipLine(
                    tooltip,
                    EnumChatFormatting.GRAY
                            + net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.worldexplorer.slingshot.damage_multiplier",
                                    formatNumber(behavior.getDamageMultiplierChance() * 100.0D), formatNumber(behavior.getDamageMultiplier()))
            );
        }
        if (behavior.getKnockbackStrength() > 0.0f) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.worldexplorer.slingshot.knockback", formatNumber(behavior.getKnockbackStrength())));
        }
        if (behavior.isExplosive()) {
            if (stack.getItem() == Item.getItemFromBlock(Blocks.tnt)) {
                addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.explodes_on_impact"));
                addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.can_be_thrown"));
            } else {
                addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocalFormatted("tooltip.worldexplorer.slingshot.explosion_strength", formatNumber(behavior.getExplosionStrength())));
            }
        }
        if (behavior.isCapture()) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.captures_hit_mobs_into_a_rift"));
            if (ModConfig.riftExplorerSlingshotBlockBossCapture) {
                addTooltipLine(tooltip, EnumChatFormatting.DARK_GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.bosses_cannot_be_captured"));
            }
        } else if (behavior.isRelease()) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.releases_the_stored_mob_on_impact"));
        } else if (behavior.isShooterTeleport()) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.teleports_you_to_where_it_lands"));
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.mob_hit_swaps_places_with_the"));
        } else if (behavior.isTeleport()) {
            addTooltipLine(tooltip, EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.worldexplorer.slingshot.randomly_teleports_hit_mobs"));
        }
    }

    private static AmmoSelection findAmmoSelection(EntityPlayer player, boolean consume) {
        if (player == null || player.inventory == null || player.inventory.mainInventory == null) {
            return null;
        }
        int inventorySize = player.inventory.mainInventory.length;
        int hotbarSize = Math.min(9, inventorySize);
        int heldSlot = player.inventory.currentItem;
        if (heldSlot < 0 || heldSlot >= hotbarSize) {
            heldSlot = 0;
        }

        for (int offset = 1; offset < hotbarSize; offset++) {
            AmmoSelection selection = selectAmmoFromSlot(player, (heldSlot + offset) % hotbarSize, consume);
            if (selection != null) return selection;
        }

        for (int slot = hotbarSize; slot < inventorySize; slot++) {
            AmmoSelection selection = selectAmmoFromSlot(player, slot, consume);
            if (selection != null) return selection;
        }

        return hotbarSize == 0 ? null : selectAmmoFromSlot(player, heldSlot, consume);
    }

    private static AmmoSelection selectAmmoFromSlot(EntityPlayer player, int slot, boolean consume) {
        ItemStack stack = player.inventory.mainInventory[slot];
        if (!isValidAmmoStack(stack)) {
            return null;
        }
        ItemStack selected = stack.copy();
        selected.stackSize = 1;
        if (consume) {
            stack.stackSize--;
            if (stack.stackSize <= 0) {
                player.inventory.mainInventory[slot] = null;
            }
            player.inventory.markDirty();
        }
        return new AmmoSelection(selected, getSpecialBehaviorUnchecked(selected));
    }

    private static boolean matchesExactAmmo(ItemStack stack) {
        for (AmmoEntry entry : getExactAmmoEntries()) {
            if (entry.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesOreDictionaryAmmo(ItemStack stack) {
        if (!ModConfig.riftExplorerSlingshotEnableOreDictionaryAmmo || stack == null || stack.getItem() == null || stack.stackSize <= 0) {
            return false;
        }

        Set<String> acceptedNames = getAcceptedOreNames();
        int[] oreIds = OreDictionary.getOreIDs(stack);
        for (int i = 0; i < oreIds.length; i++) {
            String oreName = OreDictionary.getOreName(oreIds[i]);
            if (oreName != null && acceptedNames.contains(oreName)) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack firstExactAmmoStack() {
        List<AmmoEntry> entries = getExactAmmoEntries();
        for (int i = 0; i < entries.size(); i++) {
            ItemStack stack = entries.get(i).toStack();
            if (stack != null) {
                return stack;
            }
        }
        return null;
    }

    private static List<ItemStack> rollConfiguredMobAmmoCandidates(Random random) {
        List<ItemStack> rolled = new ArrayList<ItemStack>();
        Set<String> keys = new ObjectOpenHashSet<String>();
        List<MobAmmoEntry> entries = getConfiguredMobAmmoEntries();
        for (int i = 0; i < entries.size(); i++) {
            MobAmmoEntry entry = entries.get(i);
            if (entry == null || !entry.roll(random)) {
                continue;
            }
            addMobAmmoCandidate(rolled, keys, entry.toStack());
        }
        return rolled;
    }

    private static List<ItemStack> getConfiguredMobAmmoCandidates() {
        List<ItemStack> candidates = new ArrayList<ItemStack>();
        Set<String> keys = new ObjectOpenHashSet<String>();
        List<MobAmmoEntry> entries = getConfiguredMobAmmoEntries();
        for (int i = 0; i < entries.size(); i++) {
            MobAmmoEntry entry = entries.get(i);
            if (entry != null) {
                addMobAmmoCandidate(candidates, keys, entry.toStack());
            }
        }
        return candidates;
    }

    private static List<ItemStack> getFallbackMobAmmoCandidates() {
        List<ItemStack> candidates = new ArrayList<ItemStack>();
        Set<String> keys = new ObjectOpenHashSet<String>();

        List<AmmoEntry> exactEntries = getExactAmmoEntries();
        for (int i = 0; i < exactEntries.size(); i++) {
            addMobAmmoCandidate(candidates, keys, exactEntries.get(i).toStack());
        }

        Set<String> oreNames = getAcceptedOreNames();
        for (String oreName : oreNames) {
            addMobAmmoCandidate(candidates, keys, firstOreDictionaryStack(oreName));
        }

        List<SpecialAmmoEntry> specialEntries = getSpecialAmmoEntries();
        for (int i = 0; i < specialEntries.size(); i++) {
            addMobAmmoCandidate(candidates, keys, specialEntries.get(i).toRepresentativeStack());
        }

        return candidates;
    }

    private static List<MobAmmoEntry> getConfiguredMobAmmoEntries() {
        String[] configured = ModConfig.riftExplorerSlingshotSkeletonAmmoEntries;
        if (mobAmmoCacheInitialized && configured == mobAmmoConfig) {
            return mobAmmoEntries;
        }
        mobAmmoCacheInitialized = false;
        return rebuildMobAmmoEntries(configured);
    }

    private static synchronized List<MobAmmoEntry> rebuildMobAmmoEntries(String[] configured) {
        if (mobAmmoCacheInitialized && configured == mobAmmoConfig) {
            return mobAmmoEntries;
        }
        List<MobAmmoEntry> entries = new ArrayList<MobAmmoEntry>();
        if (configured != null) {
            for (int i = 0; i < configured.length; i++) {
                MobAmmoEntry entry = MobAmmoEntry.parse(configured[i]);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        mobAmmoEntries = Collections.unmodifiableList(entries);
        mobAmmoConfig = configured;
        mobAmmoCacheInitialized = true;
        return mobAmmoEntries;
    }

    private static void addMobAmmoCandidate(List<ItemStack> candidates, Set<String> keys, ItemStack stack) {
        if (!isMobUsableAmmo(stack)) {
            return;
        }
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        String key = Item.getIdFromItem(copy.getItem()) + ":" + copy.getItemDamage();
        if (keys.add(key)) {
            candidates.add(copy);
        }
    }

    private static ItemStack firstOreDictionaryStack(String oreName) {
        if (oreName == null || oreName.isEmpty()) {
            return null;
        }
        String actualName = findOreDictionaryName(oreName);
        if (actualName == null || actualName.isEmpty()) {
            return null;
        }
        List ores = OreDictionary.getOres(actualName);
        for (int i = 0; i < ores.size(); i++) {
            Object candidate = ores.get(i);
            if (!(candidate instanceof ItemStack)) {
                continue;
            }
            ItemStack stack = ((ItemStack)candidate).copy();
            stack.stackSize = 1;
            if (stack.getItem() != null) {
                return stack;
            }
        }
        return null;
    }

    private static String findOreDictionaryName(String oreName) {
        String normalized = normalizeOreName(oreName);
        String[] available = OreDictionary.getOreNames();
        for (int i = 0; i < available.length; i++) {
            String candidate = available[i];
            if (candidate != null && candidate.equalsIgnoreCase(normalized)) {
                return candidate;
            }
        }
        return null;
    }

    private static List<AmmoEntry> getExactAmmoEntries() {
        String[] configured = ModConfig.riftExplorerSlingshotAmmoItems;
        if (exactAmmoCacheInitialized && configured == exactAmmoConfig
                && exactAmmoPebble == WEArcheryItems.pebble) {
            return exactAmmoEntries;
        }
        exactAmmoCacheInitialized = false;
        return rebuildExactAmmoEntries(configured);
    }

    private static synchronized List<AmmoEntry> rebuildExactAmmoEntries(String[] configured) {
        if (exactAmmoCacheInitialized && configured == exactAmmoConfig
                && exactAmmoPebble == WEArcheryItems.pebble) {
            return exactAmmoEntries;
        }
        List<AmmoEntry> entries = new ArrayList<AmmoEntry>();
        if (configured != null) {
            for (int i = 0; i < configured.length; i++) {
                AmmoEntry entry = AmmoEntry.parse(configured[i]);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }

        if (entries.isEmpty()) {
            if (WEArcheryItems.pebble != null) {
                entries.add(new AmmoEntry(WEArcheryItems.pebble, 0));
            }
            entries.add(new AmmoEntry(Item.getItemFromBlock(Blocks.cobblestone), 0));
        }
        exactAmmoEntries = Collections.unmodifiableList(entries);
        exactAmmoConfig = configured;
        exactAmmoPebble = WEArcheryItems.pebble;
        exactAmmoCacheInitialized = true;
        return exactAmmoEntries;
    }

    private static List<SpecialAmmoEntry> getSpecialAmmoEntries() {
        String[] configured = ModConfig.riftExplorerSlingshotSpecialAmmoEntries;
        if (specialAmmoCacheInitialized && configured == specialAmmoConfig) {
            return specialAmmoEntries;
        }
        specialAmmoCacheInitialized = false;
        return rebuildSpecialAmmoEntries(configured);
    }

    private static synchronized List<SpecialAmmoEntry> rebuildSpecialAmmoEntries(String[] configured) {
        if (specialAmmoCacheInitialized && configured == specialAmmoConfig) {
            return specialAmmoEntries;
        }
        List<SpecialAmmoEntry> entries = new ArrayList<SpecialAmmoEntry>();
        if (configured != null) {
            for (int i = 0; i < configured.length; i++) {
                SpecialAmmoEntry entry = SpecialAmmoEntry.parse(configured[i]);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        specialAmmoEntries = Collections.unmodifiableList(entries);
        specialAmmoConfig = configured;
        specialAmmoCacheInitialized = true;
        return specialAmmoEntries;
    }

    private static Set<String> getAcceptedOreNames() {
        String[] configured = ModConfig.riftExplorerSlingshotAmmoOreDictionary;
        if (oreNameCacheInitialized && configured == oreNameConfig) {
            return acceptedOreNames;
        }
        oreNameCacheInitialized = false;
        return rebuildAcceptedOreNames(configured);
    }

    private static synchronized Set<String> rebuildAcceptedOreNames(String[] configured) {
        if (oreNameCacheInitialized && configured == oreNameConfig) {
            return acceptedOreNames;
        }
        Set<String> names = new ObjectOpenHashSet<String>();
        if (configured == null || configured.length == 0) {
            configured = new String[]{"cobblestone", "stone"};
        }
        for (int i = 0; i < configured.length; i++) {
            String canonicalName = findOreDictionaryName(configured[i]);
            if (canonicalName != null && !canonicalName.isEmpty()) {
                names.add(canonicalName);
            }
        }
        acceptedOreNames = Collections.unmodifiableSet(names);
        oreNameConfig = ModConfig.riftExplorerSlingshotAmmoOreDictionary;
        oreNameCacheInitialized = true;
        return acceptedOreNames;
    }

    private static List<AmmoMatcher> getDisabledAmmoMatchers() {
        String[] configured = ModConfig.riftExplorerSlingshotDisabledAmmoItems;
        if (disabledAmmoCacheInitialized && configured == disabledAmmoConfig) {
            return disabledAmmoMatchers;
        }
        disabledAmmoCacheInitialized = false;
        return rebuildDisabledAmmoMatchers(configured);
    }

    private static synchronized List<AmmoMatcher> rebuildDisabledAmmoMatchers(String[] configured) {
        if (disabledAmmoCacheInitialized && configured == disabledAmmoConfig) {
            return disabledAmmoMatchers;
        }
        List<AmmoMatcher> matchers = new ArrayList<AmmoMatcher>();
        if (configured != null) {
            for (int i = 0; i < configured.length; i++) {
                AmmoMatcher matcher = AmmoMatcher.parse(configured[i]);
                if (matcher != null) {
                    matchers.add(matcher);
                }
            }
        }
        disabledAmmoMatchers = Collections.unmodifiableList(matchers);
        disabledAmmoConfig = configured;
        disabledAmmoCacheInitialized = true;
        return disabledAmmoMatchers;
    }

    private static ItemStack resolveConfiguredAmmoMatcher(String raw) {
        String match = extractMatchPart(raw);
        if (match.isEmpty()) {
            return null;
        }
        if (isOreMatcher(match)) {
            return firstOreDictionaryStack(match);
        }
        AmmoEntry entry = AmmoEntry.parse(match);
        return entry == null ? null : entry.toStack();
    }

    private static String extractMatchPart(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw.trim();
        int pipe = value.indexOf('|');
        if (pipe >= 0) {
            value = value.substring(0, pipe).trim();
        }
        int spacedColon = value.indexOf(" : ");
        if (spacedColon >= 0) {
            value = value.substring(0, spacedColon).trim();
        }
        return value;
    }

    private static void addTooltipLine(List tooltip, String line) {
        if (tooltip == null || line == null || line.isEmpty()) {
            return;
        }
        for (int i = 0; i < tooltip.size(); i++) {
            Object existing = tooltip.get(i);
            if (existing instanceof String && stripFormatting((String)existing).equals(stripFormatting(line))) {
                return;
            }
        }
        tooltip.add(line);
    }

    private static String stripFormatting(String value) {
        return value == null ? "" : StringUtils.stripControlCodes(value);
    }

    private static String formatNumber(double value) {
        double rounded = Math.round(value * 100.0D) / 100.0D;
        if (Math.abs(rounded - Math.rint(rounded)) < 0.000001D) {
            return Integer.toString((int)Math.rint(rounded));
        }
        return stripTrailingZeroes(String.format(Locale.ROOT, "%.2f", rounded));
    }

    private static String stripTrailingZeroes(String value) {
        int end = value.length();
        while (end > 0 && value.charAt(end - 1) == '0') {
            end--;
        }
        if (end > 0 && value.charAt(end - 1) == '.') {
            end--;
        }
        return end == value.length() ? value : value.substring(0, end);
    }

    private static double parseChancePercent(String raw, double fallbackPercent) {
        if (raw == null) {
            return fallbackPercent;
        }
        try {
            double value = Double.parseDouble(raw.trim());
            if (value <= 1.0D) {
                value *= 100.0D;
            }
            if (value < 0.0D) {
                value = 0.0D;
            } else if (value > 100.0D) {
                value = 100.0D;
            }
            return value;
        } catch (Exception ignored) {
            return fallbackPercent;
        }
    }

    private static String normalizeOreName(String name) {
        if (name == null) {
            return "";
        }
        String normalized = name.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("ore:")) {
            normalized = normalized.substring(4).trim();
        } else if (normalized.startsWith("oredict:")) {
            normalized = normalized.substring(8).trim();
        } else if (normalized.startsWith("dictionary:")) {
            normalized = normalized.substring(11).trim();
        } else if (normalized.startsWith("dict:")) {
            normalized = normalized.substring(5).trim();
        }
        return normalized;
    }

    private static boolean isOreMatcher(String value) {
        return CaseInsensitiveString.startsWith(value, "ore:")
                || CaseInsensitiveString.startsWith(value, "oredict:")
                || CaseInsensitiveString.startsWith(value, "dictionary:")
                || CaseInsensitiveString.startsWith(value, "dict:");
    }

    public static final class AmmoSelection {
        private final ItemStack ammoStack;
        private final SpecialAmmoBehavior behavior;

        private AmmoSelection(ItemStack ammoStack, SpecialAmmoBehavior behavior) {
            this.ammoStack = ammoStack;
            this.behavior = behavior;
        }

        public ItemStack getAmmoStack() {
            return this.ammoStack == null ? null : this.ammoStack.copy();
        }

        public SpecialAmmoBehavior getBehavior() {
            return this.behavior;
        }
    }

    public static final class SpecialAmmoBehavior {
        private final double damage;
        private final float knockbackStrength;
        private final float explosionStrength;
        private final String action;
        private final double damageMultiplierChance;
        private final double damageMultiplier;

        private SpecialAmmoBehavior(double damage,
                                    float knockbackStrength,
                                    float explosionStrength,
                                    String action,
                                    double damageMultiplierChance,
                                    double damageMultiplier) {
            this.damage = damage;
            this.knockbackStrength = knockbackStrength;
            this.explosionStrength = explosionStrength;
            this.action = action == null ? "" : action.trim().toLowerCase(Locale.ROOT);
            this.damageMultiplierChance = damageMultiplierChance;
            this.damageMultiplier = damageMultiplier;
        }

        public double getDamage() {
            return this.damage;
        }

        public double getDamage(Random random) {
            if (this.damageMultiplierChance <= 0.0D || this.damageMultiplier <= 0.0D
                    || random == null || random.nextDouble() >= this.damageMultiplierChance) {
                return this.damage;
            }
            return this.damage * this.damageMultiplier;
        }

        public double getDamageMultiplierChance() {
            return this.damageMultiplierChance;
        }

        public double getDamageMultiplier() {
            return this.damageMultiplier;
        }

        public float getKnockbackStrength() {
            return this.knockbackStrength;
        }

        public float getExplosionStrength() {
            return this.explosionStrength;
        }

        public boolean isExplosive() {
            return this.explosionStrength > 0.0f;
        }

        public boolean isCapture() {
            return ACTION_CAPTURE.equals(this.action);
        }

        public boolean isRelease() {
            return ACTION_RELEASE.equals(this.action);
        }

        public boolean isTeleport() {
            return ACTION_TELEPORT.equals(this.action);
        }

        public boolean isShooterTeleport() {
            return ACTION_ENDER_PEARL.equals(this.action) || "ender_pearl".equals(this.action) || "pearl".equals(this.action) || ACTION_SWAP.equals(this.action);
        }

        public boolean isConsumedOnUse() {
            return this.isExplosive() || this.isRelease() || this.isTeleport() || this.isShooterTeleport();
        }
    }

    private static final class SpecialAmmoEntry {
        private final AmmoEntry exactEntry;
        private final String oreName;
        private final SpecialAmmoBehavior behavior;

        private SpecialAmmoEntry(AmmoEntry exactEntry, String oreName, SpecialAmmoBehavior behavior) {
            this.exactEntry = exactEntry;
            this.oreName = oreName;
            this.behavior = behavior;
        }

        private boolean matches(ItemStack stack) {
            if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
                return false;
            }
            if (this.exactEntry != null) {
                return this.exactEntry.matches(stack);
            }
            if (this.oreName == null || this.oreName.isEmpty()) {
                return false;
            }
            int[] oreIds = OreDictionary.getOreIDs(stack);
            for (int i = 0; i < oreIds.length; i++) {
                String candidate = OreDictionary.getOreName(oreIds[i]);
                if (candidate != null && candidate.equalsIgnoreCase(this.oreName)) {
                    return true;
                }
            }
            return false;
        }

        private ItemStack toRepresentativeStack() {
            if (this.exactEntry != null) {
                return this.exactEntry.toStack();
            }
            return firstOreDictionaryStack(this.oreName);
        }

        private static SpecialAmmoEntry parse(String raw) {
            if (raw == null) {
                return null;
            }
            String value = raw.trim();
            if (value.isEmpty()) {
                return null;
            }

            String[] parts;
            if (value.contains("|")) {
                parts = value.split("\\|");
            } else if (value.contains(" : ")) {
                parts = value.split("\\s+:\\s+");
            } else {
                return null;
            }
            if (parts.length < 2) {
                return null;
            }

            String match = parts[0].trim();
            if (match.isEmpty()) {
                return null;
            }

            double damage = parseDouble(parts[1], 0.0D);
            float knockback = parts.length >= 3 ? (float)parseDouble(parts[2], 0.0D) : 0.0f;
            float explosion = parts.length >= 4 ? (float)parseDouble(parts[3], 0.0D) : 0.0f;
            String action = parts.length >= 5 ? parts[4].trim() : "";
            double multiplierChance = parts.length >= 6 ? parseChancePercent(parts[5], 0.0D) / 100.0D : 0.0D;
            double multiplier = parts.length >= 7 ? Math.max(0.0D, parseDouble(parts[6], 1.0D)) : 1.0D;
            SpecialAmmoBehavior behavior = new SpecialAmmoBehavior(
                    Math.max(0.0D, damage),
                    Math.max(0.0f, knockback),
                    Math.max(0.0f, explosion),
                    action,
                    multiplierChance,
                    multiplier
            );

            String normalizedOre = normalizeOreName(match);
            if (CaseInsensitiveString.startsWith(match, "ore:")
                    || CaseInsensitiveString.startsWith(match, "oredict:")
                    || CaseInsensitiveString.startsWith(match, "dictionary:")
                    || CaseInsensitiveString.startsWith(match, "dict:")) {
                return normalizedOre.isEmpty() ? null : new SpecialAmmoEntry(null, normalizedOre, behavior);
            }

            AmmoEntry exact = AmmoEntry.parse(match);
            return exact == null ? null : new SpecialAmmoEntry(exact, null, behavior);
        }

        private static double parseDouble(String raw, double fallback) {
            try {
                return Double.parseDouble(raw.trim());
            } catch (Exception ignored) {
                return fallback;
            }
        }
    }

    private static final class AmmoMatcher {
        private final AmmoEntry exactEntry;
        private final String oreName;

        private AmmoMatcher(AmmoEntry exactEntry, String oreName) {
            this.exactEntry = exactEntry;
            this.oreName = oreName;
        }

        private static AmmoMatcher parse(String raw) {
            if (raw == null) {
                return null;
            }
            String match = extractMatchPart(raw);
            if (match.isEmpty()) {
                return null;
            }
            if (isOreMatcher(match)) {
                String oreName = normalizeOreName(match);
                return oreName.isEmpty() ? null : new AmmoMatcher(null, oreName);
            }
            AmmoEntry exactEntry = AmmoEntry.parse(match);
            return exactEntry == null ? null : new AmmoMatcher(exactEntry, null);
        }

        private boolean matches(ItemStack stack) {
            if (this.exactEntry != null) {
                return this.exactEntry.matches(stack);
            }
            int[] oreIds = OreDictionary.getOreIDs(stack);
            for (int i = 0; i < oreIds.length; i++) {
                String candidate = OreDictionary.getOreName(oreIds[i]);
                if (candidate != null && candidate.equalsIgnoreCase(this.oreName)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final class MobAmmoEntry {
        private final ItemStack template;
        private final double chancePercent;

        private MobAmmoEntry(ItemStack template, double chancePercent) {
            this.template = template;
            this.chancePercent = chancePercent;
        }

        private ItemStack toStack() {
            ItemStack copy = this.template.copy();
            copy.stackSize = 1;
            return copy;
        }

        private boolean roll(Random random) {
            if (random == null) {
                return false;
            }
            return random.nextDouble() * 100.0D < this.chancePercent;
        }

        private static MobAmmoEntry parse(String raw) {
            if (raw == null) {
                return null;
            }
            String value = raw.trim();
            if (value.isEmpty()) {
                return null;
            }
            String[] parts = value.split("\\|");
            String match = parts.length > 0 ? parts[0].trim() : "";
            if (match.isEmpty()) {
                return null;
            }
            double chancePercent = parts.length > 1 ? parseChancePercent(parts[1], 100.0D) : 100.0D;
            ItemStack template = resolveConfiguredAmmoMatcher(match);
            if (!isMobUsableAmmo(template)) {
                return null;
            }
            ItemStack copy = template.copy();
            copy.stackSize = 1;
            return new MobAmmoEntry(copy, chancePercent);
        }
    }

    private static final class AmmoEntry {
        private final Item item;
        private final int meta;

        private AmmoEntry(Item item, int meta) {
            this.item = item;
            this.meta = meta;
        }

        private boolean matches(ItemStack stack) {
            if (stack == null || stack.getItem() != this.item) {
                return false;
            }
            return this.meta == ANY_META || stack.isItemStackDamageable() || stack.getItemDamage() == this.meta;
        }

        private ItemStack toStack() {
            if (this.item == null) {
                return null;
            }
            return new ItemStack(this.item, 1, this.meta == ANY_META ? 0 : this.meta);
        }

        private static AmmoEntry parse(String raw) {
            if (raw == null) {
                return null;
            }
            String value = raw.trim();
            if (value.isEmpty()) {
                return null;
            }

            int meta = ANY_META;
            String itemName = value;
            int lastColon = value.lastIndexOf(':');
            int firstColon = value.indexOf(':');
            if (lastColon > firstColon) {
                String suffix = value.substring(lastColon + 1).trim();
                if ("*".equals(suffix)) {
                    itemName = value.substring(0, lastColon);
                } else {
                    try {
                        meta = Integer.parseInt(suffix);
                        itemName = value.substring(0, lastColon);
                    } catch (NumberFormatException ignored) {
                        meta = ANY_META;
                    }
                }
            }

            Item item = resolveItem(itemName.trim());
            return item == null ? null : new AmmoEntry(item, meta);
        }

        private static Item resolveItem(String itemName) {
            if (itemName == null || itemName.isEmpty()) {
                return null;
            }

            String lower = itemName.toLowerCase(Locale.ROOT);
            if ("pebble".equals(lower) || lower.endsWith(":pebble") || lower.endsWith(":item.pebble")) {
                return WEArcheryItems.pebble;
            }

            Item item = lookupItem(itemName);
            if (item != null) {
                return item;
            }

            if (itemName.indexOf(':') < 0) {
                item = lookupItem("minecraft:" + itemName);
                if (item != null) {
                    return item;
                }
            }

            Block block = (Block)GameData.getBlockRegistry().getObject(itemName);
            return block == null ? null : Item.getItemFromBlock(block);
        }

        private static Item lookupItem(String itemName) {
            Item item = (Item)GameData.getItemRegistry().getObject(itemName);
            if (item != null) {
                return item;
            }

            int colon = itemName.indexOf(':');
            if (colon >= 0 && colon + 1 < itemName.length()) {
                String withItemPrefix = itemName.substring(0, colon + 1) + "item." + itemName.substring(colon + 1);
                item = (Item)GameData.getItemRegistry().getObject(withItemPrefix);
            }
            return item;
        }
    }
}
