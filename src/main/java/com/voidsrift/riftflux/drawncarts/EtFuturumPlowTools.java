package com.voidsrift.riftflux.drawncarts;

import com.voidsrift.riftflux.util.ModPresence;
import cpw.mods.fml.common.registry.GameRegistry;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Plow blades with shovels make Et Futurum Requiem dirt paths, and blades with axes strip logs, as shovels and axes do
 * in 1.18. Et Futurum does both in its right-click event handler (from the player's held item), which a plow blade
 * never fires, so its rules are applied here directly: a {@code shovel} tool on grass, dirt or mycelium with no solid
 * block above, and an {@code axe} tool on a block that {@code StrippedLogRegistry} maps.
 *
 * <p>Et Futurum is not on the compile classpath and the pack's 2.6 build differs from 3.0, so the registry lookup is
 * resolved once, at load complete, into typed method handles (2.6 returns {@code RegistryMapping.getObject()}, 3.0
 * {@code BlockMetaPair.get()}). Without Et Futurum, or without its paths or stripped logs, the hooks stay off.</p>
 */
public final class EtFuturumPlowTools {
    private static final String FLATTEN_SOUND = "minecraft_1.21:item.shovel.flatten";
    private static final String STRIP_SOUND = "minecraft_1.21:item.axe.strip";

    private static Block grassPath;
    private static MethodHandle getLog;
    private static MethodHandle mappingBlock;
    private static MethodHandle mappingMeta;

    private EtFuturumPlowTools() {
    }

    static void resolve() {
        if (!ModPresence.isLoaded("etfuturum")) {
            return;
        }
        grassPath = GameRegistry.findBlock("etfuturum", "grass_path");
        try {
            Class<?> registry = Class.forName("ganymedes01.etfuturum.api.StrippedLogRegistry", false,
                    EtFuturumPlowTools.class.getClassLoader());
            Method lookup = registry.getMethod("getLog", Block.class, int.class);
            Class<?> mapping = lookup.getReturnType();
            Method block = findMethod(mapping, "getObject", "get");
            Method meta = mapping.getMethod("getMeta");
            MethodHandles.Lookup handles = MethodHandles.publicLookup();
            getLog = handles.unreflect(lookup).asType(MethodType.methodType(Object.class, Block.class, int.class));
            mappingBlock = handles.unreflect(block).asType(MethodType.methodType(Object.class, Object.class));
            mappingMeta = handles.unreflect(meta).asType(MethodType.methodType(int.class, Object.class));
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException absent) {
            // This Et Futurum build has no stripped-log API: axes on the plow do nothing, as without the mod.
            getLog = null;
            mappingBlock = null;
            mappingMeta = null;
        }
    }

    private static Method findMethod(Class<?> type, String first, String second) throws NoSuchMethodException {
        try {
            return type.getMethod(first);
        } catch (NoSuchMethodException older) {
            return type.getMethod(second);
        }
    }

    /**
     * Applies a shovel or axe blade to {@code x, y, z}. Returns true when it handled the tool class, whether or not
     * the block changed, so the caller does not fall back to the item's own use.
     */
    public static boolean apply(ItemStack tool, EntityPlayer player, World world, int x, int y, int z) {
        Set<String> classes = tool.getItem().getToolClasses(tool);
        if (classes.contains("shovel")) {
            flatten(tool, player, world, x, y, z);
            return true;
        }
        if (classes.contains("axe")) {
            strip(tool, player, world, x, y, z);
            return true;
        }
        return false;
    }

    private static void flatten(ItemStack tool, EntityPlayer player, World world, int x, int y, int z) {
        if (grassPath == null || !player.canPlayerEdit(x, y, z, 1, tool)
                || world.getBlock(x, y + 1, z).getMaterial().isSolid()) {
            return;
        }
        Block block = world.getBlock(x, y, z);
        if (block != Blocks.grass && block != Blocks.dirt && block != Blocks.mycelium) {
            return;
        }
        world.setBlock(x, y, z, grassPath);
        tool.damageItem(1, player);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FLATTEN_SOUND, 1.0F, 1.0F);
    }

    private static void strip(ItemStack tool, EntityPlayer player, World world, int x, int y, int z) {
        if (getLog == null || !player.canPlayerEdit(x, y, z, 1, tool)) {
            return;
        }
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        try {
            Object stripped = getLog.invokeExact(block, meta % 4);
            if (stripped == null) {
                return;
            }
            Block to = (Block) (Object) mappingBlock.invokeExact(stripped);
            int toMeta = (int) mappingMeta.invokeExact(stripped);
            world.setBlock(x, y, z, to, toMeta + meta / 4 * 4, 2);
        } catch (Throwable failure) {
            throw new IllegalStateException("Et Futurum stripped-log API invocation failed", failure);
        }
        tool.damageItem(1, player);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, STRIP_SOUND, 1.0F, 0.8F);
    }
}
