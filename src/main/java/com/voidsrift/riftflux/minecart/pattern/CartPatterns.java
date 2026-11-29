package com.voidsrift.riftflux.minecart.pattern;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import com.voidsrift.riftflux.net.MsgCartPattern;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Painting carts, by sneak-right-clicking a cart. A sticker applies its pattern (and its paint, if it was dyed with
 * one). A dye recolours the pattern, or paints the cart when it has no pattern. The cutter takes the pattern off,
 * then the paint, dropping the sticker or dye.
 *
 * <p>Clients learn a cart's pattern from the server when they start tracking it and whenever it changes. CartLivery
 * instead had every client ask for every cart it saw, and answered on the network thread by reading the world from
 * there; with chunks loading and unloading entities at the same time (as cart chunk loading does) that read crashed
 * the server.</p>
 */
public final class CartPatterns {
    private static final String[] UNPAINTABLE_CLASSES = {
            "mods.railcraft.common.carts.EntityLocomotive",
            "mods.railcraft.common.carts.EntityTunnelBore"
    };

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        if (player.worldObj.isRemote || !(event.target instanceof EntityMinecart)) {
            return;
        }
        EntityMinecart cart = (EntityMinecart) event.target;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || !canPaint(cart)) {
            return;
        }
        ICartPattern cartPattern = (ICartPattern) cart;
        if (held.getItem() instanceof ItemPatternScissors || MinecartConfig.shearsRemovePatterns && held.getItem() instanceof ItemShears) {
            if (!scrape(cart, cartPattern)) {
                return;
            }
            held.damageItem(1, player);
            if (held.stackSize <= 0) {
                player.setCurrentItemOrArmor(0, null);
            }
            playSound(cart, "riftflux:minecart.sticker_cut");
        } else if (held.getItem() instanceof ItemPatternSticker) {
            String pattern = ItemPatternSticker.getPattern(held);
            int primary = ItemPatternSticker.getPrimaryColor(held);
            int base = primary == ItemPatternSticker.KEEP_PAINT ? cartPattern.riftflux$getPaint() : primary;
            int secondary = ItemPatternSticker.getSecondaryColor(held);
            if (pattern.isEmpty() || (pattern.equals(cartPattern.riftflux$getPattern())
                    && base == cartPattern.riftflux$getPaint() && secondary == cartPattern.riftflux$getPatternColor())) {
                return;
            }
            // A sticker already on the cart comes back; the paint stays unless the new sticker brings its own.
            dropPattern(cart, cartPattern);
            cartPattern.riftflux$setPattern(base, secondary, pattern);
            consume(player, held);
            playSound(cart, "riftflux:minecart.sticker_apply");
        } else {
            int dye = PatternColors.dyeIndex(held);
            if (dye < 0) {
                return;
            }
            String pattern = cartPattern.riftflux$getPattern();
            if (pattern != null && !player.isSneaking()) {
                // A plain click recolours the pattern; sneaking (or a cart without one) paints the cart.
                if (dye == cartPattern.riftflux$getPatternColor()) {
                    return;
                }
                cartPattern.riftflux$setPattern(cartPattern.riftflux$getPaint(), dye, pattern);
            } else {
                if (dye == cartPattern.riftflux$getPaint()) {
                    return;
                }
                cartPattern.riftflux$setPattern(dye, cartPattern.riftflux$getPatternColor(), pattern);
            }
            consume(player, held);
            playSound(cart, "riftflux:minecart.sticker_apply");
        }
        sendToTrackers(cart);
        event.setCanceled(true);
    }

    /** Sends a cart's pattern to a player who starts seeing it, if it has one. */
    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        Entity target = event.target;
        if (target instanceof ICartPattern && ((ICartPattern) target).riftflux$hasPattern()
                && event.entityPlayer instanceof EntityPlayerMP) {
            RFNetwork.CH.sendTo(new MsgCartPattern(target.getEntityId(), (ICartPattern) target), (EntityPlayerMP) event.entityPlayer);
        }
    }

    private static void sendToTrackers(EntityMinecart cart) {
        if (cart.worldObj instanceof WorldServer) {
            ((WorldServer) cart.worldObj).getEntityTracker().func_151247_a(cart,
                    RFNetwork.CH.getPacketFrom(new MsgCartPattern(cart.getEntityId(), (ICartPattern) cart)));
        }
    }

    /**
     * The cutter takes off one layer at a time: the pattern first (returned as a sticker in its colour, leaving the
     * paint), then the paint (returned as its dye).
     */
    private static boolean scrape(EntityMinecart cart, ICartPattern cartPattern) {
        if (dropPattern(cart, cartPattern)) {
            return true;
        }
        int base = cartPattern.riftflux$getPaint();
        if (base < 0) {
            return false;
        }
        cartPattern.riftflux$setPattern(-1, 0, null);
        drop(cart, new ItemStack(Items.dye, 1, base));
        return true;
    }

    /** Removes the cart's pattern, if any, and drops it as a sticker that keeps whatever paint it lands on. */
    private static boolean dropPattern(EntityMinecart cart, ICartPattern cartPattern) {
        String pattern = cartPattern.riftflux$getPattern();
        if (pattern == null) {
            return false;
        }
        drop(cart, ItemPatternSticker.create(PatternContent.sticker, pattern, ItemPatternSticker.KEEP_PAINT,
                cartPattern.riftflux$getPatternColor()));
        cartPattern.riftflux$setPattern(cartPattern.riftflux$getPaint(), 0, null);
        return true;
    }

    private static void drop(EntityMinecart cart, ItemStack drop) {
        EntityItem item = cart.entityDropItem(drop, 1.0F);
        if (item != null) {
            item.motionY += cart.worldObj.rand.nextFloat() * 0.05F;
            item.motionX += (cart.worldObj.rand.nextFloat() - cart.worldObj.rand.nextFloat()) * 0.1F;
            item.motionZ += (cart.worldObj.rand.nextFloat() - cart.worldObj.rand.nextFloat()) * 0.1F;
        }
    }

    private static void consume(EntityPlayer player, ItemStack held) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        if (--held.stackSize <= 0) {
            player.setCurrentItemOrArmor(0, null);
        }
    }

    private static void playSound(EntityMinecart cart, String sound) {
        if (MinecartConfig.patternSounds) {
            cart.playSound(sound, 1.0F, 1.0F);
        }
    }

    private static boolean canPaint(EntityMinecart cart) {
        if (cart instanceof ISummonedCart && ((ISummonedCart) cart).riftflux$isSummoned()) {
            return false;
        }
        for (Class<?> c = cart.getClass(); c != EntityMinecart.class && c != null; c = c.getSuperclass()) {
            String name = c.getName();
            for (String unpaintable : UNPAINTABLE_CLASSES) {
                if (unpaintable.equals(name)) {
                    return false;
                }
            }
        }
        return true;
    }
}
