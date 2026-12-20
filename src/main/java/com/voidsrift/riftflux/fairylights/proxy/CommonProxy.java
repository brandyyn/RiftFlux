package com.voidsrift.riftflux.fairylights.proxy;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastener;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastenerFence;
import com.voidsrift.riftflux.fairylights.config.Configurator;
import com.voidsrift.riftflux.fairylights.creativetabs.CreativeTabsFairyLights;
import com.voidsrift.riftflux.fairylights.eggs.Jingle;
import com.voidsrift.riftflux.fairylights.item.ItemConnectionFairyLights;
import com.voidsrift.riftflux.fairylights.item.ItemConnectionGarland;
import com.voidsrift.riftflux.fairylights.item.ItemConnectionTinsel;
import com.voidsrift.riftflux.fairylights.item.ItemLegacySupportFairyLightsFastener;
import com.voidsrift.riftflux.fairylights.item.ItemLight;
import com.voidsrift.riftflux.fairylights.item.LightVariant;
import com.voidsrift.riftflux.fairylights.item.crafting.RecipeDyeColorNBT;
import com.voidsrift.riftflux.fairylights.item.crafting.RecipeFairyLights;
import com.voidsrift.riftflux.fairylights.network.FLNetworkManager;
import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import com.voidsrift.riftflux.fairylights.util.CalendarEvent;
import com.voidsrift.riftflux.fairylights.world.TickHandler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.RecipeSorter.Category;
import net.minecraftforge.oredict.ShapedOreRecipe;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

public class CommonProxy {
    private static final List<RecipeDyeColorNBT> DYE_RECIPES = new ArrayList<RecipeDyeColorNBT>();

    public static List<RecipeDyeColorNBT> getRegisteredDyeRecipes() {
        return Collections.unmodifiableList(DYE_RECIPES);
    }

    public float getCatenaryOffset(EntityPlayer player) {
        return 0;
    }

    public ItemStack getFairyLightsFastenerPickBlock(MovingObjectPosition target, World world, int x, int y, int z, BlockConnectionFastener block) {
        return null;
    }

    public void initGUI() {
        FairyLights.fairyLightsTab = new CreativeTabsFairyLights();
    }

    public void initBlocks() {
        FairyLights.connectionFastener = (BlockConnectionFastener) registerFairyLight(new BlockConnectionFastener(), "fairy_lights_fastener");
        FairyLights.fastenerFence = (BlockConnectionFastenerFence) registerFairyLight(new BlockConnectionFastenerFence(), "fairy_lights_fence");
    }

    public void initItems() {
        FairyLights.light = registerItem(new ItemLight(), "light");
        FairyLights.fairyLights = registerItem(new ItemConnectionFairyLights(), "fairy_lights");
        FairyLights.garland = registerItem(new ItemConnectionGarland(), "garland");
        FairyLights.tinsel = registerItem(new ItemConnectionTinsel(), "tinsel");
    }

    public void initCrafting() {
        LightVariant.initCraftingResults();
        DYE_RECIPES.clear();

        GameRegistry.addRecipe(new RecipeFairyLights());
        LightVariant[] variants = LightVariant.all();
        for (int i = 0; i < variants.length; i++) {
            LightVariant variant = variants[i];
            RecipeDyeColorNBT recipe = new RecipeDyeColorNBT(variant.getCraftingResult(), variant.getCraftingRecipe());
            DYE_RECIPES.add(recipe);
            GameRegistry.addRecipe(recipe);
        }
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(FairyLights.garland, 2), "I-I", 'I', "ingotIron", '-', Item.getItemFromBlock(Blocks.vine)));
        RecipeDyeColorNBT tinselRecipe = new RecipeDyeColorNBT(
                new ItemStack(FairyLights.tinsel, 2),
                new Object[] { " P ", "I-I", " D ", 'P', Items.paper, 'I', "ingotIron", '-', Items.string, 'D', "dye" });
        DYE_RECIPES.add(tinselRecipe);
        GameRegistry.addRecipe(tinselRecipe);
        RecipeSorter.register(FairyLights.MODID + ":fairy_lights", RecipeFairyLights.class, Category.SHAPED, "after:minecraft:shaped");
        RecipeSorter.register(FairyLights.MODID + ":dye_color_nbt", RecipeDyeColorNBT.class, Category.SHAPED, "after:minecraft:shaped");
    }

    public void initEggs() {
        Calendar now = Calendar.getInstance();
        GregorianCalendar upcomingChristmas = new GregorianCalendar(now.get(Calendar.YEAR), 11, 24);
        if (now.after(upcomingChristmas)) {
            upcomingChristmas.add(Calendar.YEAR, 1);
        }
        FairyLights.christmas = new CalendarEvent(upcomingChristmas);
        FairyLights.christmas.setLengthDays(3);
        Jingle.initJingles(Configurator.jingles);
    }

    public void initEntities() {
        GameRegistry.registerTileEntity(TileEntityConnectionFastener.class, "fairyLightsFastener");
    }

    public void initHandlers() {
        TickHandler tickHandler = new TickHandler();
        FMLCommonHandler.instance().bus().register(tickHandler);
        MinecraftForge.EVENT_BUS.register(tickHandler);
    }

    public void initNetwork() {
        FairyLights.networkManager = new FLNetworkManager(FairyLights.MODID);
    }

    public void initRenders() {
    }

    private Block registerFairyLight(Block block, String name) {
        GameRegistry.registerBlock(block, ItemLegacySupportFairyLightsFastener.class, name);
        return block.setBlockName(name);
    }

    @SuppressWarnings("unchecked")
    private <T extends Item> T registerItem(T item, String name) {
        GameRegistry.registerItem(item, name);
        return (T) item.setUnlocalizedName(name);
    }
}
