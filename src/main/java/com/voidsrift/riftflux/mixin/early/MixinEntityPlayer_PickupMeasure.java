package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.server.PickupStarServerEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Server: item pickups, measured around the player's call to {@code EntityItem.onCollideWithPlayer}.
 * <ul>
 *     <li>Notifier: the amount taken from the item entity's stack. Measuring at the caller runs after every injection
 *     into the item entity (rucksack storage) and inside it (Forge's pickup event, Satchels, quivers), so the count is
 *     exact wherever the items went and whatever merged them; nothing compares inventory totals.</li>
 *     <li>Pickup star hint: sent before the insertion, because the rucksack path syncs its slots during it. Standing on
 *     an item that cannot be picked up collides every tick, so the hint for one item is sent at most once per
 *     {@link #STAR_HINT_TICKS}; the client keeps a hint for two seconds.</li>
 * </ul>
 * GTNHLib's InventoryChangedEvent is not used: it polls every player's inventory once subscribed, and it cannot tell a
 * pickup from any other insertion.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_PickupMeasure {
    @Unique
    private static final int STAR_HINT_TICKS = 20;

    @Unique
    private ItemStack riftflux$pickupStack;
    @Unique
    private int riftflux$pickupSize;

    @Unique
    private Item riftflux$hintItem;
    @Unique
    private int riftflux$hintMeta;
    /** World tick until which the hint for riftflux$hintItem/Meta is still fresh on the client. */
    @Unique
    private long riftflux$hintUntil;

    @Inject(method = "collideWithPlayer(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
    private void riftflux$beforeCollide(Entity entity, CallbackInfo ci) {
        this.riftflux$pickupStack = null;
        // Cheapest rejections first: this runs for every entity the player touches each tick.
        if (!(entity instanceof EntityItem) || !((Object) this instanceof EntityPlayerMP)
                || ((EntityItem) entity).delayBeforeCanPickup > 0) {
            return;
        }
        ItemStack stack = ((EntityItem) entity).getEntityItem();
        if (stack == null || stack.getItem() == null) {
            return;
        }
        if (ModConfig.enableItemPickupStar) {
            riftflux$hint((EntityPlayerMP) (Object) this, stack);
        }
        if (ModConfig.enablePickupNotifier) {
            this.riftflux$pickupStack = stack;
            this.riftflux$pickupSize = stack.stackSize;
        }
    }

    @Inject(method = "collideWithPlayer(Lnet/minecraft/entity/Entity;)V", at = @At("RETURN"))
    private void riftflux$afterCollide(Entity entity, CallbackInfo ci) {
        ItemStack stack = this.riftflux$pickupStack;
        if (stack == null) {
            return;
        }
        this.riftflux$pickupStack = null;
        int taken = this.riftflux$pickupSize - Math.max(0, stack.stackSize);
        if (taken > 0) {
            PickupStarServerEvents.onPickedUp((EntityPlayerMP) (Object) this, stack, taken);
        }
    }

    @Unique
    private void riftflux$hint(EntityPlayerMP player, ItemStack stack) {
        long now = player.worldObj.getTotalWorldTime();
        Item item = stack.getItem();
        int meta = stack.getItemDamage();
        if (item == this.riftflux$hintItem && meta == this.riftflux$hintMeta && now < this.riftflux$hintUntil) {
            return;
        }
        // Recorded whether or not a packet went out, so a player without satchel/rucksack storage is not re-checked
        // every tick either.
        this.riftflux$hintItem = item;
        this.riftflux$hintMeta = meta;
        this.riftflux$hintUntil = now + STAR_HINT_TICKS;
        PickupStarServerEvents.sendStarHint(player, stack);
    }
}
