package com.voidsrift.riftflux.kimchi;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.spawner.MonsterCageContent;
import com.voidsrift.riftflux.spawner.TileKimchiCage;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

public final class KimchiContent {
    private KimchiContent() {
    }

    public static void preInit() {
        if (ModConfig.enableKimchiModule) {
            RiftFluxEntityRegistry.registerModEntity(EntityKimchi.class, "Kimchi", riftflux.instance, 64, 3, true);
            GameRegistry.registerItem(new ItemKimchiSpawnEgg(), "kimchi_spawn_egg");
        }
    }

    @SideOnly(Side.CLIENT)
    public static void initClient() {
        if (ModConfig.enableKimchiModule) {
            RenderingRegistry.registerEntityRenderingHandler(EntityKimchi.class, new RenderKimchi());
            if (MonsterCageContent.monsterCage != null) {
                ClientRegistry.bindTileEntitySpecialRenderer(TileKimchiCage.class, new RenderKimchiCage());
                MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(MonsterCageContent.monsterCage),
                        new RenderKimchiCageItem());
            }
        }
    }
}
