package com.voidsrift.riftflux.nei.structures;

import blockrenderer6343.integration.nei.GuiMultiblockHandler;
import blockrenderer6343.integration.nei.MultiblockHandler;
import codechicken.nei.api.API;
import codechicken.nei.recipe.GuiRecipeTab;
import codechicken.nei.recipe.HandlerInfo;
import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.constructable.IConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.structure.StructureUtility;
import com.voidsrift.riftflux.occultwhispers.OccultWhispersConfig;
import com.voidsrift.riftflux.occultwhispers.OccultStructurePreviews;
import it.unimi.dsi.fastutil.ints.Int2CharOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** Client-only bridge. Its caller checks both libraries and NEI before loading this class. */
public final class StructurePreviews {
    private static boolean registered;
    private final List<Preview> entries = new ArrayList<>();
    private final Map<Item, Int2ObjectOpenHashMap<ObjectSet<IConstructable>>> byItem = new IdentityHashMap<>();

    private StructurePreviews() {}

    public static void register() {
        if (registered) return;
        StructurePreviews catalogue = new StructurePreviews();
        if (OccultWhispersConfig.enabled()) OccultStructurePreviews.register(catalogue);
        OtherStructurePreviews.register(catalogue);
        if (catalogue.entries.isEmpty()) return;
        Handler handler = new Handler(catalogue);
        HandlerInfo info = new HandlerInfo.Builder(Handler.class, "RiftFlux", "riftflux")
                .setDisplayStack(new ItemStack(StructureLibAPI.getDefaultHologramItem()))
                .setHeight(168).setAllowOverflowX(true).setAllowOverflowY(true)
                .setMultipleWidgetsAllowed(false).setMaxRecipesPerPage(1).setShiftY(6).build();
        GuiRecipeTab.handlerMap.put(handler.getHandlerId(), info);
        API.registerRecipeHandler(handler);
        API.registerUsageHandler(handler);
        registered = true;
    }

    public void add(String id, ItemStack entry, Layout layout, ItemStack... links) {
        Preview preview = new Preview(id, entry, layout);
        entries.add(preview);
        index(entry, preview);
        for (ItemStack link : links) index(link, preview);
    }

    private void index(ItemStack stack, Preview preview) {
        Int2ObjectOpenHashMap<ObjectSet<IConstructable>> metadata = byItem.computeIfAbsent(stack.getItem(),
                item -> new Int2ObjectOpenHashMap<>());
        int meta = stack.getItemDamage();
        ObjectSet<IConstructable> results = metadata.get(meta);
        if (results == null) {
            results = new ObjectLinkedOpenHashSet<>();
            metadata.put(meta, results);
        }
        results.add(preview);
    }

    public static final class Layout {
        private final List<Cell> cells = new ArrayList<>();

        public Layout block(int x, int y, int z, Block block) { return block(x, y, z, block, 0); }

        public Layout block(int x, int y, int z, Block block, int meta) {
            cells.add(new Cell(x, y, z, block, meta));
            return this;
        }

        public Layout ring(int y, Block block, int[] offsets) {
            for (int i = 0; i < offsets.length; i += 2) block(offsets[i], y, offsets[i + 1], block);
            return this;
        }

        public Layout floor(int x1, int x2, int y, int z1, int z2, Block block) {
            for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) block(x, y, z, block);
            return this;
        }
    }

    private static final class Cell {
        final int x, y, z, meta;
        final Block block;

        Cell(int x, int y, int z, Block block, int meta) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.block = block;
            this.meta = meta;
        }
    }

    private static final class Preview implements IConstructable {
        final String translation;
        final ItemStack stack;
        final IStructureDefinition<Preview> definition;
        final int offsetX, offsetY, offsetZ;

        Preview(String id, ItemStack stack, Layout layout) {
            translation = "structure.riftflux." + id;
            this.stack = stack;
            int minX = 0, minY = 0, minZ = 0, maxX = 0, maxY = 0, maxZ = 0;
            for (Cell cell : layout.cells) {
                minX = Math.min(minX, cell.x);
                minY = Math.min(minY, cell.y);
                minZ = Math.min(minZ, cell.z);
                maxX = Math.max(maxX, cell.x);
                maxY = Math.max(maxY, cell.y);
                maxZ = Math.max(maxZ, cell.z);
            }
            offsetX = -minX;
            offsetY = maxY;
            offsetZ = -minZ;
            char[][][] cells = new char[maxZ - minZ + 1][maxY - minY + 1][maxX - minX + 1];
            for (char[][] plane : cells) for (char[] row : plane) Arrays.fill(row, ' ');
            StructureDefinition.Builder<Preview> definition = IStructureDefinition.builder();
            Map<Block, Int2CharOpenHashMap> palette = new IdentityHashMap<>();
            char next = 'A';
            for (Cell cell : layout.cells) {
                Int2CharOpenHashMap variants = palette.computeIfAbsent(cell.block, block -> new Int2CharOpenHashMap());
                char glyph = variants.get(cell.meta);
                if (glyph == 0) {
                    glyph = next++;
                    variants.put(cell.meta, glyph);
                    definition.addElement(glyph, StructureUtility.ofBlock(cell.block, cell.meta));
                }
                cells[cell.z - minZ][maxY - cell.y][cell.x - minX] = glyph;
            }
            String[][] shape = new String[cells.length][cells[0].length];
            for (int z = 0; z < cells.length; z++) for (int y = 0; y < cells[z].length; y++) {
                shape[z][y] = new String(cells[z][y]);
            }
            this.definition = definition.addShape("preview", shape).build();
        }

        @Override public IStructureDefinition<Preview> getStructureDefinition() { return definition; }

        @Override public String[] getStructureDescription(ItemStack trigger) {
            return StatCollector.translateToLocal(translation + ".how").split("\\|");
        }

        // This entry is never attached to a TileEntity or exposed as a world construction tool.
        @Override public void construct(ItemStack trigger, boolean hintsOnly) {}
    }

    private static final class Handler extends MultiblockHandler {
        private final StructurePreviews catalogue;

        Handler(StructurePreviews catalogue) {
            super(new PreviewGui());
            this.catalogue = catalogue;
        }

        @Override public Handler newInstance() { return new Handler(catalogue); }
        @Override public String getOverlayIdentifier() { return "riftflux.multiblocks"; }
        @Override public void loadCraftingRecipes(String outputId, Object... args) {
            super.loadCraftingRecipes(getOverlayIdentifier().equals(outputId) ? "all" : outputId, args);
        }
        @Override public String getRecipeTabName() { return StatCollector.translateToLocal("structure.riftflux.category"); }
        @Override public ItemStack getConstructableStack(IConstructable controller) { return ((Preview) controller).stack; }
        @Override protected IConstructable[] getAllMultiblocks() { return catalogue.entries.toArray(new IConstructable[0]); }

        @Override protected ObjectSet<IConstructable> tryLoadingMultiblocks(ItemStack query) {
            Int2ObjectOpenHashMap<ObjectSet<IConstructable>> options = catalogue.byItem.get(query.getItem());
            if (options == null) return ObjectSets.emptySet();
            ObjectSet<IConstructable> result = options.get(query.getItemDamage());
            return result == null ? ObjectSets.emptySet() : result;
        }
    }

    private static final class PreviewGui extends GuiMultiblockHandler {
        @Override protected void placeMultiblock() {
            Preview preview = (Preview) renderingController;
            // Layout coordinates are world east/up/south. The north-facing StructureLib basis mirrors east-west.
            preview.definition.build(preview, getBuildTriggerStack(), "preview", renderer.world, ExtendedFacing.NORTH_NORMAL_HORIZONTAL,
                    MB_PLACE_POS.x, MB_PLACE_POS.y, MB_PLACE_POS.z, preview.offsetX, preview.offsetY, preview.offsetZ);
            renderer.world.updateEntitiesForNEI();
        }

        @Override protected void initGui() {
            super.initGui();
            net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            List<String> wrapped = new ArrayList<>();
            for (String line : renderingController.getStructureDescription(null)) {
                wrapped.addAll(font.listFormattedStringToWidth(line, 210));
            }
            String how = StatCollector.translateToLocal("structure.riftflux.help");
            GuiButton instructions = addButtonInRow(how).setTooltip(String.join("\n", wrapped));
            int extraWidth = Math.max(0, font.getStringWidth(how) + 10 - instructions.width);
            instructions.xPosition -= extraWidth;
            instructions.width += extraWidth;
        }

        @Override protected String getMultiblockName() {
            return StatCollector.translateToLocal(renderingController == null ? "structure.riftflux.category"
                    : ((Preview) renderingController).translation + ".name");
        }
    }
}
