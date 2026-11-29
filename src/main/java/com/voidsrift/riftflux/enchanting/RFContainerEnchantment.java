package com.voidsrift.riftflux.enchanting;

import com.voidsrift.riftflux.amethyst.AmethystColor;
import com.voidsrift.riftflux.amethyst.AmethystConfig;
import com.voidsrift.riftflux.amethyst.AmethystContent;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import cpw.mods.fml.common.Loader;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

/**
 * 1.8-style enchanting for the vanilla table, ported from Et Futurum Requiem's container: an optional fuel slot, a
 * per-player seed (reopening the table does not reroll), enchantment previews, and RiftFlux's area power, level scale
 * and XP cost. Extends the vanilla container so {@code instanceof ContainerEnchantment} checks and the vanilla
 * {@code enchantLevels} field keep working; the vanilla constructor's slots are replaced.
 */
public class RFContainerEnchantment extends ContainerEnchantment {
    private static final String SEED_KEY = "riftflux:EnchantSeed";
    /** Resolved once: the enchanting sound lives in Et Futurum's sound domain. */
    private static final boolean EFR_SOUNDS = Loader.isModLoaded("etfuturum");

    public final IInventory table = new InventoryBasic("Enchant", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            RFContainerEnchantment.this.onCraftMatrixChanged(this);
        }
    };
    private final World world;
    private final int x;
    private final int y;
    private final int z;
    private final Random rand = new Random();
    public final boolean noFuel;
    public int enchantmentSeed;
    /**
     * Previewed enchantment id per option, or -1, and its level. Sent as separate window properties (shorts) instead
     * of packing id | level << 8: EndlessIDs extends enchantment ids past 255, which packing would corrupt.
     */
    public final int[] enchantmentIds = {-1, -1, -1};
    public final int[] enchantmentClueLevels = {0, 0, 0};
    private float areaPower = AreaEnchantPower.NOT_SCANNED;

    public RFContainerEnchantment(InventoryPlayer inventory, World world, int x, int y, int z) {
        super(inventory, world, x, y, z);
        this.inventorySlots.clear();
        this.inventoryItemStacks.clear();
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.noFuel = EnchantingFuel.none();
        this.enchantmentSeed = world.isRemote ? 0 : seedOf(inventory.player);
        this.addSlotToContainer(new Slot(this.table, 0, this.noFuel ? 25 : 15, 47) {
            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });
        if (!this.noFuel) {
            this.addSlotToContainer(new Slot(this.table, 1, 35, 47) {
                @Override
                public boolean isItemValid(ItemStack stack) {
                    return EnchantingFuel.isFuel(stack);
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    /** Reads the persisted seed without creating Forge entity data; creates and stores one on first use. */
    private static int seedOf(EntityPlayer player) {
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data != null && data.hasKey(SEED_KEY, 3)) {
            return data.getInteger(SEED_KEY);
        }
        int seed = player.getRNG().nextInt();
        player.getEntityData().setInteger(SEED_KEY, seed);
        return seed;
    }

    // The vanilla overrides also send properties 0-2 (the shared enchantLevels), which match ours.
    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        this.sendProperties(crafter);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (Object crafter : this.crafters) {
            this.sendProperties((ICrafting) crafter);
        }
    }

    private void sendProperties(ICrafting crafter) {
        crafter.sendProgressBarUpdate(this, 0, this.enchantLevels[0]);
        crafter.sendProgressBarUpdate(this, 1, this.enchantLevels[1]);
        crafter.sendProgressBarUpdate(this, 2, this.enchantLevels[2]);
        // Window properties travel as shorts: the seed only drives the client's decorative rune text.
        crafter.sendProgressBarUpdate(this, 3, this.enchantmentSeed & 0xFFFFFFF0);
        crafter.sendProgressBarUpdate(this, 4, this.enchantmentIds[0]);
        crafter.sendProgressBarUpdate(this, 5, this.enchantmentIds[1]);
        crafter.sendProgressBarUpdate(this, 6, this.enchantmentIds[2]);
        crafter.sendProgressBarUpdate(this, 7, this.enchantmentClueLevels[0]);
        crafter.sendProgressBarUpdate(this, 8, this.enchantmentClueLevels[1]);
        crafter.sendProgressBarUpdate(this, 9, this.enchantmentClueLevels[2]);
    }

    @Override
    public void updateProgressBar(int id, int value) {
        if (id >= 0 && id <= 2) {
            this.enchantLevels[id] = value;
        } else if (id == 3) {
            this.enchantmentSeed = value;
        } else if (id >= 4 && id <= 6) {
            this.enchantmentIds[id - 4] = value;
        } else if (id >= 7 && id <= 9) {
            this.enchantmentClueLevels[id - 7] = value;
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        if (inventory != this.table) {
            return;
        }
        ItemStack stack = inventory.getStackInSlot(0);
        if (stack == null || !stack.isItemEnchantable()) {
            for (int i = 0; i < 3; i++) {
                this.enchantLevels[i] = 0;
                this.enchantmentIds[i] = -1;
            }
            return;
        }
        if (this.world.isRemote) {
            return;
        }
        int power = (int) this.power();
        this.rand.setSeed(this.enchantmentSeed);
        for (int i = 0; i < 3; i++) {
            this.enchantLevels[i] = EnchantmentHelper.calcItemStackEnchantability(this.rand, i, power, stack);
            this.enchantmentIds[i] = -1;
            if (this.enchantLevels[i] < i + 1) {
                this.enchantLevels[i] = 0;
            }
        }
        for (int i = 0; i < 3; i++) {
            if (this.enchantLevels[i] <= 0) {
                continue;
            }
            List<EnchantmentData> list = this.enchantmentList(stack, i, this.enchantLevels[i]);
            if (list != null && !list.isEmpty()) {
                EnchantmentData data = list.get(this.rand.nextInt(list.size()));
                this.enchantmentIds[i] = data.enchantmentobj.effectId;
                this.enchantmentClueLevels[i] = data.enchantmentLevel;
            }
        }
        this.detectAndSendChanges();
    }

    /** Area power is scanned once per open table; the vanilla ring otherwise. */
    private float power() {
        if (EnchantingPowerConfig.areaPower) {
            if (this.areaPower < 0.0F) {
                this.areaPower = AreaEnchantPower.scan(this.world, this.x, this.y, this.z);
            }
            return this.areaPower;
        }
        float power = 0.0F;
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dz == 0 && dx == 0 || !this.world.isAirBlock(this.x + dx, this.y, this.z + dz)
                        || !this.world.isAirBlock(this.x + dx, this.y + 1, this.z + dz)) {
                    continue;
                }
                power += ForgeHooks.getEnchantPower(this.world, this.x + dx * 2, this.y, this.z + dz * 2);
                power += ForgeHooks.getEnchantPower(this.world, this.x + dx * 2, this.y + 1, this.z + dz * 2);
                if (dx != 0 && dz != 0) {
                    power += ForgeHooks.getEnchantPower(this.world, this.x + dx * 2, this.y, this.z + dz);
                    power += ForgeHooks.getEnchantPower(this.world, this.x + dx * 2, this.y + 1, this.z + dz);
                    power += ForgeHooks.getEnchantPower(this.world, this.x + dx, this.y, this.z + dz * 2);
                    power += ForgeHooks.getEnchantPower(this.world, this.x + dx, this.y + 1, this.z + dz * 2);
                }
            }
        }
        return power;
    }

    @Override
    public boolean enchantItem(EntityPlayer player, int option) {
        ItemStack stack = this.table.getStackInSlot(0);
        ItemStack fuel = this.table.getStackInSlot(1);
        int fuelCost = option + 1;
        boolean creative = player.capabilities.isCreativeMode;
        // Fuel is required in creative too (the 1.8 table skipped it); creative only skips the levels and consumption.
        if (!this.noFuel && (fuel == null || fuel.stackSize < fuelCost)) {
            return false;
        }
        int level = this.enchantLevels[option];
        if (level <= 0 || stack == null
                || !(player.experienceLevel >= option + 1 && player.experienceLevel >= level || creative)) {
            return false;
        }
        if (this.world.isRemote) {
            return true;
        }
        List<EnchantmentData> list = this.enchantmentList(stack, option, level);
        if (list == null) {
            return true;
        }
        boolean book = stack.getItem() == Items.book;
        player.addExperienceLevel(-xpCost(option, level));
        int nextSeed = this.rand.nextInt();
        player.getEntityData().setInteger(SEED_KEY, nextSeed);
        if (EFR_SOUNDS) {
            this.world.playSoundEffect(this.x + 0.5D, this.y + 0.5D, this.z + 0.5D,
                    "minecraft_1.21:block.enchantment_table.use", 1.0F, this.world.rand.nextFloat() * 0.1F + 0.9F);
        }
        if (book) {
            stack.func_150996_a(Items.enchanted_book);
        }
        for (EnchantmentData data : list) {
            if (book) {
                Items.enchanted_book.addEnchantment(stack, data);
            } else {
                stack.addEnchantment(data.enchantmentobj,
                        com.voidsrift.riftflux.goldgear.GoldGearEnchanting.rollLevel(
                                stack, data.enchantmentobj, data.enchantmentLevel));
            }
        }
        applyAmethystGlint(stack, fuel);
        if (!this.noFuel && !creative && fuel != null) {
            fuel.stackSize -= fuelCost;
            if (fuel.stackSize <= 0) {
                ItemStack container = fuel.getItem().getContainerItem(fuel);
                this.table.setInventorySlotContents(1, container != null
                        && (!fuel.getItem().doesContainerItemLeaveCraftingGrid(fuel)
                        || !player.inventory.addItemStackToInventory(container)) ? container : null);
            }
        }
        // The open menu continues with the seed now stored, so reopening shows the same options. markDirty
        // recomputes the options through onCraftMatrixChanged.
        this.enchantmentSeed = nextSeed;
        this.table.markDirty();
        return true;
    }

    /**
     * Amethyst EnchantingGlintColor: RiftFlux shard fuel gives the enchanted item that colour's glint, stored like a
     * Glint Rune (amethyst colours are rune metadata). Replaces a random enchanted glint; a rune-applied glint is kept.
     */
    private static void applyAmethystGlint(ItemStack stack, ItemStack fuel) {
        if (!AmethystConfig.enchantingGlintColor || fuel == null || AmethystContent.shard == null
                || fuel.getItem() != AmethystContent.shard || EnchantHelper.hasGlintRune(stack)) {
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setInteger(EnchantHelper.CUSTOM_GLINT_TAG, AmethystColor.clamp(fuel.getItemDamage()));
        tag.setBoolean(EnchantHelper.CUSTOM_GLINT_RUNE_TAG, true);
    }

    /** XP levels charged for an option: the configured cost, at most the displayed level; 1.8's 1/2/3 when 0. */
    public static int xpCost(int option, int level) {
        return EnchantingPowerConfig.levelsCharged(option, level, option + 1);
    }

    private List<EnchantmentData> enchantmentList(ItemStack stack, int option, int level) {
        this.rand.setSeed(this.enchantmentSeed + option);
        // Coloured amethyst fuel biases the enchantment weights; the options are recomputed whenever the fuel changes.
        int biasColor = ColorEnchantmentBias.biasColor(this.table.getStackInSlot(1));
        @SuppressWarnings("unchecked")
        List<EnchantmentData> list = biasColor >= 0
                ? ColorEnchantmentBias.buildEnchantmentList(this.rand, stack, level, biasColor)
                : EnchantmentHelper.buildEnchantmentList(this.rand, stack, level);
        if (stack.getItem() == Items.book && list != null && list.size() > 1) {
            list.remove(this.rand.nextInt(list.size()));
        }
        return list;
    }

    /**
     * Vanilla only accepts Blocks.enchanting_table, so the server closed the menu at once for Et Futurum's table, which
     * extends the vanilla block. Any enchanting table block within vanilla's reach keeps it open.
     */
    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.world.getBlock(this.x, this.y, this.z) instanceof BlockEnchantmentTable
                && player.getDistanceSq(this.x + 0.5D, this.y + 0.5D, this.z + 0.5D) <= 64.0D;
    }

    /** Fuel units in the slot, for the menu; unlimited without a fuel slot. */
    public int fuelAmount() {
        ItemStack fuel = this.table.getStackInSlot(1);
        return fuel == null ? (this.noFuel ? Integer.MAX_VALUE : 0) : fuel.stackSize;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        // The vanilla table inventory is never slotted, so ContainerEnchantment only drops the cursor stack here.
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            for (int i = 0; i < this.table.getSizeInventory(); i++) {
                ItemStack stack = this.table.getStackInSlotOnClosing(i);
                if (stack != null) {
                    player.dropPlayerItemWithRandomChoice(stack, false);
                }
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        int playerStart = this.noFuel ? 1 : 2;
        int playerEnd = playerStart + 36;
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        if (index < playerStart) {
            if (!this.mergeItemStack(stack, playerStart, playerEnd, true)) {
                return null;
            }
        } else if (!this.noFuel && EnchantingFuel.isFuel(stack)) {
            if (!this.mergeItemStack(stack, 1, 2, true)) {
                return null;
            }
        } else {
            Slot itemSlot = (Slot) this.inventorySlots.get(0);
            if (itemSlot.getHasStack() || !itemSlot.isItemValid(stack)) {
                return null;
            }
            ItemStack single = stack.copy();
            single.stackSize = 1;
            itemSlot.putStack(single);
            stack.stackSize--;
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        if (stack.stackSize == original.stackSize) {
            return null;
        }
        slot.onPickupFromSlot(player, stack);
        return original;
    }
}
