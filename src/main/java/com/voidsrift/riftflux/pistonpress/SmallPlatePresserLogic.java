package com.voidsrift.riftflux.pistonpress;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

/** Shared recipe discovery and server-side operation for the piston presser. */
public final class SmallPlatePresserLogic {
    private static volatile List<PressRecipe> recipes = Collections.emptyList();
    private static volatile boolean initialized;

    private SmallPlatePresserLogic() {
    }

    /** Rebuilds the bounded config/ore-dictionary snapshot after registration is complete. */
    public static synchronized void refresh() {
        List<PressingBlock> resolvedBlocks = resolvePressingBlocks(ModConfig.smallPlatePresserPressingBlocks);
        List<ItemSelector> itemWhitelist = resolveItemSelectors(
                ModConfig.smallPlatePresserItemWhitelist, "item whitelist");
        List<ItemSelector> itemBlacklist = resolveItemSelectors(
                ModConfig.smallPlatePresserItemBlacklist, "item blacklist");
        boolean itemWhitelistConfigured = hasConfiguredValues(ModConfig.smallPlatePresserItemWhitelist);
        List<CustomMapping> customMappings = resolveCustomMappings(
                ModConfig.smallPlatePresserCustomMappings);
        List<PressRecipe> discoveredRecipes = discoverRecipes(
                resolvedBlocks, itemWhitelist, itemWhitelistConfigured, itemBlacklist, customMappings);
        recipes = Collections.unmodifiableList(discoveredRecipes);
        initialized = true;
    }

    public static List<PressRecipe> getRecipes() {
        ensureInitialized();
        return recipes;
    }

    public static boolean hasRecipes() {
        return !getRecipes().isEmpty();
    }

    /**
     * Handles one vanilla piston extension event. Returning true means that the
     * input was consumed; the vanilla event then continues and extends the
     * piston into the cleared input space.
     */
    public static boolean tryPress(
            BlockPistonBase piston, World world, int x, int y, int z, int eventParameter) {
        return tryPressInternal(piston, world, x, y, z, true, eventParameter);
    }

    /**
     * Runs before vanilla reevaluates a piston after a neighbor update. The
     * input is cleared first so vanilla's normal extension check can succeed
     * even though the configured backing block is unpushable.
     */
    public static boolean tryPressOnNeighborUpdate(
            BlockPistonBase piston, World world, int x, int y, int z) {
        return tryPressInternal(piston, world, x, y, z, false, 0);
    }

    /** Handles a piston placed over an already-powered presser arrangement. */
    public static boolean tryPressOnPlacement(
            BlockPistonBase piston, World world, int x, int y, int z) {
        if (!tryPressInternal(piston, world, x, y, z, false, 0)) {
            return false;
        }

        int orientation = BlockPistonBase.getPistonOrientation(world.getBlockMetadata(x, y, z));
        world.addBlockEvent(x, y, z, piston, 0, orientation);
        return true;
    }

    private static boolean tryPressInternal(
            BlockPistonBase piston,
            World world,
            int x,
            int y,
            int z,
            boolean checkEventParameter,
            int eventParameter) {
        if (!ModConfig.enableSmallPlatePresser
                || world == null
                || world.isRemote
                || piston != Blocks.piston) {
            return false;
        }

        int metadata = world.getBlockMetadata(x, y, z);
        int orientation = BlockPistonBase.getPistonOrientation(metadata);
        if (orientation != 0
                || (checkEventParameter && eventParameter != orientation)
                || BlockPistonBase.isExtended(metadata)
                || !isPoweredForDownwardPiston(world, x, y, z)) {
            return false;
        }

        Block inputBlock = world.getBlock(x, y - 1, z);
        Item inputItem = Item.getItemFromBlock(inputBlock);
        if (inputBlock == Blocks.air || inputItem == null) {
            return false;
        }

        Block backingBlock = world.getBlock(x, y - 2, z);
        int backingMetadata = world.getBlockMetadata(x, y - 2, z);
        ItemStack input = new ItemStack(inputItem, 1, world.getBlockMetadata(x, y - 1, z));

        for (PressRecipe recipe : getRecipes()) {
            if (!recipe.matchesInput(input)
                    || !recipe.getPressingBlock().matches(backingBlock, backingMetadata)) {
                continue;
            }

            world.setBlockToAir(x, y - 1, z);
            world.spawnEntityInWorld(new EntityItem(
                    world,
                    x + 0.5D,
                    y - 0.5D,
                    z + 0.5D,
                    recipe.createOutput()));
            return true;
        }
        return false;
    }

    /** Matches BlockPistonBase's power check for orientation 0. */
    private static boolean isPoweredForDownwardPiston(World world, int x, int y, int z) {
        return world.getIndirectPowerOutput(x, y + 1, z, 1)
                || world.getIndirectPowerOutput(x, y, z - 1, 2)
                || world.getIndirectPowerOutput(x, y, z + 1, 3)
                || world.getIndirectPowerOutput(x + 1, y, z, 5)
                || world.getIndirectPowerOutput(x - 1, y, z, 4)
                || world.getIndirectPowerOutput(x, y, z, 0)
                || world.getIndirectPowerOutput(x, y + 2, z, 1)
                || world.getIndirectPowerOutput(x, y + 1, z - 1, 2)
                || world.getIndirectPowerOutput(x, y + 1, z + 1, 3)
                || world.getIndirectPowerOutput(x - 1, y + 1, z, 4)
                || world.getIndirectPowerOutput(x + 1, y + 1, z, 5);
    }

    private static void ensureInitialized() {
        if (!initialized) {
            refresh();
        }
    }

    private static List<PressingBlock> resolvePressingBlocks(String[] configured) {
        List<PressingBlock> resolved = new ArrayList<PressingBlock>();
        if (configured == null) {
            return resolved;
        }

        for (String value : configured) {
            if (value == null) {
                continue;
            }
            // Forge normally returns one array entry per value; accepting commas
            // too makes the generated config convenient to edit by hand.
            for (String token : value.split(",")) {
                addPressingBlock(resolved, token);
            }
        }
        return resolved;
    }

    private static void addPressingBlock(List<PressingBlock> resolved, String rawValue) {
        RegistryReference reference = parseRegistryReference(rawValue, "pressing block");
        if (reference == null) {
            return;
        }

        Block block = GameRegistry.findBlock(reference.namespace, reference.name);
        Item item = block == null ? null : Item.getItemFromBlock(block);
        if (block == null || item == null || block == Blocks.air) {
            FMLLog.warning("[RiftFlux] Small plate presser block was not found: %s", rawValue);
            return;
        }

        for (PressingBlock existing : resolved) {
            if (existing.block == block && existing.metadata == reference.metadata) {
                return;
            }
        }
        resolved.add(new PressingBlock(block, reference.metadata, item));
    }

    private static List<ItemSelector> resolveItemSelectors(String[] configured, String description) {
        List<ItemSelector> resolved = new ArrayList<ItemSelector>();
        if (configured == null) {
            return resolved;
        }

        for (String value : configured) {
            if (value == null) {
                continue;
            }
            // Keep the same hand-editable comma syntax as PressingBlocks.
            for (String token : value.split(",")) {
                ItemSelector namespaceSelector = resolveNamespaceSelector(token, description);
                if (namespaceSelector != null) {
                    addUniqueSelector(resolved, namespaceSelector);
                    continue;
                }

                RegistryReference reference = parseRegistryReference(token, description);
                if (reference == null) {
                    continue;
                }

                Item item = resolveItem(reference);
                if (item == null) {
                    FMLLog.warning("[RiftFlux] Small plate presser %s item was not found: %s", description, token);
                    continue;
                }

                addUniqueSelector(resolved, new ItemSelector(item, reference.metadata));
            }
        }
        return resolved;
    }

    private static ItemSelector resolveNamespaceSelector(String rawValue, String description) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (value.isEmpty()) {
            return null;
        }

        String[] parts = value.split(":", -1);
        if (parts.length == 2 && "*".equals(parts[1])) {
            if (!isValidNamespace(parts[0])) {
                FMLLog.warning(
                        "[RiftFlux] Ignoring malformed small plate presser %s: %s", description, value);
                return null;
            }
            return new ItemSelector(parts[0].toLowerCase(Locale.ROOT));
        }

        // A bare name has always meant a vanilla item in this config. Preserve
        // that behavior when it resolves, but allow an otherwise unresolved
        // bare namespace as the convenient whole-mod form too.
        if (parts.length == 1 && isValidNamespace(value)) {
            RegistryReference vanillaReference = new RegistryReference("minecraft", value, OreDictionary.WILDCARD_VALUE);
            if (resolveItem(vanillaReference) == null) {
                return new ItemSelector(value.toLowerCase(Locale.ROOT));
            }
        }
        return null;
    }

    private static boolean isValidNamespace(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (!((character >= 'a' && character <= 'z')
                    || (character >= 'A' && character <= 'Z')
                    || (character >= '0' && character <= '9')
                    || character == '_' || character == '-' || character == '.')) {
                return false;
            }
        }
        return true;
    }

    private static void addUniqueSelector(List<ItemSelector> resolved, ItemSelector candidate) {
        for (ItemSelector existing : resolved) {
            if (existing.sameSelector(candidate)) {
                return;
            }
        }
        resolved.add(candidate);
    }

    private static boolean hasConfiguredValues(String[] configured) {
        if (configured == null) {
            return false;
        }
        for (String value : configured) {
            if (value == null) {
                continue;
            }
            for (String token : value.split(",")) {
                if (!token.trim().isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static List<CustomMapping> resolveCustomMappings(String[] configured) {
        List<CustomMapping> resolved = new ArrayList<CustomMapping>();
        if (configured == null) {
            return resolved;
        }

        for (String value : configured) {
            if (value == null) {
                continue;
            }
            for (String token : value.split(",")) {
                addCustomMapping(resolved, token);
            }
        }
        return resolved;
    }

    private static void addCustomMapping(List<CustomMapping> resolved, String rawValue) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (value.isEmpty()) {
            return;
        }

        String[] sides = value.split("\\|", -1);
        if (sides.length != 2) {
            FMLLog.warning("[RiftFlux] Ignoring malformed small plate presser custom mapping: %s", value);
            return;
        }

        RegistryReference inputReference = parseRegistryReference(sides[0], "custom mapping input block");
        RegistryReference outputReference = parseRegistryReference(sides[1], "custom mapping output item");
        if (inputReference == null || outputReference == null) {
            return;
        }

        Block inputBlock = GameRegistry.findBlock(inputReference.namespace, inputReference.name);
        Item inputItem = inputBlock == null ? null : Item.getItemFromBlock(inputBlock);
        if (inputBlock == null || inputItem == null || inputBlock == Blocks.air) {
            FMLLog.warning("[RiftFlux] Small plate presser custom mapping input block was not found: %s", sides[0]);
            return;
        }

        Item outputItem = resolveItem(outputReference);
        if (outputItem == null) {
            FMLLog.warning("[RiftFlux] Small plate presser custom mapping output item was not found: %s", sides[1]);
            return;
        }

        CustomMapping mapping = new CustomMapping(
                new PressingBlock(inputBlock, inputReference.metadata, inputItem),
                new ItemSelector(outputItem, outputReference.metadata));
        for (CustomMapping existing : resolved) {
            if (existing.overlapsInput(mapping)) {
                if (!existing.sameMapping(mapping)) {
                    FMLLog.warning(
                            "[RiftFlux] Ignoring overlapping small plate presser custom mapping; the first mapping is used: %s",
                            value);
                }
                return;
            }
        }
        resolved.add(mapping);
    }

    private static RegistryReference parseRegistryReference(String rawValue, String description) {
        String value = rawValue == null ? "" : rawValue.trim();
        if (value.isEmpty()) {
            return null;
        }

        String[] parts = value.split(":", -1);
        if (parts.length > 3 || (parts.length == 2 && parts[0].isEmpty())
                || (parts.length == 3 && (parts[0].isEmpty() || parts[1].isEmpty()))) {
            FMLLog.warning("[RiftFlux] Ignoring malformed small plate presser %s: %s", description, value);
            return null;
        }

        String namespace = parts.length == 1 ? "minecraft" : parts[0].toLowerCase(Locale.ROOT);
        String name = parts.length == 1 ? parts[0] : parts[1];
        int metadata = OreDictionary.WILDCARD_VALUE;
        if (parts.length == 3 && !parts[2].isEmpty() && !"*".equals(parts[2])) {
            try {
                metadata = Integer.parseInt(parts[2]);
            } catch (NumberFormatException e) {
                FMLLog.warning("[RiftFlux] Ignoring small plate presser %s with invalid metadata: %s", description, value);
                return null;
            }
        }
        return new RegistryReference(namespace, name, metadata);
    }

    private static Item resolveItem(RegistryReference reference) {
        Item item = GameRegistry.findItem(reference.namespace, reference.name);
        if (item != null) {
            return item;
        }
        Block block = GameRegistry.findBlock(reference.namespace, reference.name);
        return block == null ? null : Item.getItemFromBlock(block);
    }

    private static List<PressRecipe> discoverRecipes(
            List<PressingBlock> supports,
            List<ItemSelector> itemWhitelist,
            boolean itemWhitelistConfigured,
            List<ItemSelector> itemBlacklist,
            List<CustomMapping> customMappings) {
        List<PressRecipe> discovered = new ArrayList<PressRecipe>();
        if (supports.isEmpty()) {
            return discovered;
        }

        List<CustomMapping> activeCustomMappings = new ArrayList<CustomMapping>();
        for (CustomMapping mapping : customMappings) {
            if (isAllowedOutput(mapping.createOutput(ModConfig.smallPlatePresserOutputAmount),
                    itemWhitelist, itemWhitelistConfigured, itemBlacklist)) {
                activeCustomMappings.add(mapping);
            }
        }

        for (PressingBlock support : supports) {
            for (CustomMapping mapping : activeCustomMappings) {
                List<ItemStack> inputs = new ArrayList<ItemStack>(1);
                inputs.add(mapping.getInputStack());
                discovered.add(new PressRecipe(
                        inputs,
                        mapping.createOutput(ModConfig.smallPlatePresserOutputAmount),
                        support));
            }
        }

        List<String> blockOreNames = new ArrayList<String>();
        for (String oreName : OreDictionary.getOreNames()) {
            if (oreName != null && oreName.startsWith("block") && oreName.length() > "block".length()) {
                blockOreNames.add(oreName);
            }
        }
        Collections.sort(blockOreNames);

        for (String blockOreName : blockOreNames) {
            String material = blockOreName.substring("block".length());
            List<ItemStack> inputs = blockStacks(OreDictionary.getOres(blockOreName));
            inputs = removeCustomMappedInputs(inputs, activeCustomMappings);
            List<ItemStack> outputs = itemStacks(
                    OreDictionary.getOres("plate" + material),
                    ModConfig.smallPlatePresserOutputAmount,
                    itemWhitelist,
                    itemWhitelistConfigured,
                    itemBlacklist);
            if (inputs.isEmpty() || outputs.isEmpty()) {
                continue;
            }

            for (PressingBlock support : supports) {
                for (ItemStack output : outputs) {
                    discovered.add(new PressRecipe(inputs, output, support));
                }
            }
        }
        return discovered;
    }

    private static List<ItemStack> removeCustomMappedInputs(
            List<ItemStack> source, List<CustomMapping> customMappings) {
        if (customMappings.isEmpty()) {
            return source;
        }

        List<ItemStack> result = new ArrayList<ItemStack>(source.size());
        for (ItemStack input : source) {
            boolean mapped = false;
            for (CustomMapping mapping : customMappings) {
                if (mapping.matchesInput(input)) {
                    mapped = true;
                    break;
                }
            }
            if (!mapped) {
                result.add(input);
            }
        }
        return result;
    }

    private static List<ItemStack> blockStacks(List<ItemStack> source) {
        List<ItemStack> result = new ArrayList<ItemStack>();
        for (ItemStack stack : source) {
            if (stack == null || stack.getItem() == null
                    || Block.getBlockFromItem(stack.getItem()) == Blocks.air) {
                continue;
            }
            addUniqueStack(result, stack, 1);
        }
        return result;
    }

    private static List<ItemStack> itemStacks(
            List<ItemStack> source,
            int stackSize,
            List<ItemSelector> itemWhitelist,
            boolean itemWhitelistConfigured,
            List<ItemSelector> itemBlacklist) {
        List<ItemStack> result = new ArrayList<ItemStack>();
        for (ItemStack stack : source) {
            if (stack == null || stack.getItem() == null) {
                continue;
            }
            if (!isAllowedOutput(stack, itemWhitelist, itemWhitelistConfigured, itemBlacklist)) {
                continue;
            }
            addUniqueStack(result, stack, stackSize);
        }
        return result;
    }

    private static boolean isAllowedOutput(
            ItemStack stack,
            List<ItemSelector> itemWhitelist,
            boolean itemWhitelistConfigured,
            List<ItemSelector> itemBlacklist) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        for (ItemSelector selector : itemBlacklist) {
            if (selector.matches(stack)) {
                return false;
            }
        }
        if (!itemWhitelistConfigured) {
            return true;
        }
        for (ItemSelector selector : itemWhitelist) {
            if (selector.matches(stack)) {
                return true;
            }
        }
        return false;
    }

    private static void addUniqueStack(List<ItemStack> result, ItemStack source, int stackSize) {
        for (ItemStack existing : result) {
            if (OreDictionary.itemMatches(existing, source, false)) {
                return;
            }
        }
        ItemStack copy = source.copy();
        copy.stackSize = stackSize;
        result.add(copy);
    }

    private static final class RegistryReference {
        private final String namespace;
        private final String name;
        private final int metadata;

        private RegistryReference(String namespace, String name, int metadata) {
            this.namespace = namespace;
            this.name = name;
            this.metadata = metadata;
        }
    }

    private static final class ItemSelector {
        private final Item item;
        private final int metadata;
        private final String modId;

        private ItemSelector(Item item, int metadata) {
            this.item = item;
            this.metadata = metadata;
            this.modId = null;
        }

        private ItemSelector(String modId) {
            this.item = null;
            this.metadata = OreDictionary.WILDCARD_VALUE;
            this.modId = modId;
        }

        private boolean sameSelector(ItemSelector other) {
            return item == other.item
                    && metadata == other.metadata
                    && (modId == null ? other.modId == null : modId.equals(other.modId));
        }

        private boolean matches(ItemStack stack) {
            if (stack == null || stack.getItem() == null) {
                return false;
            }
            if (modId != null) {
                GameRegistry.UniqueIdentifier identifier = GameRegistry.findUniqueIdentifierFor(stack.getItem());
                return identifier != null && modId.equalsIgnoreCase(identifier.modId);
            }
            return stack != null
                    && stack.getItem() == item
                    && (metadata == OreDictionary.WILDCARD_VALUE || metadata == stack.getItemDamage());
        }
    }

    private static final class CustomMapping {
        private final PressingBlock input;
        private final ItemSelector output;

        private CustomMapping(PressingBlock input, ItemSelector output) {
            this.input = input;
            this.output = output;
        }

        private boolean sameMapping(CustomMapping other) {
            return input.block == other.input.block
                    && input.metadata == other.input.metadata
                    && output.sameSelector(other.output);
        }

        private boolean overlapsInput(CustomMapping other) {
            return input.block == other.input.block
                    && (input.metadata == OreDictionary.WILDCARD_VALUE
                    || other.input.metadata == OreDictionary.WILDCARD_VALUE
                    || input.metadata == other.input.metadata);
        }

        private boolean matchesInput(ItemStack stack) {
            return input.matches(stack);
        }

        private ItemStack getInputStack() {
            return new ItemStack(input.item, 1, input.metadata);
        }

        private ItemStack createOutput(int amount) {
            int metadata = output.metadata == OreDictionary.WILDCARD_VALUE ? 0 : output.metadata;
            return new ItemStack(output.item, amount, metadata);
        }
    }

    public static final class PressRecipe {
        private final List<ItemStack> inputs;
        private final ItemStack output;
        private final PressingBlock pressingBlock;

        private PressRecipe(List<ItemStack> inputs, ItemStack output, PressingBlock pressingBlock) {
            this.inputs = new ArrayList<ItemStack>(inputs.size());
            for (ItemStack input : inputs) {
                this.inputs.add(input.copy());
            }
            this.output = output.copy();
            this.pressingBlock = pressingBlock;
        }

        public List<ItemStack> getInputStacks() {
            List<ItemStack> copies = new ArrayList<ItemStack>(inputs.size());
            for (ItemStack input : inputs) {
                copies.add(input.copy());
            }
            return copies;
        }

        public ItemStack createOutput() {
            return output.copy();
        }

        public PressingBlock getPressingBlock() {
            return pressingBlock;
        }

        private boolean matchesInput(ItemStack input) {
            for (ItemStack candidate : inputs) {
                if (OreDictionary.itemMatches(candidate, input, false)) {
                    return true;
                }
            }
            return false;
        }
    }

    public static final class PressingBlock {
        private final Block block;
        private final int metadata;
        private final Item item;

        private PressingBlock(Block block, int metadata, Item item) {
            this.block = block;
            this.metadata = metadata;
            this.item = item;
        }

        public ItemStack getDisplayStack() {
            int displayMetadata = metadata == OreDictionary.WILDCARD_VALUE ? 0 : metadata;
            return new ItemStack(item, 1, displayMetadata);
        }

        private boolean matches(Block candidate, int candidateMetadata) {
            return block == candidate
                    && (metadata == OreDictionary.WILDCARD_VALUE || metadata == candidateMetadata);
        }

        private boolean matches(ItemStack candidate) {
            return candidate != null
                    && item == candidate.getItem()
                    && (metadata == OreDictionary.WILDCARD_VALUE || metadata == candidate.getItemDamage());
        }
    }
}
