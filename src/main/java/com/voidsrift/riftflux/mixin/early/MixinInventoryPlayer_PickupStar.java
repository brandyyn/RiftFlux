package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgPickupStar;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Server: tells the player's client which main inventory slots items were just added to (pickups, /give, mod
 * insertions), so it can star them. The star is client state only; this used to write an NBT tag onto the items.
 * Only addItemStackToInventory is measured (storePartialItemStack is private and only called from it); mods can
 * re-enter it, so only the outermost call is measured.
 */
// Priority 2000: applied after the default-priority mixins, so this HEAD callback runs after the ones that can cancel
// addItemStackToInventory (Battlegear, rucksack). A cancelled call then never begins a measurement whose RETURN
// callback would be skipped.
@Mixin(value = InventoryPlayer.class, priority = 2000)
public abstract class MixinInventoryPlayer_PickupStar {
    @Shadow
    public ItemStack[] mainInventory;

    @Shadow
    public EntityPlayer player;

    @Unique
    private int[] riftflux$beforeCounts;

    @Unique
    private int riftflux$incomingSize;

    /** Server-thread scratch for the star packet, reused across players and calls. */
    @Unique
    private static int[] riftflux$scratchSlots = new int[0];
    @Unique
    private static int[] riftflux$scratchIds = new int[0];

    @Unique
    private int riftflux$addDepth;

    /** The outermost call took a snapshot (the tracking check passed then). */
    @Unique
    private boolean riftflux$measuring;

    @Inject(method = "addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z", at = @At("HEAD"))
    private void riftflux$beforeAdd(ItemStack incoming, CallbackInfoReturnable<Boolean> cir) {
        this.riftflux$begin(incoming);
    }

    @Inject(method = "addItemStackToInventory(Lnet/minecraft/item/ItemStack;)Z", at = @At("RETURN"))
    private void riftflux$afterAdd(ItemStack incoming, CallbackInfoReturnable<Boolean> cir) {
        this.riftflux$end(incoming);
    }

    @Unique
    private void riftflux$begin(ItemStack incoming) {
        if (this.riftflux$addDepth++ != 0) {
            return;
        }
        this.riftflux$measuring = incoming != null && incoming.stackSize > 0 && this.riftflux$tracks();
        if (!this.riftflux$measuring) {
            return;
        }
        if (this.riftflux$beforeCounts == null || this.riftflux$beforeCounts.length != this.mainInventory.length) {
            this.riftflux$beforeCounts = new int[this.mainInventory.length];
        }
        for (int i = 0; i < this.mainInventory.length; i++) {
            ItemStack stack = this.mainInventory[i];
            this.riftflux$beforeCounts[i] = stack != null ? stack.stackSize : 0;
        }
        this.riftflux$incomingSize = incoming.stackSize;
    }

    @Unique
    private void riftflux$end(ItemStack incoming) {
        if (--this.riftflux$addDepth != 0 || !this.riftflux$measuring) {
            return;
        }
        this.riftflux$measuring = false;
        // Every insertion path shrinks the incoming stack; unchanged means nothing was added (for example a full
        // inventory retried every tick while standing on items), so the slot comparison is skipped.
        if (incoming.stackSize == this.riftflux$incomingSize) {
            return;
        }
        int grown = 0;
        for (int i = 0; i < this.mainInventory.length; i++) {
            ItemStack stack = this.mainInventory[i];
            if (stack != null && stack.stackSize > this.riftflux$beforeCounts[i]) {
                grown++;
            }
        }
        if (grown == 0) {
            return;
        }
        // Server-thread scratch arrays: sendTo encodes the message synchronously, so they can be reused next call.
        if (riftflux$scratchSlots.length < grown) {
            riftflux$scratchSlots = new int[this.mainInventory.length];
            riftflux$scratchIds = new int[this.mainInventory.length];
        }
        int n = 0;
        for (int i = 0; i < this.mainInventory.length; i++) {
            ItemStack stack = this.mainInventory[i];
            if (stack != null && stack.stackSize > this.riftflux$beforeCounts[i]) {
                riftflux$scratchSlots[n] = i;
                riftflux$scratchIds[n++] = Item.getIdFromItem(stack.getItem());
            }
        }
        RFNetwork.CH.sendTo(MsgPickupStar.slots(riftflux$scratchSlots, riftflux$scratchIds, n),
                (EntityPlayerMP) this.player);
    }

    /** Only a server player's own inventory; everything else (clients, fake players' copies) is untouched. */
    @Unique
    private boolean riftflux$tracks() {
        return ModConfig.enableItemPickupStar && this.mainInventory != null
                && this.player instanceof EntityPlayerMP && RFNetwork.CH != null
                && ((EntityPlayerMP) this.player).playerNetServerHandler != null;
    }
}
