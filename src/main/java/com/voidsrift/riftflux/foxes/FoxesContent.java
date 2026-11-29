package com.voidsrift.riftflux.foxes;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

/** Foxes module (ported from D-Mod): the 1.16 fox as a natural spawn, a breedable and tameable roster pet. */
public final class FoxesContent {
    public static Item foxSpawnEgg;

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private FoxesContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableFoxesModule;
    }

    public static void preInit() {
        if (preInited) {
            return;
        }
        preInited = true;
        if (!isEnabled()) {
            return;
        }
        foxSpawnEgg = new ItemFoxSpawnEgg();
        GameRegistry.registerItem(foxSpawnEgg, "fox_spawn_egg");
        // A global name and ID as well, for NBT and ghost pet respawns (as for ferrets); no vanilla egg entry.
        EntityRegistry.registerGlobalEntityID(EntityFox.class, "riftflux.Fox", EntityRegistry.findGlobalUniqueEntityId());
        RiftFluxEntityRegistry.registerModEntity(EntityFox.class, "Fox", riftflux.instance, 64, 1, true);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }
        FoxConfig.resolve();
        FoxBerryBushes.resolve();
        if (ModConfig.foxSpawnWeight > 0) {
            BiomeGenBase[] biomes = coniferousBiomes();
            if (biomes.length > 0) {
                EntityRegistry.addSpawn(EntityFox.class, ModConfig.foxSpawnWeight, 2, 4, EnumCreatureType.creature, biomes);
            }
        }
        MinecraftForge.EVENT_BUS.register(new FoxesContent.Events());
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;
        if (!isEnabled()) {
            return;
        }
        RenderingRegistry.registerEntityRenderingHandler(EntityFox.class,
                new com.voidsrift.riftflux.foxes.client.RenderFox(new com.voidsrift.riftflux.foxes.client.ModelFox(), 0.4F));
    }

    /** Coniferous biomes and their mutated (M) variants. */
    private static BiomeGenBase[] coniferousBiomes() {
        BiomeGenBase[] all = BiomeGenBase.getBiomeGenArray();
        List<BiomeGenBase> out = new ArrayList<BiomeGenBase>();
        for (int i = 0; i < all.length; i++) {
            BiomeGenBase biome = all[i];
            if (biome != null && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.CONIFEROUS)) {
                out.add(biome);
                if (i + 128 < all.length && biome.isEqualTo(all[i + 128]) && all[i + 128] != null) {
                    out.add(all[i + 128]);
                }
            }
        }
        return out.toArray(new BiomeGenBase[0]);
    }

    /** Sends a fox's changed state to every player tracking it. */
    static void sendState(EntityFox fox) {
        if (fox.worldObj instanceof WorldServer) {
            ((WorldServer) fox.worldObj).getEntityTracker().func_151247_a(fox, RFNetwork.CH.getPacketFrom(new MsgFoxState(fox)));
        }
    }

    public static final class Events {
        /** Foxes get an extra chicken drop per looting level (rolled 0..looting). */
        @SubscribeEvent
        public void onLivingDrops(LivingDropsEvent event) {
            if (!(event.entityLiving instanceof EntityChicken) || !(event.source.getEntity() instanceof EntityFox)) {
                return;
            }
            int looting = ((EntityFox) event.source.getEntity()).getLootingLevel();
            int extra = event.entityLiving.getRNG().nextInt(1 + looting);
            if (extra == 0) {
                return;
            }
            for (EntityItem drop : event.drops) {
                Item item = drop.getEntityItem().getItem();
                if (item == Items.cooked_chicken || item == Items.chicken) {
                    drop.getEntityItem().stackSize += extra;
                }
            }
        }
    }
}
