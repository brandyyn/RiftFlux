package com.voidsrift.riftflux.minecart;

import com.voidsrift.riftflux.minecart.entity.EntityWoodenMinecart;
import com.voidsrift.riftflux.minecart.item.ItemSummonableCart;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import org.apache.logging.log4j.LogManager;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;

/**
 * Right-clicking a rail with an empty hand summons a cart and puts the player in it. The cart in the Cart Bauble slot
 * decides which one: a Wooden or Mechanical Minecart, or the cart an equipped cart item places. With nothing equipped a
 * Wooden Minecart appears.
 */
public final class CartSummoning {
    /**
     * Railcraft's IMinecartItem.placeCart, typed as (Item, GameProfile, ItemStack, World, int, int, int) so it can be
     * invoked exactly; null without Railcraft.
     */
    private static final MethodHandle RAILCRAFT_PLACE_CART = findRailcraftPlaceCart();
    private static final Class<?> RAILCRAFT_MINECART_ITEM = findClass("mods.railcraft.api.core.items.IMinecartItem");

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onRightClickRail(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        EntityPlayer player = event.entityPlayer;
        World world = event.world;
        // The client must not cancel: that would stop it sending the click to the server.
        if (world.isRemote || player.getHeldItem() != null || player.ridingEntity != null || player.isSneaking()) {
            return;
        }
        Block block = world.getBlock(event.x, event.y, event.z);
        if (!BlockRailBase.func_150051_a(block)) {
            return;
        }
        // A click that lands on the rail under a cart (its edges, or the gap below it) means that cart: get in it
        // rather than summoning a second cart inside it.
        EntityMinecart existing = cartOnRail(world, event.x, event.y, event.z);
        if (existing != null) {
            if (existing.riddenByEntity == null && existing.canBeRidden()) {
                event.setCanceled(true);
                player.mountEntity(existing);
            }
            return;
        }
        ItemStack equipped = CartBaubles.equippedCart(player);
        if (equipped == null && !MinecartConfig.woodenMinecart()) {
            return;
        }
        // Keeps the rail's own right-click action from running as well.
        event.setCanceled(true);
        EntityMinecart cart = summon(player, world, equipped, event.x, event.y, event.z);
        if (cart == null) {
            return;
        }
        ((ISummonedCart) cart).riftflux$setSummoned(true);
        ((ISummonedCart) cart).riftflux$setOwner(player);
        if (equipped != null) {
            CartLooks.apply(cart, CartLooks.read(equipped));
        }
        if (!cart.canBeRidden()) {
            cart.setDead();
            player.addChatComponentMessage(new ChatComponentTranslation("riftflux.minecart.not_rideable"));
            return;
        }
        player.mountEntity(cart);
    }

    private static EntityMinecart cartOnRail(World world, int x, int y, int z) {
        List<?> carts = world.getEntitiesWithinAABB(EntityMinecart.class,
                AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
        for (Object cart : carts) {
            if (!((EntityMinecart) cart).isDead) {
                return (EntityMinecart) cart;
            }
        }
        return null;
    }

    private static EntityMinecart summon(EntityPlayer player, World world, ItemStack equipped, int x, int y, int z) {
        double cx = x + 0.5D;
        double cy = y + 0.5D;
        double cz = z + 0.5D;
        if (equipped == null) {
            return spawn(world, new EntityWoodenMinecart(world, cx, cy, cz));
        }
        Item item = equipped.getItem();
        if (item instanceof ItemSummonableCart) {
            return spawn(world, ((ItemSummonableCart) item).createCart(world, cx, cy, cz));
        }
        if (!(item instanceof ItemMinecart)) {
            return null;
        }
        if (RAILCRAFT_PLACE_CART != null && RAILCRAFT_MINECART_ITEM.isInstance(item)) {
            try {
                // Railcraft spawns the cart itself; a copy keeps the equipped stack untouched.
                return (EntityMinecart) RAILCRAFT_PLACE_CART.invokeExact(item, player.getGameProfile(),
                        equipped.copy(), world, x, y, z);
            } catch (Throwable t) {
                throw new RuntimeException("Railcraft failed to place a summoned cart", t);
            }
        }
        EntityMinecart cart = EntityMinecart.createMinecart(world, cx, cy, cz, ((ItemMinecart) item).minecartType);
        if (equipped.hasDisplayName()) {
            cart.setMinecartName(equipped.getDisplayName());
        }
        return spawn(world, cart);
    }

    private static EntityMinecart spawn(World world, EntityMinecart cart) {
        return world.spawnEntityInWorld(cart) ? cart : null;
    }

    private static Class<?> findClass(String name) {
        try {
            return Class.forName(name, false, CartSummoning.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static MethodHandle findRailcraftPlaceCart() {
        Class<?> minecartItem = findClass("mods.railcraft.api.core.items.IMinecartItem");
        if (minecartItem == null) {
            return null;
        }
        try {
            MethodHandle handle = MethodHandles.publicLookup().findVirtual(minecartItem, "placeCart",
                    MethodType.methodType(EntityMinecart.class, GameProfile.class, ItemStack.class, World.class,
                            int.class, int.class, int.class));
            return handle.asType(MethodType.methodType(EntityMinecart.class, Item.class, GameProfile.class,
                    ItemStack.class, World.class, int.class, int.class, int.class));
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("RiftFlux Minecart").warn("Railcraft cart placement not found; Railcraft carts summon as vanilla carts", e);
            return null;
        }
    }
}
