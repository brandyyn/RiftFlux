/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.IAttributeInstance
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.potion.Potion
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.GuiIngameForge
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$ElementType
 *  net.minecraftforge.client.event.RenderGameOverlayEvent$Pre
 *  net.minecraftforge.common.ForgeHooks
 *  org.lwjgl.opengl.GL11
 */
package zelda;

import com.voidsrift.riftflux.client.hud.HudHealthRowHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.ForgeHooks;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import zelda.Config;

public class GuiHUD
extends Gui {
    private static final int[] HEART_STAGE_TEXTURE_X = new int[]{200, 27, 18, 9, 0};
    private static final int HEALTH_PER_STEP = 1;
    private static final int STEPS_PER_HEART = 4;
    private static final float HEART_COLOR_OVERLAY_ALPHA = 0.85F;
    private Minecraft mc;
    protected final Random rand = new Random();
    public static final ResourceLocation hearts = new ResourceLocation("zelda", "textures/gui/icons.png");

    public GuiHUD(Minecraft mc) {
        this.mc = Minecraft.getMinecraft();
    }

    private void bind(ResourceLocation res) {
        this.mc.getTextureManager().bindTexture(res);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void armorGUI(RenderGameOverlayEvent.Pre event) {
        if (event == null) {
            return;
        }
        if (!Config.HEARTS_ENABLED) {
            return;
        }
        if (event.type == null) {
            return;
        }
        if (event.type.equals((Object)RenderGameOverlayEvent.ElementType.ARMOR)) {
            event.setCanceled(true);
            this.mc.mcProfiler.startSection("armor");
            ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
            int width = res.getScaledWidth();
            int height = res.getScaledHeight();
            GuiIngameForge cfr_ignored_0 = (GuiIngameForge)this.mc.ingameGUI;
            int left_height = GuiIngameForge.left_height;
            int healthRows = HudHealthRowHelper.getHealthRows(this.mc.thePlayer);
            GL11.glEnable((int)3042);
            int left = width / 2 - 91;
            int top = height - left_height;
            int level = ForgeHooks.getTotalArmorValue((EntityPlayer)this.mc.thePlayer);
            for (int i = 1; level > 0 && i < 20; i += 2) {
                if (i < level) {
                    this.drawTexturedModalRect(left, top - healthRows * 10, 34, 9, 9, 9);
                } else if (i == level) {
                    this.drawTexturedModalRect(left, top - healthRows * 10, 25, 9, 9, 9);
                } else if (i > level) {
                    this.drawTexturedModalRect(left, top - healthRows * 10, 16, 9, 9, 9);
                }
                left += 8;
            }
            left_height += 10;
            GL11.glDisable((int)3042);
            this.mc.mcProfiler.endSection();
        }
    }

    @SubscribeEvent
    public void heartGUI(RenderGameOverlayEvent.Pre event) {
        if (event == null) {
            return;
        }
        if (!Config.HEARTS_ENABLED) {
            return;
        }
        if (event.type == null) {
            return;
        }
        if (event.type.equals((Object)RenderGameOverlayEvent.ElementType.HEALTH)) {
            boolean highlight;
            event.setCanceled(true);
            this.bind(hearts);
            this.mc.mcProfiler.startSection("health");
            GL11.glEnable((int)3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            boolean bl = highlight = this.mc.thePlayer.hurtResistantTime / 3 % 2 == 1;
            if (this.mc.thePlayer.hurtResistantTime < 10) {
                highlight = false;
            }
            int health = MathHelper.ceiling_float_int((float)this.mc.thePlayer.getHealth());
            int healthLast = MathHelper.ceiling_float_int((float)this.mc.thePlayer.prevHealth);
            float healthMax = (float)HudHealthRowHelper.getHudMaxHealth(this.mc.thePlayer);
            int absorb = MathHelper.ceiling_float_int((float)this.mc.thePlayer.getAbsorptionAmount());
            int baseHearts = MathHelper.ceiling_float_int((float)(healthMax / 4.0f));
            int totalHearts = baseHearts + MathHelper.ceiling_float_int((float)absorb / 4.0f);
            boolean compactHearts = Config.HEART_COLOR_TIERS_ENABLED;
            int healthRows = compactHearts
                    ? 1
                    : MathHelper.ceiling_float_int((float)((float)totalHearts / 10.0f));
            int rowHeight = 10;
            this.rand.setSeed(this.mc.ingameGUI.getUpdateCounter() * 312871);
            ScaledResolution res = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
            int width = res.getScaledWidth();
            int height = res.getScaledHeight();
            GuiIngameForge cfr_ignored_0 = (GuiIngameForge)this.mc.ingameGUI;
            int left_height = GuiIngameForge.left_height;
            int left = width / 2 - 91;
            int top = height - left_height;
            left_height += healthRows * rowHeight;
            int regen = -1;
            if (this.mc.thePlayer.isPotionActive(Potion.regeneration)) {
                regen = this.mc.ingameGUI.getUpdateCounter() % 25;
            }
            int TOP = 9 * (this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled() ? 5 : 0);
            int BACKGROUND = highlight ? 25 : 16;
            int MARGIN = 16;
            if (this.mc.thePlayer.isPotionActive(Potion.poison)) {
                MARGIN += 36;
            } else if (this.mc.thePlayer.isPotionActive(Potion.wither)) {
                MARGIN += 72;
            }
            int absorbRemaining = absorb;
            int myRow = this.mc.thePlayer.isPotionActive(Potion.wither) ? 4 : (this.mc.thePlayer.isPotionActive(Potion.poison) ? 2 : 0);
            for (int i = totalHearts - 1; i >= 0; --i) {
                int row = compactHearts
                        ? 0
                        : MathHelper.ceiling_float_int((float)((float)(i + 1) / 10.0f)) - 1;
                int x = compactHearts ? left + i * 8 : left + i % 10 * 8;
                int y = top - row * rowHeight;
                if (health <= 4) {
                    y += this.rand.nextInt(2);
                }
                if (i == regen) {
                    y -= 2;
                }
                this.bind(icons);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.drawTexturedModalRect(x, y, BACKGROUND, TOP, 9, 9);
                this.bind(hearts);
                if (highlight) {
                    if (i * 2 + 1 < healthLast) {
                        this.drawTexturedModalRect(x, y, 0, 0, 9, 9);
                    } else if (i * 2 + 1 == healthLast) {
                        this.drawTexturedModalRect(x, y, 0, 0, 9, 9);
                    }
                }
                if ((float)absorbRemaining > 0.0f) {
                    int heartStage = HEART_STAGE_TEXTURE_X[MathHelper.clamp_int(
                            MathHelper.ceiling_float_int((float)absorbRemaining / (float)HEALTH_PER_STEP),
                            0,
                            STEPS_PER_HEART
                    )];
                    // Absorption slots are rendered from right to left. Use amount left for current
                    // absorption slot; total-heart index belongs only to normal-health slots.
                    this.drawHeartAt(x, y, heartStage, 6);
                    absorbRemaining -= HEALTH_PER_STEP * STEPS_PER_HEART;
                    continue;
                }
                int heartStage = HEART_STAGE_TEXTURE_X[MathHelper.clamp_int(
                        MathHelper.ceiling_float_int((float)health / (float)HEALTH_PER_STEP) - i * STEPS_PER_HEART,
                        0,
                        STEPS_PER_HEART
                )];
                this.drawHeartWithTierColor(x, y, heartStage, myRow, i);
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable((int)3042);
            this.mc.mcProfiler.endSection();
            this.bind(icons);
        }
    }

    private void drawHeartWithTierColor(int x, int y, int heartStageImage, int row, int heartIndex) {
        if (!Config.HEART_COLOR_TIERS_ENABLED || heartStageImage == HEART_STAGE_TEXTURE_X[0]) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawHeartAt(x, y, heartStageImage, row);
            return;
        }

        int color = Config.getHeartColorForIndex(heartIndex);
        if (color == 0xFFFFFF) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawHeartAt(x, y, heartStageImage, row);
            return;
        }

        // First preserve texture-pack shading and pixel shape, then add solid tier colour
        // from the texture's alpha channel so red source textures can become blue or green.
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawHeartAt(x, y, heartStageImage, row);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_RGB, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_RGB, GL13.GL_PRIMARY_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_ALPHA, GL11.GL_MODULATE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_ALPHA, GL11.GL_TEXTURE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE1_ALPHA, GL13.GL_PRIMARY_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND1_ALPHA, GL11.GL_SRC_ALPHA);
        GL11.glColor4f(
                ((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F,
                HEART_COLOR_OVERLAY_ALPHA
        );
        this.drawHeartAt(x, y, heartStageImage, row);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void drawHeartAt(int x, int y, int heartStageImage, int row) {
        this.drawTexturedModalRect(x, y, heartStageImage, row * 9, 9, 9);
    }
}
