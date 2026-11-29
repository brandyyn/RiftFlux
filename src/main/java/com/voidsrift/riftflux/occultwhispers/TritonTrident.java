package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.DimensionManager;

final class TritonTrident extends ItemSword {
    private static final int PULL_INTERVAL = 5;
    private static final int WAVE_INTERVAL = 60;
    private static Item item;
    private final Item wax;

    private TritonTrident(Item wax) {
        super(ToolMaterial.EMERALD);
        this.wax = wax;
        setUnlocalizedName("riftflux.occultwhispers.triton_trident");
        setTextureName("diamond_sword");
        setCreativeTab(CreativeTabs.tabCombat);
    }

    static void register(Item wax) {
        Item trident = new TritonTrident(wax);
        item = trident;
        GameRegistry.registerItem(trident, "occultwhispers_triton_trident");
        GameRegistry.addRecipe(new ItemStack(trident), "III", " S ", " S ", 'I', Items.iron_sword, 'S', Items.stick);
        OccultEntityRegistry.registerModEntity(OccultWaterField.class, "occultwhispers.water_field",
                riftflux.instance, 64, 10, false);
    }

    @SideOnly(Side.CLIENT)
    static void registerClient() {
        net.minecraftforge.client.MinecraftForgeClient.registerItemRenderer(
                item, new com.voidsrift.riftflux.occultwhispers.client.RenderTritonTrident());
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player) {
        return world.getBlock(x, y, z) instanceof PoseidonStatue;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        boolean wave = player.isSneaking();
        int elapsed = getMaxItemUseDuration(stack) - remaining + 1;
        int interval = wave ? WAVE_INTERVAL : PULL_INTERVAL;
        if (elapsed % interval != 0 || !player.isInWater()) {
            return;
        }
        WorldServer world = (WorldServer) player.worldObj;
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        if (!"poseidon".equals(data.cult)) {
            return;
        }
        if (wave) {
            if (data.faith < 320 || !data.hasMana(player, 2)) {
                return;
            }
            OccultWaterField waveField = new OccultWaterField(world, (EntityPlayerMP) player, data.faith,
                    OccultWaterField.WAVE);
            Vec3 look = player.getLook(1.0F);
            waveField.setPosition(player.posX + look.xCoord, player.boundingBox.minY + 0.75,
                    player.posZ + look.zCoord);
            waveField.motionX = 1.5 * look.xCoord;
            waveField.motionY = 1.5 * look.yCoord;
            waveField.motionZ = 1.5 * look.zCoord;
            if (world.spawnEntityInWorld(waveField)) {
                data.faith -= 10;
                data.spendMana(player, 2);
            }
        } else if (data.faith >= 100 && data.hasManaUnits(player, 20)) {
            OccultWaterField.pull(world, player, player.posX, player.posY, player.posZ,
                    Math.min(13.0, data.faith * 0.05), (float) Math.min(16.0, data.faith * 0.006),
                    0.175, 0.1, player);
            data.spendManaUnits(player, 20);
        }
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityPlayer player, int remaining) {
        if (!(player instanceof EntityPlayerMP) || getMaxItemUseDuration(stack) - remaining < PULL_INTERVAL) {
            return;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        boolean jaws = player.isSneaking();
        if (!"poseidon".equals(data.cult) || data.faith < (jaws ? 140 : 220) || !data.hasMana(player, 5)) {
            return;
        }
        int offeringSlot = jaws ? findOffering(player, wax, false) : findOffering(player, Items.potionitem, true);
        if (offeringSlot < 0 || !waterConditions(world, player, data)) {
            return;
        }
        WorldServer destination = (WorldServer) world;
        double x = player.posX, y = player.boundingBox.minY, z = player.posZ;
        int waystone = WaystoneParchment.firstBoundSlot(player);
        if (waystone >= 0) {
            NBTTagCompound tag = player.inventory.mainInventory[waystone].getTagCompound();
            destination = DimensionManager.getWorld(tag.getInteger("PosD"));
            x = tag.getInteger("PosX") + 0.5;
            y = tag.getInteger("PosY") + 1.0;
            z = tag.getInteger("PosZ") + 0.5;
        }
        if (destination == null || !destination.blockExists(MathHelper.floor_double(x),
                MathHelper.floor_double(y), MathHelper.floor_double(z))) {
            CultStatue.tell(player, "poseidon.field_unloaded");
            return;
        }
        OccultWaterField field = new OccultWaterField(destination, (EntityPlayerMP) player, data.faith,
                jaws ? OccultWaterField.JAWS : OccultWaterField.SPOUT);
        field.setPosition(x, y, z);
        if (destination.spawnEntityInWorld(field)) {
            if (!player.capabilities.isCreativeMode) {
                player.inventory.decrStackSize(offeringSlot, 1);
                if (waystone >= 0) {
                    player.inventory.decrStackSize(waystone, 1);
                }
                if (!jaws) {
                    AbrahamicAltar.award(player, Items.glass_bottle);
                }
            }
            data.faith -= jaws ? 2 : 3;
            data.spendMana(player, 5);
            world.playSoundAtEntity(player, "random.fizz", 1.0F, 1.0F);
        }
    }

    private static int findOffering(EntityPlayer player, Item item, boolean waterBottleOnly) {
        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack != null && stack.getItem() == item && stack.stackSize > 0
                    && (!waterBottleOnly || stack.getItemDamage() == 0)) {
                return slot;
            }
        }
        return -1;
    }

    static boolean waterConditions(World world, EntityPlayer player, OccultWhispersPlayerData data) {
        if (world.isRaining() || player.isWet() || data.hasTritonBlessing(player)) {
            return true;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posZ));
        return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.BEACH)
                || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.trident.pull"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.trident.wave"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.trident.fields"));
    }
}
