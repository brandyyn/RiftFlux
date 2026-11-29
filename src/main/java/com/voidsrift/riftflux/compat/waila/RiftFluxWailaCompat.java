package com.voidsrift.riftflux.compat.waila;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import mcp.mobius.waila.api.IWailaRegistrar;
import net.nmccoy.legendgear.legacy.blocks.TileEntityJar;
import com.voidsrift.riftflux.bookpile.BlockBookPile;
import com.voidsrift.riftflux.bookpile.TileEntityBookPile;
import com.voidsrift.riftflux.terramine.BlockTerraMineChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineDarknessChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineDiamondChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineGoldChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineGemstoneChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineWoodChest;
import tk.nukeduck.hearts.block.BlockHeartCrystal;
import tk.nukeduck.hearts.block.BlockLantern;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;

public final class RiftFluxWailaCompat {
    private static final ClayJarWailaProvider CLAY_JAR_PROVIDER = new ClayJarWailaProvider();
    private static final BookPileWailaProvider BOOK_PILE_PROVIDER = new BookPileWailaProvider();
    private static final HeartWailaProvider HEART_PROVIDER = new HeartWailaProvider();
    private static final EntityPartWailaProvider ENTITY_PART_PROVIDER = new EntityPartWailaProvider();
    private static final TerraMineChestWailaProvider TERRA_MINE_CHEST_PROVIDER = new TerraMineChestWailaProvider();

    private RiftFluxWailaCompat() {
    }

    public static void register() {
        if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("Waila")) {
            return;
        }
        FMLInterModComms.sendMessage("Waila", "register", RiftFluxWailaCompat.class.getName() + ".callbackRegister");
    }

    public static void callbackRegister(IWailaRegistrar registrar) {
        registrar.registerOverrideEntityProvider(ENTITY_PART_PROVIDER, com.voidsrift.riftflux.aquaticabyss.entity.EntityBodyPart.class);
        registrar.registerBodyProvider(CLAY_JAR_PROVIDER, TileEntityJar.class);
        registrar.registerNBTProvider(CLAY_JAR_PROVIDER, TileEntityJar.class);
        registrar.registerStackProvider(BOOK_PILE_PROVIDER, BlockBookPile.class);
        if (com.voidsrift.riftflux.ModConfig.enableCarvablePumpkinsModule) {
            registrar.registerStackProvider(new PumpkinWailaProvider(), net.minecraft.block.BlockPumpkin.class);
        }
        registrar.registerStackProvider(HEART_PROVIDER, BlockHeartCrystal.class);
        registrar.registerStackProvider(HEART_PROVIDER, BlockLantern.class);
        if (FMLLaunchHandler.side() == Side.CLIENT) {
            registrar.registerStackProvider(new StarryOverlayWailaProvider(), net.minecraft.block.Block.class);
        }
        registrar.registerStackProvider(TERRA_MINE_CHEST_PROVIDER, BlockTerraMineChest.class);
        if (com.voidsrift.riftflux.deepresonance.DeepResonanceContent.isEnabled()) {
            DeepResonanceWailaProvider dr = new DeepResonanceWailaProvider();
            for (Class<?> tile : new Class<?>[] {com.voidsrift.riftflux.deepresonance.tile.TileCrystal.class,
                    com.voidsrift.riftflux.deepresonance.generator.TileGenerator.class,
                    com.voidsrift.riftflux.deepresonance.tile.TileTank.class}) {
                registrar.registerBodyProvider(dr, tile);
                registrar.registerNBTProvider(dr, tile);
            }
        }
        registrar.registerNBTProvider(HEART_PROVIDER, TileEntityHeartCrystal.class);
        registrar.registerNBTProvider(HEART_PROVIDER, TileEntityHeartLantern.class);
        registrar.registerNBTProvider(TERRA_MINE_CHEST_PROVIDER, TileEntityTerraMineWoodChest.class);
        registrar.registerNBTProvider(TERRA_MINE_CHEST_PROVIDER, TileEntityTerraMineGoldChest.class);
        registrar.registerNBTProvider(TERRA_MINE_CHEST_PROVIDER, TileEntityTerraMineDiamondChest.class);
        registrar.registerNBTProvider(TERRA_MINE_CHEST_PROVIDER, TileEntityTerraMineGemstoneChest.class);
        registrar.registerNBTProvider(TERRA_MINE_CHEST_PROVIDER, TileEntityTerraMineDarknessChest.class);
    }
}
