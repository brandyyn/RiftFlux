package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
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
    private final boolean gold;

    public BlockTerraMineChest(boolean gold) {
        super(gold ? 1 : 0, gold ? Material.iron : Material.wood);
        this.gold = gold;
        setBlockName(gold ? "terramine_gold_chest" : "terramine_chest");
        setBlockTextureName(gold ? "terramine:GoldChest" : "terramine:Chest");
        // IronChests' gold chest uses hardness 3.0. Keep wood at vanilla
        // chest hardness, but expose the proper effective tool for each
        // material so harvesting does not require a pickaxe for both.
        setHardness(gold ? 3.0F : 2.5F);
        setResistance(5.0F);
        setStepSound(gold ? soundTypeMetal : soundTypeWood);
        setLightOpacity(0);
        setHarvestLevel(gold ? "pickaxe" : "axe", 0);
        setCreativeTab(CreativeTabs.tabDecorations);
        setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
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
        return this.gold ? new TileEntityTerraMineGoldChest() : new TileEntityTerraMineWoodChest();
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
        if (world.isRemote) {
            return true;
        }

        TileEntity tile = world.getTileEntity(x, y, z);
        TileEntityTAChest chest = tile instanceof TileEntityTAChest ? (TileEntityTAChest) tile : null;
        ItemStack held = player.getCurrentEquippedItem();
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
                    "This chest seems to be locked with some kind of magic"));
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.door_open", 1.0F, 2.0F);
        }
        return true;
    }

    /** Returns the persisted TerraArts loot/key tier, or this variant's default. */
    public int getRequiredKeyTier(TileEntityTAChest chest) {
        if (chest != null && chest.rarity >= 0 && chest.rarity <= 4) {
            return chest.rarity;
        }
        return this.type;
    }
}
