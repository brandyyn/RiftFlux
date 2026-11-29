package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntitySupplyCart;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.EntityPainting.EnumArt;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Port of AstikorCarts' {@code SupplyCartRenderer}: the cart shows its four most common item kinds as flowers in a
 * basket, a stack of paintings, a spare wheel, or loose supplies. Armour is drawn as items (the original posed armour
 * models).
 */
public final class RenderSupplyCart extends RenderDrawn {
    public static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/entity/drawncarts/supply_cart.png");
    private static final ResourceLocation PAINTINGS = new ResourceLocation("textures/painting/paintings_kristoffer_zetterstrand.png");
    private static final EnumArt[] SMALL_ART = smallArt();
    private static final float SCALE = 0.0625F;
    private static final int SUPPLIES = 0;
    private static final int FLOWERS = 1;
    private static final int PAINTING = 2;
    private static final int WHEEL = 3;
    private final ItemStack[] cargo = new ItemStack[EntitySupplyCart.CARGO_SLOTS];
    private final Random rng = new Random();

    public RenderSupplyCart() {
        super(new ModelSupplyCart(), TEXTURE);
    }

    private static EnumArt[] smallArt() {
        int count = 0;
        for (EnumArt art : EnumArt.values()) {
            if (art.sizeX == 16 && art.sizeY == 16) {
                count++;
            }
        }
        EnumArt[] result = new EnumArt[count];
        int i = 0;
        for (EnumArt art : EnumArt.values()) {
            if (art.sizeX == 16 && art.sizeY == 16) {
                result[i++] = art;
            }
        }
        return result;
    }

    private static int kind(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemBlock && Block.getBlockFromItem(item) instanceof BlockFlower) {
            return FLOWERS;
        }
        if (item == Items.painting) {
            return PAINTING;
        }
        if (item == DrawnCartsContent.wheel) {
            return WHEEL;
        }
        return SUPPLIES;
    }

    @Override
    protected void renderContents(EntityDrawn entity, float delta) {
        EntitySupplyCart cart = (EntitySupplyCart) entity;
        int contents = -1;
        for (int i = 0; i < this.cargo.length; i++) {
            ItemStack stack = cart.getCargo(i);
            this.cargo[i] = stack;
            if (stack == null) {
                continue;
            }
            int kind = kind(stack);
            contents = contents < 0 || contents == kind ? kind : SUPPLIES;
        }
        if (contents < 0) {
            return;
        }
        GL11.glPushMatrix();
        ((ModelSupplyCart) this.model).body.postRender(SCALE);
        switch (contents) {
            case FLOWERS:
                renderFlowers();
                break;
            case PAINTING:
                renderPaintings(cart);
                break;
            case WHEEL:
                renderWheel();
                break;
            default:
                renderSupplies(cart);
                break;
        }
        GL11.glPopMatrix();
        for (int i = 0; i < this.cargo.length; i++) {
            this.cargo[i] = null;
        }
    }

    private void renderFlowers() {
        ((ModelSupplyCart) this.model).flowerBasket.render(SCALE);
        for (int i = 0; i < this.cargo.length; i++) {
            ItemStack stack = this.cargo[i];
            if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
                continue;
            }
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -0.7F, -0.1875F);
            GL11.glScalef(0.65F, 0.65F, 0.65F);
            GL11.glTranslatef(i % 2, 0.5F, i / 2 - 1.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            // The 1.18 block model spans 0..1; renderBlockAsItem draws it centred.
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            renderBlock(stack);
            GL11.glPopMatrix();
        }
    }

    private void renderWheel() {
        ModelSupplyCart model = (ModelSupplyCart) this.model;
        GL11.glPushMatrix();
        GL11.glTranslatef(1.18F, 0.1F, -0.15F);
        model.rightWheel.rotateAngleX = 0.9F;
        model.rightWheel.rotateAngleZ = 0.9424779F;
        model.rightWheel.render(SCALE);
        GL11.glPopMatrix();
    }

    private void renderPaintings(EntitySupplyCart cart) {
        this.renderManager.renderEngine.bindTexture(PAINTINGS);
        long seed = cart.getUniqueID().getMostSignificantBits() ^ cart.getUniqueID().getLeastSignificantBits();
        this.rng.setSeed(seed);
        int first = this.rng.nextInt(SMALL_ART.length);
        int count = 0;
        for (ItemStack stack : this.cargo) {
            if (stack != null) {
                count++;
            }
        }
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, -0.15625F, 0.0F);
        GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
        int n = 0;
        for (int i = 0; i < this.cargo.length; i++) {
            if (this.cargo[i] == null) {
                continue;
            }
            EnumArt art = SMALL_ART[(first + i) % SMALL_ART.length];
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, (n++ - (count - 1) * 0.5F) / count, -0.0625F * i);
            GL11.glRotatef(this.rng.nextFloat() * 180.0F, 0.0F, 0.0F, 1.0F);
            drawPainting(art);
            GL11.glPopMatrix();
        }
        GL11.glPopMatrix();
    }

    private static void drawPainting(EnumArt art) {
        float u0 = (art.offsetX + 16) / 256.0F;
        float u1 = art.offsetX / 256.0F;
        float v0 = (art.offsetY + 16) / 256.0F;
        float v1 = art.offsetY / 256.0F;
        float bu0 = 0.75F;
        float bu1 = 0.8125F;
        float bv0 = 0.0F;
        float bv1 = 0.0625F;
        float d = 0.03125F;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setNormal(0.0F, 0.0F, -1.0F);
        t.addVertexWithUV(0.5D, -0.5D, -d, u1, v0);
        t.addVertexWithUV(-0.5D, -0.5D, -d, u0, v0);
        t.addVertexWithUV(-0.5D, 0.5D, -d, u0, v1);
        t.addVertexWithUV(0.5D, 0.5D, -d, u1, v1);
        t.setNormal(0.0F, 0.0F, 1.0F);
        t.addVertexWithUV(0.5D, 0.5D, d, bu0, bv0);
        t.addVertexWithUV(-0.5D, 0.5D, d, bu1, bv0);
        t.addVertexWithUV(-0.5D, -0.5D, d, bu1, bv1);
        t.addVertexWithUV(0.5D, -0.5D, d, bu0, bv1);
        t.draw();
    }

    private void renderSupplies(EntitySupplyCart cart) {
        for (int i = 0; i < this.cargo.length; i++) {
            ItemStack stack = this.cargo[i];
            if (stack == null) {
                continue;
            }
            int ix = i % 2;
            int iz = i / 2;
            float x = (ix - 0.5F) * 11.0F / 16.0F;
            float z = (iz * 11.0F - 9.0F) / 16.0F;
            GL11.glPushMatrix();
            if (isBlock3d(stack)) {
                GL11.glTranslatef(x, -0.46F, z);
                GL11.glScalef(0.65F, 0.65F, 0.65F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                renderBlock(stack);
            } else {
                this.rng.setSeed(32L * i + Item.getIdFromItem(stack.getItem()));
                GL11.glTranslatef(x, -0.15F + ((ix + iz) % 2 == 0 ? 0.0F : 1.0E-4F), z);
                GL11.glScalef(0.7F, 0.7F, 0.7F);
                GL11.glRotatef(this.rng.nextFloat() * 180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                renderItem(cart.worldObj, stack);
                int copies = Math.min(stack.stackSize, (stack.stackSize - 1) / 16 + 2);
                for (int c = 1; c < copies; c++) {
                    GL11.glPushMatrix();
                    GL11.glRotatef(this.rng.nextFloat() * 180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef((this.rng.nextFloat() * 2.0F - 1.0F) * 0.05F,
                            (this.rng.nextFloat() * 2.0F - 1.0F) * 0.05F, -0.1F * c);
                    renderItem(cart.worldObj, stack);
                    GL11.glPopMatrix();
                }
            }
            GL11.glPopMatrix();
        }
    }
}
