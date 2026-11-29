package net.mcft.copy.betterstorage.tile.entity;

import net.mcft.copy.betterstorage.content.BetterStorageTiles;
import net.mcft.copy.betterstorage.inventory.InventoryCardboardBox;
import net.mcft.copy.betterstorage.inventory.InventoryTileEntity;
import net.mcft.copy.betterstorage.item.tile.ItemCardboardBox;
import net.mcft.copy.betterstorage.misc.Constants;
import net.mcft.copy.betterstorage.utils.StackUtils;
import net.mcft.copy.betterstorage.utils.WorldUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;

public class TileEntityCardboardBox extends TileEntityContainer {
	
	public int uses = 1;
	public int color = -1;
	public boolean destroyed = false;
	
	protected boolean canPickUp() { return (uses >= 0); }
	
	protected ItemStack getItemDropped() {
		return new ItemStack(BetterStorageTiles.cardboardBox);
	}
	
	protected void onItemDropped(ItemStack stack) {
		if (ItemCardboardBox.getUses() > 0) StackUtils.set(stack, uses, "uses");
		if (color >= 0) StackUtils.set(stack, color, "display", "color");
		if (getCustomTitle() != null) stack.setStackDisplayName(getCustomTitle());
	}
	
	// TileEntityContainer stuff
	
	@Override
	public String getName() { return Constants.containerCardboardBox; }
	
	@Override
	public int getRows() { return ItemCardboardBox.getRows(); }

	@Override
	public void onContainerClosed() {
		boolean lastPlayer = (getPlayersUsing() == 1);
		super.onContainerClosed();
		if (lastPlayer && !worldObj.isRemote)
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D,
					"riftflux:cardboard_close", 0.5F, worldObj.rand.nextFloat() * 0.1F + 0.9F);
	}

	@Override
	public void onContainerOpened() {
		boolean firstPlayer = (getPlayersUsing() == 0);
		super.onContainerOpened();
		if (firstPlayer && !worldObj.isRemote)
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D,
					"riftflux:cardboard_open", 0.5F, worldObj.rand.nextFloat() * 0.1F + 0.9F);
	}
	
	@Override
	public InventoryTileEntity makePlayerInventory() {
		return new InventoryTileEntity(this, new InventoryCardboardBox(contents));
	}
	
	@Override
	public void onBlockPlaced(EntityLivingBase player, ItemStack stack) {
		super.onBlockPlaced(player, stack);
		// If the cardboard box item has items, set the container contents to them.
		if (StackUtils.has(stack, "Items")) {
			ItemStack[] itemContents = StackUtils.getStackContents(stack, contents.length);
			System.arraycopy(itemContents, 0, contents, 0, itemContents.length);
		}
		int maxUses = ItemCardboardBox.getUses();
		if (maxUses > 0) uses = StackUtils.get(stack, maxUses, "uses");
		color = StackUtils.get(stack, -1, "display", "color");
	}
	
	@Override
	public void onBlockDestroyed() {
		if (!canPickUp() || destroyed) return;
		destroyed = true;
		boolean empty = StackUtils.isEmpty(contents);
		if (!empty) {
			uses--;
			if (!canPickUp()) {
				dropContents();
				return;
			}
		}
		ItemStack stack = getItemDropped();
		if (!empty) {
			StackUtils.setStackContents(stack, contents);
			// The packed item now owns these contents, not the removed tile or its GUI.
			java.util.Arrays.fill(contents, null);
		}
		onItemDropped(stack);
		// Don't drop an empty cardboard box in creative.
		if (!empty || !brokenInCreative)
			WorldUtils.dropStackFromBlock(this, stack);
	}
	
	// Tile entity synchronization
	
	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound compound = new NBTTagCompound();
		if (color >= 0) compound.setInteger("color", color);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, compound);
	}
	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		NBTTagCompound compound = packet.func_148857_g();
		color = (compound.hasKey("color") ? compound.getInteger("color") : -1);
		worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
	}
	
	// Reading from / writing to NBT
	
	@Override
	public void readFromNBT(NBTTagCompound compound) {
		super.readFromNBT(compound);
		uses = (compound.hasKey("uses") ? compound.getInteger("uses") : ItemCardboardBox.getUses());
		color = (compound.hasKey("color") ? compound.getInteger("color") : -1);
	}
	@Override
	public void writeToNBT(NBTTagCompound compound) {
		super.writeToNBT(compound);
		if (ItemCardboardBox.getUses() > 0) compound.setInteger("uses", uses);
		if (color >= 0) compound.setInteger("color", color);
	}
	
}
