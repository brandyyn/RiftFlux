package com.voidsrift.riftflux.carvablepumpkins;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;

public final class CarvablePumpkinsContent {
    public static int renderId = 0;
    public static SimpleNetworkWrapper network;
    public static Block pumpkin;
    private static final List<ItemRule> CARVING = new ArrayList<ItemRule>();
    private static final List<ItemRule> LIGHTING = new ArrayList<ItemRule>();
    // Weak keys must not keep disconnected players or their worlds alive.
    private static final WeakHashMap<EntityPlayer, EditSession> EDITORS = new WeakHashMap<EntityPlayer, EditSession>();
    private CarvablePumpkinsContent() {}
    public static void preInit() {
        if (!ModConfig.enableCarvablePumpkinsModule) return;
        pumpkin = Blocks.pumpkin;
        GameRegistry.registerTileEntity(TileEntityCarvablePumpkin.class, "riftflux:carvable_pumpkin");
    }

    public static void init() {
        if (!ModConfig.enableCarvablePumpkinsModule) return;
        network = NetworkRegistry.INSTANCE.newSimpleChannel("RFCarvePumpkin");
        network.registerMessage(PumpkinFacePacket.Handler.class, PumpkinFacePacket.class, 0, Side.SERVER);
        network.registerMessage(PumpkinOpenPacket.Handler.class, PumpkinOpenPacket.class, 1, Side.CLIENT);
        network.registerMessage(PumpkinEditorClosePacket.Handler.class, PumpkinEditorClosePacket.class, 2, Side.SERVER);
        network.registerMessage(PumpkinPresetEditPacket.Handler.class, PumpkinPresetEditPacket.class, 3, Side.SERVER);
        // Lit pumpkins must unlight before vanilla-style single-pumpkin seed
        // recipes can match the same input after Forge sorts all recipes.
        RecipeSorter.register("riftflux:unlight_pumpkin",RecipeUnlightPumpkin.class,RecipeSorter.Category.SHAPELESS,"before:minecraft:shapeless");
        GameRegistry.addRecipe(new RecipeUnlightPumpkin());
    }

    public static void postInit() {
        if (!ModConfig.enableCarvablePumpkinsModule) return;
        resolve(ModConfig.pumpkinCarvingItems, CARVING);
        resolve(ModConfig.pumpkinLightingItems, LIGHTING);
    }

    private static void resolve(String[] entries, List<ItemRule> target) {
        target.clear();
        for (String raw : entries) {
            String id = raw.trim();
            if (id.isEmpty() || id.startsWith("#")) continue;
            int meta = -1;
            int at = id.lastIndexOf('@');
            if (at >= 0) {
                String value = id.substring(at + 1);
                id = id.substring(0, at);
                if (!value.equals("*")) {
                    try { meta = Integer.parseInt(value); }
                    catch (NumberFormatException ex) { FMLLog.warning("[Carvable Pumpkins] Invalid item: %s", raw); continue; }
                    if (meta < 0 || meta > 32767) { FMLLog.warning("[Carvable Pumpkins] Invalid metadata: %s", raw); continue; }
                }
            }
            int colon = id.indexOf(':');
            Item item = colon <= 0 ? null : GameRegistry.findItem(id.substring(0, colon), id.substring(colon + 1));
            // Integrated Gravestone uses RiftFlux's registry namespace.
            if (id.equals("gravestone:Chisel") && ModConfig.enableGravestoneModule) item = gravestone.core.GSItem.chisel;
            if (item == null) FMLLog.warning("[Carvable Pumpkins] Unknown item: %s", raw);
            else target.add(new ItemRule(item, meta));
        }
    }

    public static boolean canCarve(ItemStack held) { return matches(held, CARVING); }
    public static boolean canInteract(ItemStack held) {
        return canCarve(held) || matches(held,LIGHTING)
                || (held!=null && ModItems.glintRune!=null && held.getItem()==ModItems.glintRune);
    }
    private static boolean matches(ItemStack held, List<ItemRule> rules) {
        if (held == null) return false;
        for (ItemRule rule : rules) if (held.getItem() == rule.item && (rule.meta < 0 || rule.meta == held.getItemDamage())) return true;
        return false;
    }
    public static boolean isPumpkin(Block block) { return pumpkin != null && block == pumpkin; }
    public static TileEntityCarvablePumpkin tile(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityCarvablePumpkin) return (TileEntityCarvablePumpkin) tile;
        return null;
    }
    public static boolean activate(World world, int x, int y, int z, EntityPlayer player, int side) {
        if (side < 2 || side > 5) return false;
        ItemStack held = player.getCurrentEquippedItem();
        boolean carving = canCarve(held);
        boolean lighting = matches(held, LIGHTING);
        boolean rune = held != null && ModItems.glintRune != null && held.getItem() == ModItems.glintRune
                && held.getItemDamage() >= 0 && held.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
        if (!carving && !lighting && !rune) return false;
        if (!player.canPlayerEdit(x, y, z, side, held) || !world.canMineBlock(player, x, y, z)) return false;
        // Client activation must succeed so vanilla sends C08 to the server.
        // Only the server opens an editor, after Forge's protection hooks ran.
        if (world.isRemote) return true;
        TileEntityCarvablePumpkin tile = tile(world, x, y, z);
        if (tile == null) return false;
        if (carving) {
            EDITORS.put(player, new EditSession(world.provider.dimensionId, x, y, z, side, world.getTotalWorldTime() + 36000, tile));
            network.sendTo(new PumpkinOpenPacket(tile, side, PumpkinUserPresets.load(player)), (EntityPlayerMP)player);
            return true;
        }
        boolean changed = false;
        if (rune && tile.data.lit) {
            int tint = held.getItemDamage() == GlintRuneColors.BLANK_RUNE_METADATA ? -1 : GlintRuneColors.getRgb(held.getItemDamage());
            if (tile.data.tint != tint) { tile.data.tint = tint; changed = true; }
        } else if (lighting && !tile.data.lit) {
            tile.data.lit = true;
            changed = true;
        }
        if (changed) {
            tile.changed();
            if (!player.capabilities.isCreativeMode && --held.stackSize == 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        return true;
    }
    private static final class ItemRule {
        final Item item; final int meta;
        ItemRule(Item item, int meta) { this.item = item; this.meta = meta; }
    }
    public static boolean updateEditor(EntityPlayer player, int x, int y, int z, int side, TileEntityCarvablePumpkin tile) {
        EditSession session = EDITORS.get(player);
        boolean allowed = session != null && session.dimension == player.worldObj.provider.dimensionId
                && session.x == x && session.y == y && session.z == z && session.side == side
                && session.tile.get() == tile
                && player.worldObj.getTotalWorldTime() <= session.deadline;
        if (allowed) {
            session.deadline = player.worldObj.getTotalWorldTime() + 36000;
            if (!session.charged) {
                session.charged = true;
                player.getCurrentEquippedItem().damageItem(1, player);
            }
        }
        return allowed;
    }
    public static void closeEditor(EntityPlayer player, int x, int y, int z, int side) {
        EditSession session = EDITORS.get(player);
        if (session != null && session.x == x && session.y == y && session.z == z && session.side == side) EDITORS.remove(player);
    }
    private static final class EditSession {
        final int dimension, x, y, z, side;
        long deadline;
        boolean charged;
        final WeakReference<TileEntityCarvablePumpkin> tile;
        EditSession(int dimension, int x, int y, int z, int side, long deadline, TileEntityCarvablePumpkin tile) {
            this.dimension = dimension; this.x = x; this.y = y; this.z = z; this.side = side; this.deadline = deadline;
            this.tile = new WeakReference<TileEntityCarvablePumpkin>(tile);
        }
    }
}
