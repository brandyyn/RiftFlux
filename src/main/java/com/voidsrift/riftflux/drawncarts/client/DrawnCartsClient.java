package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import com.voidsrift.riftflux.drawncarts.entity.CartTracker;
import com.voidsrift.riftflux.drawncarts.entity.EntityAnimalCart;
import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import com.voidsrift.riftflux.drawncarts.entity.EntityPostilion;
import com.voidsrift.riftflux.drawncarts.entity.EntitySupplyCart;
import com.voidsrift.riftflux.drawncarts.net.MsgCartAction;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/** Client side of Drawn Carts: renderers, textures and the riding controls. */
@SideOnly(Side.CLIENT)
public final class DrawnCartsClient {
    private static Item jukeboxItem;

    private DrawnCartsClient() {
    }

    public static void init() {
        if (!DrawnCartsContent.isEnabled()) {
            return;
        }
        registerTextures();
        RenderingRegistry.registerEntityRenderingHandler(EntitySupplyCart.class, new RenderSupplyCart());
        RenderingRegistry.registerEntityRenderingHandler(EntityPlow.class, new RenderPlow());
        RenderingRegistry.registerEntityRenderingHandler(EntityAnimalCart.class, new RenderAnimalCart());
        RenderingRegistry.registerEntityRenderingHandler(EntityPostilion.class, new RenderInvisible());
        RenderingRegistry.registerEntityRenderingHandler(com.voidsrift.riftflux.drawncarts.entity.EntityCartSeat.class, new RenderInvisible());
        jukeboxItem = Item.getItemFromBlock(Blocks.jukebox);
        Events events = new Events();
        FMLCommonHandler.instance().bus().register(events);
        MinecraftForge.EVENT_BUS.register(events);
    }

    /**
     * The 1.18 textures were painted at runtime from block sprites; the 1.7.10 equivalents stand in for blocks that do
     * not exist yet (spruce planks for stripped spruce logs and the composter). The original's stone strip on the wheel
     * rims is left out, so the wheels are wood throughout.
     */
    private static void registerTextures() {
        net.minecraft.client.renderer.texture.TextureManager textures = Minecraft.getMinecraft().getTextureManager();
        load(textures, RenderAnimalCart.TEXTURE, new AssembledTexture(RenderAnimalCart.TEXTURE, 64, 64)
                .add(new AssembledTexture.Material("planks_oak", 16)
                        .fill(0, 0, 60, 38, AssembledTexture.R0, 0, 2)
                        .fill(0, 28, 20, 33, AssembledTexture.R90, 4, -2)
                        .fill(12, 30, 8, 31, AssembledTexture.R270, 0, 4))
                .add(new AssembledTexture.Material("planks_spruce", 16).fill(54, 54, 10, 10, AssembledTexture.R0, 0, 2))
                .add(new AssembledTexture.Material("log_oak", 16)
                        .fill(0, 21, 60, 4, AssembledTexture.R90)
                        .fill(46, 60, 8, 4, AssembledTexture.R90)));
        load(textures, RenderPlow.TEXTURE, new AssembledTexture(RenderPlow.TEXTURE, 64, 64)
                .add(new AssembledTexture.Material("planks_oak", 16)
                        .fill(0, 0, 64, 32, AssembledTexture.R90)
                        .fill(0, 8, 42, 3, AssembledTexture.R0, 0, 1)
                        .fill(0, 27, 34, 3, AssembledTexture.R0, 0, 2))
                .add(new AssembledTexture.Material("planks_spruce", 16).fill(54, 54, 10, 10, AssembledTexture.R0, 2, 0))
                .add(new AssembledTexture.Material("log_oak", 16)
                        .fill(0, 0, 54, 4, AssembledTexture.R90)
                        .fill(46, 60, 8, 4, AssembledTexture.R90)));
        load(textures, RenderSupplyCart.TEXTURE, new AssembledTexture(RenderSupplyCart.TEXTURE, 64, 64)
                .add(new AssembledTexture.Material("planks_oak", 16)
                        .fill(0, 0, 60, 45, AssembledTexture.R0, 0, 2)
                        .fill(0, 27, 60, 8, AssembledTexture.R0, 0, 1))
                .add(new AssembledTexture.Material("planks_spruce", 16).fill(54, 54, 10, 10, AssembledTexture.R0, 0, 2))
                .add(new AssembledTexture.Material("log_oak", 16)
                        .fill(0, 23, 54, 4, AssembledTexture.R90)
                        .fill(46, 60, 8, 4, AssembledTexture.R90))
                .add(new AssembledTexture.Material("planks_spruce", 16)
                        .fill(16, 47, 44, 5, AssembledTexture.R0, -2, 1)
                        .fill(16, 54, 38, 5, AssembledTexture.R0, -2, -6))
                .add(new AssembledTexture.Material("planks_spruce", 16)
                        .fill(18, 45, 10, 2, AssembledTexture.R0, -2, 3)
                        .fill(28, 45, 10, 2, AssembledTexture.R0, 10, 3)
                        .fill(18, 52, 8, 2, AssembledTexture.R0, 0, -4)
                        .fill(26, 52, 9, 2, AssembledTexture.R0, 11, -4))
                .add(new AssembledTexture.Material("dirt", 16).fill(0, 45, 16, 17)));
    }

    private static void load(net.minecraft.client.renderer.texture.TextureManager textures, ResourceLocation location,
            AssembledTexture texture) {
        textures.loadTexture(location, texture);
    }

    /** Applies {@link com.voidsrift.riftflux.drawncarts.net.MsgUpdateDrawn} on the client thread. */
    public static void applyUpdateDrawn(int cartId, int pullingId) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) {
            return;
        }
        Entity entity = world.getEntityByID(cartId);
        if (entity instanceof EntityDrawn) {
            ((EntityDrawn) entity).setPullingIdClient(pullingId);
        }
    }

    private static void send(int action) {
        DrawnCartsContent.channel.sendToServer(new MsgCartAction(action));
    }

    public static final class Events {
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.theWorld == null) {
                return;
            }
            if (!mc.isGamePaused()) {
                CartTracker.tick(mc.theWorld);
            }
            if (mc.thePlayer != null && EntityDrawn.getControlledCart(mc.thePlayer) != null) {
                KeyBinding sprint = mc.gameSettings.keyBindSprint;
                boolean pressed = false;
                while (sprint.isPressed()) {
                    send(MsgCartAction.TOGGLE_SLOW);
                    pressed = true;
                }
                if (pressed) {
                    KeyBinding.setKeyBindState(sprint.getKeyCode(), false);
                }
            }
        }

        @SubscribeEvent
        public void onGuiOpen(GuiOpenEvent event) {
            if (event.gui instanceof GuiInventory) {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc.thePlayer != null && mc.thePlayer.ridingEntity instanceof EntitySupplyCart) {
                    event.setCanceled(true);
                    send(MsgCartAction.OPEN_SUPPLY_CART);
                }
            }
        }

        @SubscribeEvent
        public void onTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.itemStack;
            if (stack == null || stack.getItem() != jukeboxItem || !stack.hasTagCompound()) {
                return;
            }
            ItemStack record = EntitySupplyCart.getRecord(stack);
            if (record != null && record.getItem() instanceof ItemRecord) {
                event.toolTip.add(I18n.format("tooltip.riftflux.drawncarts.record",
                        ((ItemRecord) record.getItem()).getRecordNameLocal()));
            }
        }
    }

    /** The postilion has no visible form. */
    static final class RenderInvisible extends Render {
        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float delta) {
        }

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return null;
        }
    }
}
