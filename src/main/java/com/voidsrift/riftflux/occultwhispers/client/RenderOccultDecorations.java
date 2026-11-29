package com.voidsrift.riftflux.occultwhispers.client;

import com.voidsrift.riftflux.occultwhispers.BaphometStatue;
import com.voidsrift.riftflux.occultwhispers.OccultModelBlock;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.IdentityHashMap;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

public final class RenderOccultDecorations extends TileEntitySpecialRenderer {
    private final IdentityHashMap<Block, Appearance> appearances = new IdentityHashMap<>();

    public static void register() {
        RenderOccultDecorations renderer = new RenderOccultDecorations();
        renderer.add("poseidon_statue", "poseidon", new ModelPoseidonStatue()::renderModel, 0.62F);
        renderer.add("gaia_statue", "gaia", new ModelGaiaStatue()::renderModel, 0.62F);
        renderer.add("hades_statue", "hades", new ModelHadeStatue()::renderModel, 0.62F);
        renderer.add("moloch_statue", "moloch", new ModelMolochStatue()::renderModel, 0.62F);
        renderer.add("amun_ra_statue", "amun_ra", new ModelAmunRaStatue()::renderModel, 0.62F);
        renderer.add("zeus_statue", "zeus", new ModelZeusStatue()::renderModel, 0.62F, -90, 0.8F, 0.62F);
        renderer.add("boreas_statue", "boreas", new ModelSkadiStatue()::renderModel, 0.62F, -90, 0.8F, 0.62F);
        renderer.add("cernunnos_statue", "cernunnos", new ModelCernunnosStatue()::renderModel, 0.62F, -90, 0.8F, 0.62F);
        renderer.add("thor_statue", "thor", new ModelThorStatue()::renderModel, 0.62F, 180, 0.8F, 0.62F);
        renderer.add("baphomet_statue", "baphomet", new BaphometModel()::renderModel, 0.62F, -90, 0.8F, 0.62F);
        renderer.add("ritual_altar", "ritual_altar", new ModelChalk()::renderModel, 0.8F);
        renderer.add("abrahamic_altar", "abrahamic_altar", new AbrahamicAltarModel()::renderModel, 0.8F, -90, 0.8F, 0.8F);
        renderer.add("wickerman", "wickerman_model", new ModelmarzannaWickerman()::renderModel, 0.68F);
        renderer.add("poseidon_idol", "poseidon_idol", new ModelPoseidonIdol()::renderModel, 0.75F);
        renderer.add("greater_grave", "greater_grave", new GraveModel()::renderModel, 0.7F);
        RenderModel candle = new ModelCandle()::renderModel;
        renderer.add("white_candle", "white_candle", candle, 1.5F, 0, 1.2F, 1.05F);
        renderer.add("red_candle", "red_candle", candle, 1.5F, 0, 1.2F, 1.05F);
        renderer.add("black_candle", "black_candle", candle, 1.5F, 0, 1.2F, 1.05F);
        ClientRegistry.bindTileEntitySpecialRenderer(OccultModelBlock.Decoration.class, renderer);
        ClientRegistry.bindTileEntitySpecialRenderer(BaphometStatue.Offerings.class, renderer);
    }

    private void add(String id, String skin, RenderModel model, float inventoryScale) {
        add(id, skin, model, inventoryScale, 0, 0.8F, inventoryScale);
    }

    private void add(String id, String skin, RenderModel model, float itemScale, int facingOffset,
            float inventoryY, float inventoryScale) {
        Block block = GameRegistry.findBlock("riftflux", "occultwhispers_" + id);
        Appearance appearance = new Appearance(skin, model, itemScale, facingOffset, inventoryY, inventoryScale);
        appearances.put(block, appearance);
        Item item = Item.getItemFromBlock(block);
        if (item != null) MinecraftForgeClient.registerItemRenderer(item, appearance);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        Appearance appearance = appearances.get(tile.getBlockType());
        if (appearance == null) return;
        bindTexture(appearance.texture);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y + 1.5, z + 0.5);
        GL11.glRotatef(180, 0, 0, 1);
        GL11.glRotatef(90 * (tile.getBlockMetadata() & 3) + appearance.facingOffset, 0, 1, 0);
        appearance.model.render(0.0625F);
        GL11.glPopMatrix();
    }

    @FunctionalInterface
    private interface RenderModel { void render(float scale); }

    private static final class Appearance implements IItemRenderer {
        final ResourceLocation texture;
        final RenderModel model;
        final float scale;
        final int facingOffset;
        final float inventoryY;
        final float inventoryScale;

        Appearance(String texture, RenderModel model, float scale, int facingOffset, float inventoryY, float inventoryScale) {
            this.texture = new ResourceLocation("riftflux", "textures/blocks/occultwhispers/" + texture + ".png");
            this.model = model;
            this.scale = scale;
            this.facingOffset = facingOffset;
            this.inventoryY = inventoryY;
            this.inventoryScale = inventoryScale;
        }

        @Override public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
            return type == ItemRenderType.ENTITY || type == ItemRenderType.EQUIPPED
                    || type == ItemRenderType.EQUIPPED_FIRST_PERSON || type == ItemRenderType.INVENTORY;
        }

        @Override public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
            return helper == ItemRendererHelper.BLOCK_3D || helper == ItemRendererHelper.INVENTORY_BLOCK
                    || type == ItemRenderType.ENTITY && helper == ItemRendererHelper.ENTITY_BOBBING;
        }

        @Override
        public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            GL11.glPushMatrix();
            if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
                GL11.glTranslatef(0.5F, 1.2F, 0.5F);
            } else if (type == ItemRenderType.INVENTORY) {
                GL11.glTranslatef(0, inventoryY, 0);
            } else {
                GL11.glTranslatef(0, 0.8F, 0);
            }
            float renderScale = type == ItemRenderType.INVENTORY ? inventoryScale : scale;
            GL11.glScalef(renderScale, renderScale, renderScale);
            GL11.glRotatef(180, 0, 0, 1);
            model.render(0.0625F);
            GL11.glPopMatrix();
        }
    }
}
