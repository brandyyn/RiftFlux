package com.voidsrift.riftflux.nei;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import codechicken.nei.api.IRecipeFilter;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.IRecipeHandler;
import codechicken.nei.NEIClientConfig;
import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.FMLLog;

import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.voidsrift.riftflux.bubblewand.BubbleWandContent;
import com.voidsrift.riftflux.bookpile.BookPileContent;
import com.voidsrift.riftflux.fishing.FishingCatalog;
import com.voidsrift.riftflux.fishing.FishingContent;
import com.voidsrift.riftflux.placeablegunpowder.PlaceableGunpowderContent;
import com.voidsrift.riftflux.glowstonedust.GlowstoneDustContent;
import com.voidsrift.riftflux.gravestone.GravestoneTypeGrouping;
import com.voidsrift.riftflux.inventorypets.InventoryPetsContent;
import com.voidsrift.riftflux.placeditem.PlacedItemContent;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.terramine.BlockSomariaBlock;
import com.voidsrift.riftflux.terraarts.TerraArtsContent;
import com.voidsrift.riftflux.vortex.block.ModBlocks;
import com.voidsrift.riftflux.vortex.hellforge.HellforgeContent;
import com.voidsrift.riftflux.pistonpress.SmallPlatePresserLogic;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.legacy.LegendGear;
import gravestone.core.GSBlock;
import de.sanandrew.mods.claysoldiers.util.RegistryBlocks;
import de.sanandrew.mods.claysoldiers.util.RegistryItems;
import terraWorld.terraArts.Common.Registry.BlockRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Optional.Interface(iface = "codechicken.nei.api.IConfigureNEI", modid = "NotEnoughItems")
public class NEIRiftFluxConfig implements IConfigureNEI {

    private static void addClaySoldiersStandardRecipeFilter() {
        API.addRecipeFilter(new IRecipeFilter.IRecipeFilterProvider() {
            @Override
            public IRecipeFilter getRecipeFilter() {
                return new IRecipeFilter() {
                    @Override
                    public boolean matches(IRecipeHandler handler, int recipeIndex) {
                        if (handler == null) {
                            return true;
                        }
                        String handlerClass = handler.getClass().getName();
                        if (!"codechicken.nei.recipe.ShapedRecipeHandler".equals(handlerClass)
                                && !"codechicken.nei.recipe.ShapelessRecipeHandler".equals(handlerClass)) {
                            return true;
                        }

                        PositionedStack out = handler.getResultStack(recipeIndex);
                        if (out == null || out.item == null) {
                            return true;
                        }
                        if (isClaySoldiersOutput(out.item)) {
                            return false;
                        }

                        // The shear-blade recombination recipe is the only Clay Soldiers recipe
                        // whose output is a vanilla item.
                        return out.item.getItem() != Items.shears
                                || !containsIngredient(handler.getIngredientStacks(recipeIndex), RegistryItems.shearBlade);
                    }
                };
            }
        });
    }

    private static boolean isClaySoldiersOutput(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item item = stack.getItem();
        return item == RegistryItems.dollSoldier
                || item == RegistryItems.dollBrick
                || item == RegistryItems.disruptor
                || item == RegistryItems.disruptorHardened
                || item == RegistryItems.shearBlade
                || item == RegistryItems.statDisplay
                || item == RegistryItems.dollHorseMount
                || item == RegistryItems.dollTurtleMount
                || item == RegistryItems.dollBunnyMount
                || item == RegistryItems.dollGeckoMount
                || item == Item.getItemFromBlock(RegistryBlocks.clayNexus);
    }

    private static boolean containsIngredient(List<PositionedStack> ingredients, Item item) {
        if (ingredients == null || item == null) {
            return false;
        }
        for (PositionedStack positioned : ingredients) {
            if (positioned == null || positioned.items == null) {
                continue;
            }
            for (ItemStack stack : positioned.items) {
                if (stack != null && stack.getItem() == item) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    @Optional.Method(modid = "NotEnoughItems")
    public void loadConfig() {
        if (cpw.mods.fml.common.Loader.isModLoaded("structurelib")
                && cpw.mods.fml.common.Loader.isModLoaded("blockrenderer6343")) {
            com.voidsrift.riftflux.nei.structures.StructurePreviews.register();
        }
        try {
            API.addSearchProvider(new ModuleSearchProvider());
            FMLLog.info("[RiftFlux] NEI module-name search provider registered.");
        } catch (Throwable t) {
            FMLLog.severe("[RiftFlux] Failed to register NEI module-name search provider: %s", t);
        }
        if (com.voidsrift.riftflux.ModConfig.fishingHideFromNEI
                && FishingContent.toontownFish != null) {
            try {
                for (int metadata = 0; metadata < FishingCatalog.size(); metadata++) {
                    API.hideItem(new ItemStack(FishingContent.toontownFish, 1, metadata));
                }
                FMLLog.info("[RiftFlux] Fishing fish NEI visibility config applied.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide fishing fish from NEI: %s", t);
            }
        }
        if (com.voidsrift.riftflux.ModConfig.inventoryPetsHideFromNEI
                || com.voidsrift.riftflux.ModConfig.inventoryPetsNEIBlacklist.length > 0) {
            try {
                for (Item item : InventoryPetsContent.getRegisteredPetItems()) {
                    if (isInventoryPetBlacklisted(item)
                            || (com.voidsrift.riftflux.ModConfig.inventoryPetsHideFromNEI
                            && !isInventoryPetWhitelisted(item))) {
                        API.hideItem(new ItemStack(item));
                    }
                }
                FMLLog.info("[RiftFlux] Inventory Pets NEI whitelist/blacklist applied.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to apply Inventory Pets NEI visibility config: %s", t);
            }
        }
        if (com.voidsrift.riftflux.ModConfig.enableRpgInventoryModule) {
            try {
                HellforgeNeiTheme.registerHandlerInfoListener();
                HellforgeNeiTheme.installHandlerInfo();
                RpgInventoryForgeRecipeHandler handler = new RpgInventoryForgeRecipeHandler();
                API.registerRecipeHandler(handler);
                API.registerUsageHandler(handler);
                if (HellforgeContent.hellForgeBlock != null) {
                    API.addRecipeCatalyst(new ItemStack(HellforgeContent.hellForgeBlock), handler);
                }
                FMLLog.info("[RiftFlux] NEI plugin loaded: RPGInventory Hellforge handler registered.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register RPGInventory Hellforge NEI handler: %s", t);
            }
        }
        if (com.voidsrift.riftflux.ModConfig.enableSmallPlatePresser) {
            try {
                SmallPlatePresserLogic.refresh();
                if (SmallPlatePresserLogic.hasRecipes()) {
                    SmallPlatePresserNeiTheme.registerHandlerInfoListener();
                    SmallPlatePresserNeiTheme.installHandlerInfo();
                    SmallPlatePresserRecipeHandler handler = new SmallPlatePresserRecipeHandler();
                    API.registerRecipeHandler(handler);
                    API.registerUsageHandler(handler);
                    API.addRecipeCatalyst(new ItemStack(Blocks.piston), handler);
                    FMLLog.info("[RiftFlux] NEI plugin loaded: small plate presser handler registered for pistons.");
                }
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register small plate presser NEI handler: %s", t);
            }
        }
        if (TerraArtsContent.isEnabled() && BlockRegistry.tt != null) {
            try {
                TerraArtsCombineryNeiTheme.registerHandlerInfoListener();
                TerraArtsCombineryNeiTheme.installHandlerInfo();
                TerraArtsCombineryRecipeHandler handler = new TerraArtsCombineryRecipeHandler();
                API.registerRecipeHandler(handler);
                API.registerUsageHandler(handler);
                API.addRecipeCatalyst(new ItemStack(BlockRegistry.tt), handler);
                FMLLog.info("[RiftFlux] NEI plugin loaded: Terra Arts Tinker's Table handler registered.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register Terra Arts Tinker's Table NEI handler: %s", t);
            }
        }
        if (com.voidsrift.riftflux.ModConfig.enableClaySoldiersModule) {
            try {
                ClaySoldiersRecipeHandler handler = new ClaySoldiersRecipeHandler();
                API.registerRecipeHandler(handler);
                API.registerUsageHandler(handler);
                NEIClientConfig.handlerOrdering.put(handler.getHandlerId(), -100);
                NEIClientConfig.handlerOrdering.put("codechicken.nei.recipe.InformationHandler", 100);
                addClaySoldiersStandardRecipeFilter();
                FMLLog.info("[RiftFlux] NEI plugin loaded: Clay Soldiers handler registered.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register Clay Soldiers NEI handler: %s", t);
            }
        }
        if (PlacedItemContent.placedItemBlock != null) {
            try {
                API.hideItem(new ItemStack(PlacedItemContent.placedItemBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide placed item block in NEI: %s", t);
            }
        }
        if (BubbleWandContent.bubbleBlower != null && BubbleWandContent.stasis != null) {
            try {
                List<ItemStack> variants = new ArrayList<ItemStack>();
                variants.add(new ItemStack(BubbleWandContent.bubbleBlower));
                ItemStack stasisBlower = new ItemStack(BubbleWandContent.bubbleBlower);
                stasisBlower.addEnchantment(BubbleWandContent.stasis, 1);
                variants.add(stasisBlower);
                API.setItemListEntries(BubbleWandContent.bubbleBlower, variants);
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register Bubble Blower NEI variants: %s", t);
            }
        }
        if (BookPileContent.bookPile != null) {
            try {
                API.hideItem(new ItemStack(BookPileContent.bookPile));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide internal book pile item in NEI: %s", t);
            }
        }
        if (PlaceableGunpowderContent.gunpowderBlock != null) {
            try {
                API.hideItem(new ItemStack(PlaceableGunpowderContent.gunpowderBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide placeable gunpowder block in NEI: %s", t);
            }
        }
        if (GlowstoneDustContent.glowstoneDustBlock != null) {
            try {
                API.hideItem(new ItemStack(GlowstoneDustContent.glowstoneDustBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide placeable glowstone dust block in NEI: %s", t);
            }
        }
        // Hide hidden Glow Carpet block-id variants; the base item places these randomly.
        for (int i = 1; i < ModBlocks.glowCarpets.length; ++i) {
            if (ModBlocks.glowCarpets[i] != null) {
                try {
                    API.hideItem(new ItemStack(ModBlocks.glowCarpets[i]));
                } catch (Throwable t) {
                    FMLLog.severe("[RiftFlux] Failed to hide Glow Carpet variant %d in NEI: %s", i, t);
                }
            }
        }
        if (TerrariaContent.iceRodBlock != null) {
            try {
                API.hideItem(new ItemStack(TerrariaContent.iceRodBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide temporary magic ice block in NEI: %s", t);
            }
        }
        if (TerrariaContent.somariaBlock != null) {
            try {
                List<ItemStack> variants = new ArrayList<ItemStack>();
                variants.add(new ItemStack(TerrariaContent.somariaBlock, 1, BlockSomariaBlock.PERMANENT_METADATA));
                API.setItemListEntries(Item.getItemFromBlock(TerrariaContent.somariaBlock), variants);
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to expose permanent Somaria Block in NEI: %s", t);
            }
        }
        if (LegendGear2.starPieceBlock != null) {
            try {
                API.hideItem(new ItemStack(LegendGear2.starPieceBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide placed star piece block in NEI: %s", t);
            }
        }
        if (LegendGear2.infusedStarPieceBlock != null) {
            try {
                API.hideItem(new ItemStack(LegendGear2.infusedStarPieceBlock));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide infused placed star piece block in NEI: %s", t);
            }
        }
        if (LegendGear.blockPedestalTech != null) {
            try {
                API.hideItem(new ItemStack(LegendGear.blockPedestalTech));
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to hide inserted sword pedestal block in NEI: %s", t);
            }
        }
        if (com.voidsrift.riftflux.ModConfig.enableGravestoneModule) {
            hideRedundantGravestoneVariants();
        }
        if (com.voidsrift.riftflux.fairylights.FairyLightsContent.isActive()) {
            try {
                FairyLightsRecipeHandler handler = new FairyLightsRecipeHandler();
                API.registerRecipeHandler(handler);
                API.registerUsageHandler(handler);
                if (com.voidsrift.riftflux.fairylights.FairyLights.fairyLights != null) {
                    API.addItemListEntry(new ItemStack(com.voidsrift.riftflux.fairylights.FairyLights.fairyLights));
                }
                if (com.voidsrift.riftflux.fairylights.FairyLights.light != null) {
                    ItemStack luxoBall = new ItemStack(
                            com.voidsrift.riftflux.fairylights.FairyLights.light,
                            1,
                            com.voidsrift.riftflux.fairylights.item.LightVariant.LUXO_BALL.ordinal());
                    luxoBall.setTagInfo("color", new net.minecraft.nbt.NBTTagInt(11));
                    API.addItemListEntry(luxoBall);
                }
                if (com.voidsrift.riftflux.fairylights.FairyLights.connectionFastener != null) {
                    API.hideItem(new ItemStack(com.voidsrift.riftflux.fairylights.FairyLights.connectionFastener));
                }
                if (com.voidsrift.riftflux.fairylights.FairyLights.fastenerFence != null) {
                    API.hideItem(new ItemStack(com.voidsrift.riftflux.fairylights.FairyLights.fastenerFence));
                }
                FMLLog.info("[RiftFlux] NEI plugin loaded: Fairy Lights handler and item entries registered.");
            } catch (Throwable t) {
                FMLLog.severe("[RiftFlux] Failed to register Fairy Lights NEI handler: %s", t);
            }
        }
    }

    private static boolean isInventoryPetWhitelisted(Item item) {
        return isInventoryPetListed(item, com.voidsrift.riftflux.ModConfig.inventoryPetsNEIWhitelist);
    }

    private static boolean isInventoryPetBlacklisted(Item item) {
        return isInventoryPetListed(item, com.voidsrift.riftflux.ModConfig.inventoryPetsNEIBlacklist);
    }

    private static boolean isInventoryPetListed(Item item, String[] configuredKeys) {
        if (item == null || configuredKeys == null) {
            return false;
        }
        for (String key : configuredKeys) {
            if (InventoryPetsContent.getItemByKey(key) == item) {
                return true;
            }
        }
        return false;
    }

    private static void hideRedundantGravestoneVariants() {
        if (GSBlock.invisibleWall != null) {
            API.hideItem(new ItemStack(GSBlock.invisibleWall));
        }
        showOnePerGravestoneFamily(GSBlock.graveStone);
        showOnePerGravestoneFamily(GSBlock.memorial);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void showOnePerGravestoneFamily(net.minecraft.block.Block block) {
        if (block == null) {
            return;
        }
        Item item = Item.getItemFromBlock(block);
        List variants = new ArrayList();
        block.getSubBlocks(item, block.getCreativeTabToDisplayOn(), variants);
        Set<String> visibleFamilies = new ObjectOpenHashSet<String>();
        List<ItemStack> visibleVariants = new ArrayList<ItemStack>();
        for (Object value : variants) {
            if (!(value instanceof ItemStack)) {
                continue;
            }
            ItemStack stack = (ItemStack)value;
            String family = GravestoneTypeGrouping.getFamily(stack);
            if (family != null && visibleFamilies.add(family)) {
                visibleVariants.add(stack);
            }
        }
        API.setItemListEntries(item, visibleVariants);
    }

    @Override
    public String getName() {
        return "RiftFlux NEI Plugin";
    }

    @Override
    public String getVersion() {
        return com.voidsrift.riftflux.Constants.VERSION;
    }
}
