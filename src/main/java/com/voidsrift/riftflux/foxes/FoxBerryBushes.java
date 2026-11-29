package com.voidsrift.riftflux.foxes;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Et Futurum Requiem sweet berry bushes, which foxes harvest and are immune to. Resolved once; absent without EFR. */
final class FoxBerryBushes {
    private static final String BERRY_BUSH_DAMAGE = "sweetBerryBush";

    private static Block bush;
    private static Item berries;

    private FoxBerryBushes() {
    }

    static void resolve() {
        bush = GameRegistry.findBlock("etfuturum", "sweet_berry_bush");
        berries = GameRegistry.findItem("etfuturum", "sweet_berries");
        if (bush == null || berries == null) {
            bush = null;
            berries = null;
        }
    }

    static boolean isBush(World world, int x, int y, int z) {
        return bush != null && world.getBlock(x, y, z) == bush;
    }

    static boolean isRipeBush(World world, int x, int y, int z) {
        return isBush(world, x, y, z) && world.getBlockMetadata(x, y, z) >= 2;
    }

    static Item berries() {
        return berries;
    }

    static boolean isBerryBushDamage(DamageSource source) {
        return bush != null && BERRY_BUSH_DAMAGE.equals(source.damageType);
    }

    /** Block.dropBlockAsItem for an item stack (protected on Block): a scattered drop that respects doTileDrops. */
    static void dropBerries(World world, int x, int y, int z, ItemStack stack) {
        if (world.isRemote || !world.getGameRules().getGameRuleBooleanValue("doTileDrops")) {
            return;
        }
        float spread = 0.7F;
        double dx = world.rand.nextFloat() * spread + (1.0F - spread) * 0.5D;
        double dy = world.rand.nextFloat() * spread + (1.0F - spread) * 0.5D;
        double dz = world.rand.nextFloat() * spread + (1.0F - spread) * 0.5D;
        EntityItem item = new EntityItem(world, x + dx, y + dy, z + dz, stack);
        item.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(item);
    }
}
