package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * A cart with a double-chest inventory. The four most common item kinds are mirrored to the client for display; a
 * jukebox among them plays a record that is put in by using the cart with a disc. Port of AstikorCarts'
 * {@code SupplyCartEntity}.
 */
public final class EntitySupplyCart extends EntityDrawnInventory {
    public static final int CARGO_SLOTS = 4;
    private static final int W_CARGO = 20;
    /** Jukebox item NBT key holding the inserted record (1.7.10 jukebox items carry no block entity tag). */
    public static final String RECORD_TAG = "RiftFluxCartRecord";

    @SideOnly(Side.CLIENT)
    private ItemStack[] seenCargo;
    @SideOnly(Side.CLIENT)
    private ItemRecord playingDisc;

    public EntitySupplyCart(World world) {
        super(world, 54);
        setSize(1.5F, 1.4F);
    }

    @Override
    protected PullRules getRules() {
        return PullRules.SUPPLY_CART;
    }

    @Override
    public Item getCartItem() {
        return DrawnCartsContent.supplyCart;
    }

    @Override
    protected String getContainerName() {
        return "container.riftflux.drawncarts.supply_cart";
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        for (int i = 0; i < CARGO_SLOTS; i++) {
            this.dataWatcher.addObjectByDataType(W_CARGO + i, 5);
        }
    }

    @Override
    protected void onContentsChanged() {
        Reference2IntLinkedOpenHashMap<Item> totals = new Reference2IntLinkedOpenHashMap<Item>();
        Reference2ObjectOpenHashMap<Item, ItemStack> stacks = new Reference2ObjectOpenHashMap<Item, ItemStack>();
        for (ItemStack stack : this.slots) {
            if (stack == null) {
                continue;
            }
            Item item = stack.getItem();
            totals.addTo(item, 1);
            if (!stacks.containsKey(item)) {
                stacks.put(item, stack);
            }
        }
        // Top kinds: blocks first, then by slot count; ties keep first-seen order like the original stable sort.
        int kinds = totals.size();
        Item[] order = totals.keySet().toArray(new Item[kinds]);
        int[] counts = new int[kinds];
        for (int i = 0; i < kinds; i++) {
            counts[i] = totals.getInt(order[i]);
        }
        for (int i = 1; i < kinds; i++) {
            Item item = order[i];
            int count = counts[i];
            int j = i - 1;
            while (j >= 0 && compare(order[j], counts[j], item, count) > 0) {
                order[j + 1] = order[j];
                counts[j + 1] = counts[j];
                j--;
            }
            order[j + 1] = item;
            counts[j + 1] = count;
        }
        ItemStack[] cargo = new ItemStack[CARGO_SLOTS];
        int quarter = this.slots.length / CARGO_SLOTS;
        int pos = 0;
        for (int k = 0; k < kinds && k < CARGO_SLOTS && pos < CARGO_SLOTS; k++) {
            int total = counts[k];
            int count = Math.max(1, (total + quarter / 2) / quarter);
            for (int n = 1; n <= count && pos < CARGO_SLOTS; n++) {
                ItemStack stack = stacks.get(order[k]).copy();
                stack.stackSize = Math.min(stack.getMaxStackSize(), total / n);
                cargo[pos++] = stack;
            }
        }
        for (int i = 0; i < CARGO_SLOTS; i++) {
            this.dataWatcher.updateObject(W_CARGO + i, cargo[i]);
            this.dataWatcher.setObjectWatched(W_CARGO + i);
        }
    }

    private static int compare(Item a, int countA, Item b, int countB) {
        int blockA = a instanceof ItemBlock ? 0 : 1;
        int blockB = b instanceof ItemBlock ? 0 : 1;
        if (blockA != blockB) {
            return blockA - blockB;
        }
        return countB - countA;
    }

    /** Nullable. */
    public ItemStack getCargo(int i) {
        return this.dataWatcher.getWatchableObjectItemStack(W_CARGO + i);
    }

    @Override
    protected boolean interactBody(EntityPlayer player) {
        if (player.isSneaking()) {
            openContainer(player);
            return true;
        }
        if (useBanner(player)) {
            return true;
        }
        ItemStack held = player.getCurrentEquippedItem();
        boolean jukebox = hasJukebox();
        if (jukebox && held != null && held.getItem() instanceof ItemRecord) {
            return this.worldObj.isRemote || insertDisc(player, held);
        }
        // A supply cart following you opens on a plain right-click on its back.
        if (isFollowing(player)) {
            openContainer(player);
            return true;
        }
        if (jukebox) {
            return this.worldObj.isRemote || ejectDisc(player);
        }
        if (this.riddenByEntity != null) {
            return false;
        }
        if (!this.worldObj.isRemote) {
            player.mountEntity(this);
        }
        return true;
    }

    private void openContainer(EntityPlayer player) {
        if (!this.worldObj.isRemote) {
            player.displayGUIChest(this);
        }
    }

    private boolean insertDisc(EntityPlayer player, ItemStack held) {
        Item jukebox = Item.getItemFromBlock(Blocks.jukebox);
        for (int i = 0; i < this.slots.length; i++) {
            ItemStack stack = this.slots[i];
            if (stack == null || stack.getItem() != jukebox || getRecord(stack) != null) {
                continue;
            }
            if (!stack.hasTagCompound()) {
                stack.setTagCompound(new NBTTagCompound());
            }
            ItemStack disc = held.copy();
            disc.stackSize = 1;
            stack.getTagCompound().setTag(RECORD_TAG, disc.writeToNBT(new NBTTagCompound()));
            if (!player.capabilities.isCreativeMode) {
                if (--held.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
            }
            markDirty();
            return true;
        }
        return false;
    }

    private boolean ejectDisc(EntityPlayer player) {
        for (int i = 0; i < this.slots.length; i++) {
            ItemStack stack = this.slots[i];
            ItemStack disc = getRecord(stack);
            if (disc == null) {
                continue;
            }
            NBTTagCompound tag = stack.getTagCompound();
            tag.removeTag(RECORD_TAG);
            if (tag.hasNoTags()) {
                stack.setTagCompound(null);
            }
            if (!player.inventory.addItemStackToInventory(disc)) {
                player.dropPlayerItemWithRandomChoice(disc, false);
            }
            markDirty();
            return true;
        }
        return false;
    }

    /** Nullable: the record inside a jukebox item stack. */
    public static ItemStack getRecord(ItemStack stack) {
        if (stack == null || stack.getItem() != Item.getItemFromBlock(Blocks.jukebox) || !stack.hasTagCompound()
                || !stack.getTagCompound().hasKey(RECORD_TAG, 10)) {
            return null;
        }
        return ItemStack.loadItemStackFromNBT(stack.getTagCompound().getCompoundTag(RECORD_TAG));
    }

    public boolean hasJukebox() {
        Item jukebox = Item.getItemFromBlock(Blocks.jukebox);
        for (int i = 0; i < CARGO_SLOTS; i++) {
            ItemStack cargo = getCargo(i);
            if (cargo != null && cargo.getItem() == jukebox) {
                return true;
            }
        }
        return false;
    }

    /** Nullable: the disc in the first displayed jukebox. */
    public ItemRecord getDisc() {
        for (int i = 0; i < CARGO_SLOTS; i++) {
            ItemStack disc = getRecord(getCargo(i));
            if (disc != null && disc.getItem() instanceof ItemRecord) {
                return (ItemRecord) disc.getItem();
            }
        }
        return null;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            updateJukeboxClient();
        }
    }

    /**
     * Client: starts the record when the displayed cargo gains a disc. Only the four watched stack references are
     * compared each tick; the disc is looked up only after the server sent new cargo.
     */
    @SideOnly(Side.CLIENT)
    private void updateJukeboxClient() {
        if (this.seenCargo == null) {
            this.seenCargo = new ItemStack[CARGO_SLOTS];
        }
        boolean changed = false;
        for (int i = 0; i < CARGO_SLOTS; i++) {
            ItemStack cargo = getCargo(i);
            if (cargo != this.seenCargo[i]) {
                this.seenCargo[i] = cargo;
                changed = true;
            }
        }
        if (!changed) {
            return;
        }
        ItemRecord disc = getDisc();
        if (disc != this.playingDisc) {
            this.playingDisc = disc;
            if (disc != null) {
                com.voidsrift.riftflux.drawncarts.client.CartJukeboxSound.play(this, disc);
            }
        }
    }

    /** Client: the record this cart is playing, or null. */
    @SideOnly(Side.CLIENT)
    public ItemRecord getPlayingDisc() {
        return this.playingDisc;
    }

    @Override
    public double getMountedYOffset() {
        return 0.6875D;
    }

    @Override
    public void updateRiderPosition() {
        Entity rider = this.riddenByEntity;
        if (rider != null) {
            positionRider(rider, -0.68D, -0.1D, 180.0F);
        }
    }
}
