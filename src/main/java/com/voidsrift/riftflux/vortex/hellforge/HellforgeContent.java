package com.voidsrift.riftflux.vortex.hellforge;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.terramine.ModelHellForge;
import com.voidsrift.riftflux.terramine.RenderTerraModelItem;
import com.voidsrift.riftflux.terramine.RenderTerraModelTileEntity;
import com.voidsrift.riftflux.vortex.item.ModItems;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import invmod.common.mod_Invasion;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;
import rpgInventory.block.te.MoldRecipes;
import rpgInventory.block.te.TEMold;

/** Vortex-owned Hellforge block, tile entity, and recipes. */
public final class HellforgeContent {
    public static final int GUI_ID = 15001;
    public static Block hellForgeBlock;

    private static boolean preInitialized;
    private static boolean clientInitialized;
    private static boolean recipesInitialized;

    private HellforgeContent() {
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;

        hellForgeBlock = new BlockHellForge();
        GameRegistry.registerBlock(hellForgeBlock, "hellforge");
        GameRegistry.registerTileEntity(TileEntityHellForge.class, Constants.MODID + ":hellforge");
    }

    @SideOnly(Side.CLIENT)
    public static void initClient() {
        if (clientInitialized || hellForgeBlock == null) {
            return;
        }
        clientInitialized = true;

        ResourceLocation texture = new ResourceLocation(Constants.MODID, "textures/models/hellforge.png");
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityHellForge.class,
                new RenderTerraModelTileEntity(texture, new ModelHellForge(), 90.0F, 270.0F, 180.0F, 0.0F)
        );
        MinecraftForgeClient.registerItemRenderer(
                Item.getItemFromBlock(hellForgeBlock),
                new RenderTerraModelItem(texture, new ModelHellForge(), 225.0F)
        );
    }

    /** Runs after RPGInventory's bootstrap, which clears its shared recipe lists. */
    public static void postInit() {
        if (recipesInitialized) {
            return;
        }
        recipesInitialized = true;

        Item riftFlux = mod_Invasion.itemRiftFlux;
        if (riftFlux == null) {
            return;
        }

        // Keep this Vortex recipe usable even when RPGInventory is disabled or its
        // configurable fuel list omits coal.
        TEMold.addFuelItem(Items.coal, 100);
        MoldRecipes.addCatalystItem(new ItemStack(riftFlux));
        MoldRecipes.addRecipe(
                new ItemStack(ModItems.ingotMold),
                new ItemStack(ModItems.starmetalLumps),
                new ItemStack(riftFlux),
                new ItemStack(ModItems.starmetalIngot)
        );
    }
}
