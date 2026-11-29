package com.voidsrift.riftflux.drawncarts;

import com.voidsrift.riftflux.drawncarts.entity.CartTracker;
import com.voidsrift.riftflux.drawncarts.entity.EntityAnimalCart;
import com.voidsrift.riftflux.drawncarts.entity.EntityCartSeat;
import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import com.voidsrift.riftflux.drawncarts.entity.EntityPostilion;
import com.voidsrift.riftflux.drawncarts.entity.EntitySupplyCart;
import com.voidsrift.riftflux.drawncarts.entity.PullRules;
import com.voidsrift.riftflux.drawncarts.item.ItemDrawnCart;
import com.voidsrift.riftflux.drawncarts.net.MsgCartAction;
import com.voidsrift.riftflux.drawncarts.net.MsgUpdateDrawn;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatBasic;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.oredict.ShapedOreRecipe;

/**
 * Drawn Carts: supply cart, animal cart and plow pulled by players or animals, ported from AstikorCarts 1.18.2.
 * Nothing is registered when the module is disabled. Design notes: docs/drawn-carts-module.md.
 */
public final class DrawnCartsContent {
    public static final int GUI_ID = 18001;
    private static final String CHANNEL_NAME = "RFDrawnCarts";

    public static Item wheel;
    public static Item supplyCart;
    public static Item plow;
    public static Item animalCart;
    public static StatBase cartOneCm;
    public static SimpleNetworkWrapper channel;
    /** Nullable: Et Futurum Requiem's banner item, resolved in postInit. */
    public static Item bannerItem;

    private DrawnCartsContent() {
    }

    public static boolean isEnabled() {
        return wheel != null;
    }

    public static void preInit() {
        if (!DrawnCartsConfig.enableModule || wheel != null) {
            return;
        }
        wheel = new Item().setUnlocalizedName("riftflux.drawncarts.wheel").setTextureName("riftflux:drawncarts/wheel")
                .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(wheel, "drawncarts_wheel");
        supplyCart = registerCart("supply_cart", new ItemDrawnCart(EntitySupplyCart::new));
        plow = registerCart("plow", new ItemDrawnCart(EntityPlow::new));
        animalCart = registerCart("animal_cart", new ItemDrawnCart(EntityAnimalCart::new));

        RiftFluxEntityRegistry.registerModEntity(EntitySupplyCart.class, "drawncarts.supply_cart", riftflux.instance, 80, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityPlow.class, "drawncarts.plow", riftflux.instance, 80, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityAnimalCart.class, "drawncarts.animal_cart", riftflux.instance, 80, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityPostilion.class, "drawncarts.postilion", riftflux.instance, 80, 3, false);
        RiftFluxEntityRegistry.registerModEntity(EntityCartSeat.class, "drawncarts.seat", riftflux.instance, 80, 20, false);

        cartOneCm = new StatBasic("stat.riftflux.drawncarts.cartOneCm",
                new ChatComponentTranslation("stat.riftflux.drawncarts.cartOneCm"), StatBase.distanceStatType)
                .initIndependentStat().registerStat();
    }

    private static Item registerCart(String name, Item item) {
        item.setUnlocalizedName("riftflux.drawncarts." + name).setTextureName("riftflux:drawncarts/" + name);
        GameRegistry.registerItem(item, "drawncarts_" + name);
        return item;
    }

    public static void init() {
        if (!isEnabled()) {
            return;
        }
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(wheel), "sss", "sps", "sss",
                's', "stickWood", 'p', "plankWood"));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(animalCart), "ppp", "ppp", "wpw",
                'p', "plankWood", 'w', wheel));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(plow), "sss", "psp", "wpw",
                's', "stickWood", 'p', "plankWood", 'w', wheel));
        GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(supplyCart), "pcp", "pcp", "wpw",
                'p', "plankWood", 'c', Blocks.chest, 'w', wheel));

        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(MsgUpdateDrawn.Handler.class, MsgUpdateDrawn.class, 0, Side.CLIENT);
        channel.registerMessage(MsgCartAction.Handler.class, MsgCartAction.class, 1, Side.SERVER);

        Events events = new Events();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    public static void postInit() {
        if (isEnabled()) {
            PullRules.resolveAll();
            bannerItem = GameRegistry.findItem("etfuturum", "banner");
        }
    }

    /** Et Futurum registers its stripped logs as late as postInit, so its tool hooks are resolved here. */
    public static void loadComplete() {
        if (isEnabled()) {
            EtFuturumPlowTools.resolve();
        }
    }

    public static final class Events {
        @SubscribeEvent
        public void onWorldTick(TickEvent.WorldTickEvent event) {
            if (event.phase == TickEvent.Phase.END && event.side == Side.SERVER) {
                CartTracker.tick(event.world);
            }
        }

        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            CartTracker.unload(event.world);
        }

        @SubscribeEvent
        public void onEntityJoin(EntityJoinWorldEvent event) {
            if (!event.world.isRemote) {
                CartTracker.onEntityJoin(event.entity);
            }
        }

        /** Lets a player mount an animal that carries a postilion (the postilion steps off). */
        @SubscribeEvent
        public void onEntityInteract(EntityInteractEvent event) {
            if (event.entityPlayer.isSneaking() && event.target instanceof EntityLiving && handCartTo(event)) {
                return;
            }
            Entity rider = event.target.riddenByEntity;
            if (rider instanceof EntityPostilion && !event.entityPlayer.worldObj.isRemote) {
                rider.mountEntity(null);
            }
        }

        /**
         * Sneak-right-clicking a mob while a cart follows you hitches the cart to that mob, instead of the mob's own
         * sneak interaction (such as a horse's inventory). Cancelled on the client too, where the tracker also knows
         * the cart follows the player.
         */
        private static boolean handCartTo(EntityInteractEvent event) {
            EntityDrawn cart = EntityDrawn.getCartFollowing(event.entityPlayer);
            if (cart == null) {
                return false;
            }
            if (!event.entityPlayer.worldObj.isRemote
                    && !cart.handTo(event.entityPlayer, (EntityLiving) event.target)) {
                return false;
            }
            event.setCanceled(true);
            return true;
        }
    }
}
