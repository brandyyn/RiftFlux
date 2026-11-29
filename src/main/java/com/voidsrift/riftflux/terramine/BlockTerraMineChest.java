package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.bookpile.BookPilePlacement;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
import terraWorld.terraArts.Common.Block.BlockTAChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Utils.TAConfig;

/**
 * Terramine's chest appearance on top of the fixed, key-gated TerraArts
 * chest behavior.  The implementation is local so disabling TerraArts does
 * not leave the block trying to open a GUI through a null legacy mod object.
 */
public final class BlockTerraMineChest extends BlockTAChest {
    // Resource identifiers are immutable; all five tiers share these instances.
    private static final ResourceLocation[] MODEL_TEXTURES = {
            new ResourceLocation("terramine", "textures/blockmodels/chest.png"),
            new ResourceLocation("terramine", "textures/blockmodels/golden.png"),
            new ResourceLocation("terramine", "textures/blockmodels/diamond.png"),
            new ResourceLocation("terramine", "textures/blockmodels/gemstone.png"),
            new ResourceLocation("terramine", "textures/blockmodels/darkness.png")
    };
    private final boolean goldModel;
    private final int defaultLockTier;

    public BlockTerraMineChest(boolean gold) {
        this(
                gold,
                gold ? 1 : 0,
                gold ? "terramine_gold_chest" : "terramine_chest",
                gold ? "terramine:GoldChest" : "terramine:Chest");
    }

    /**
     * Creates one of the five key-tier chests.  Tiers 1-4 all use the
     * Terramine gold-chest shape; only tier 0 uses the wooden shape.
     */
    public BlockTerraMineChest(
            boolean goldModel,
            int defaultLockTier,
            String blockName,
            String textureName) {
        super(TerraMineChestLockInfo.clampTier(defaultLockTier), goldModel ? Material.iron : Material.wood);
        this.goldModel = goldModel;
        this.defaultLockTier = TerraMineChestLockInfo.clampTier(defaultLockTier);
        setBlockName(blockName);
        setBlockTextureName(textureName);
        // IronChests' gold chest uses hardness 3.0. Keep wood at vanilla
        // chest hardness, but expose the proper effective tool for each
        // material so harvesting does not require a pickaxe for both.
        setHardness(goldModel ? 3.0F : 2.5F);
        setResistance(5.0F);
        setStepSound(goldModel ? soundTypeMetal : soundTypeWood);
        setLightOpacity(0);
        setHarvestLevel(goldModel ? "pickaxe" : "axe", 0);
        setCreativeTab(CreativeTabs.tabDecorations);
        setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    public int getDefaultLockTier() {
        return this.defaultLockTier;
    }

    /** Texture shared by this block's TESR and its model-textured particles. */
    public ResourceLocation getModelTexture() {
        return getModelTextureForTier(this.defaultLockTier);
    }

    /** Central mapping prevents the particle texture from drifting from the TESR. */
    public static ResourceLocation getModelTextureForTier(int lockTier) {
        return MODEL_TEXTURES[TerraMineChestLockInfo.clampTier(lockTier)];
    }

    public boolean usesGoldModel() {
        return this.goldModel;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    /** Use the tile renderer instead of TerraArts' translucent overlay ISBRH. */
    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        this.blockIcon = register.registerIcon(this.getTextureName());
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return TerrariaContent.createTerraMineChestTile(this.defaultLockTier);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return this.createNewTileEntity(world);
    }

    /**
     * Same key rules and unlock persistence as TerraArts, but route through
     * RiftFlux's GUI handler so this block also works when TerraArts content
     * itself is disabled.
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (BookPilePlacement.tryPlaceOrStack(held, player, world, x, y, z, side)) {
            return true;
        }
        if (TerraMineChestRuneInteraction.apply(world, x, y, z, player, held)) {
            return true;
        }
        if (world.isRemote) {
            return true;
        }

        TileEntity tile = world.getTileEntity(x, y, z);
        TileEntityTAChest chest = tile instanceof TileEntityTAChest ? (TileEntityTAChest) tile : null;
        int requiredTier = getRequiredKeyTier(chest);
        boolean hasMatchingKey = held != null
                && ItemRegistry.key != null
                && held.getItem() == ItemRegistry.key
                && held.getItemDamage() >= requiredTier;
        boolean keyRuleActive = TAConfig.chestsRequireKeys && ItemRegistry.key != null;
        boolean alreadyUnlocked = chest != null && TAConfig.saveChestInformation && chest.unlocked;

        if (hasMatchingKey || !keyRuleActive || alreadyUnlocked) {
            boolean newlyUnlocked = false;
            if (TAConfig.saveChestInformation && chest != null && !chest.unlocked) {
                chest.unlocked = true;
                newlyUnlocked = true;
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.levelup", 1.0F, 2.0F);
                chest.onPlaced();
            }
            if (newlyUnlocked && TAConfig.chestsConsumeKeys && hasMatchingKey) {
                player.inventory.decrStackSize(player.inventory.currentItem, 1);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.break", 1.0F, 1.0F);
            }
            FMLNetworkHandler.openGui(player, riftflux.instance,
                    TerrariaContent.TERRA_MINE_CHEST_GUI_ID, world, x, y, z);
        } else {
            player.addChatMessage((IChatComponent) new ChatComponentText(
                    TerraMineChestLockInfo.getLockedChatMessage(requiredTier)));
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.door_open", 1.0F, 2.0F);
        }
        return true;
    }

    /** Returns the persisted TerraArts loot/key tier, or this variant's default. */
    public int getRequiredKeyTier(TileEntityTAChest chest) {
        if (chest != null && chest.rarity >= 0 && chest.rarity <= 4) {
            return chest.rarity;
        }
        return this.defaultLockTier;
    }

    /** Preserve the placed chest's lock state and rune hue for creative pick-block. */
    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z,
                                  EntityPlayer player) {
        ItemStack result = new ItemStack(this);
        TileEntity tile = world == null ? null : world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityTAChest)) {
            return result;
        }
        TileEntityTAChest chest = (TileEntityTAChest) tile;
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("rarity", getRequiredKeyTier(chest));
        tag.setBoolean("unlocked", chest.unlocked);
        if (chest instanceof TileEntityTerraMineChest) {
            int runeTint = ((TileEntityTerraMineChest) chest).getGlintRuneTint();
            if (runeTint >= 0) {
                tag.setInteger(TerraMineChestColor.NBT_GLINT_RUNE_TINT, runeTint & 0xFFFFFF);
            }
        }
        result.setTagCompound(tag);
        return result;
    }
}
