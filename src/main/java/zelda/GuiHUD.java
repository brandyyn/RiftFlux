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
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.renderer.HeartTintRenderer;
import zelda.Config;

public class GuiHUD
extends Gui {
    private static final int[] HEART_STAGE_TEXTURE_X = new int[]{200, 27, 18, 9, 0};
    private static final int HEALTH_PER_STEP = 1;
    private static final int STEPS_PER_HEART = 4;
    private static final int NO_STORED_HEART_COLOR = Integer.MIN_VALUE;
    private static final ResourceLocation VANILLA_ICONS = new ResourceLocation("textures/gui/icons.png");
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
            int overlayRows = compactHearts ? Math.max(1, Config.HEART_COLOR_OVERLAY_ROWS) : 1;
            int healthRows = compactHearts
                    ? HudHealthRowHelper.getHealthRows(this.mc.thePlayer)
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
            if (Config.REGENERATION_HEART_SHAKE_ENABLED && this.mc.thePlayer.isPotionActive(Potion.regeneration)) {
                regen = compactHearts
                        ? this.getCompactRegenerationHeartIndex(health)
                        : this.mc.ingameGUI.getUpdateCounter() % 25;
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
            if (compactHearts) {
                this.renderCompactHearts(
                        left,
                        top,
                        totalHearts,
                        baseHearts,
                        health,
                        healthLast,
                        absorb,
                        regen,
                        highlight,
                        BACKGROUND,
                        TOP,
                        myRow,
                        overlayRows
                );
            } else {
                for (int i = totalHearts - 1; i >= 0; --i) {
                    int row = MathHelper.ceiling_float_int((float)((float)(i + 1) / 10.0f)) - 1;
                    int x = left + i % 10 * 8;
                    int y = top - row * rowHeight;
                    if (Config.LOW_HEALTH_HEART_SHAKE_ENABLED && health <= 4) {
                        y += this.rand.nextInt(2);
                    }
                    if (i == regen) {
                        y -= 2;
                    }
                    boolean absorptionSlot = (float)absorbRemaining > 0.0f;
                    int heartColor = absorptionSlot
                            ? HeartColorData.NO_TINT
                            : this.getStoredOrTierHeartColor(i);
                    this.drawHeartBackground(x, y, BACKGROUND, TOP, heartColor);
                    if (highlight) {
                        this.bind(hearts);
                        if (i * 2 + 1 < healthLast) {
                            this.drawTexturedModalRect(x, y, 0, 0, 9, 9);
                        } else if (i * 2 + 1 == healthLast) {
                            this.drawTexturedModalRect(x, y, 0, 0, 9, 9);
                        }
                    }
                    if (absorptionSlot) {
                        this.bind(hearts);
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
                    this.drawHeartWithColor(x, y, heartStage, myRow, heartColor);
                }
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable((int)3042);
            this.mc.mcProfiler.endSection();
            this.bind(icons);
        }
    }

    /**
     * Render the compact mode as ten TConstruct-style overlay slots. Each logical
     * heart keeps its eaten colour, while rows after the configured overlay limit
     * reuse the same screen slots instead of extending the HUD off-screen.
     * Backgrounds are drawn first, then fills from low to high so the border tier
     * never replaces a stored heart fill colour.
     */
    private void renderCompactHearts(
            int left,
            int top,
            int totalHearts,
            int baseHearts,
            int health,
            int healthLast,
            int absorb,
            int regen,
            boolean highlight,
            int background,
            int topTexture,
            int row,
            int overlayRows
    ) {
        int jitter = Config.LOW_HEALTH_HEART_SHAKE_ENABLED && health <= 4 ? this.rand.nextInt(2) : 0;
        int rows = Math.max(1, overlayRows);
        int normalRows = Math.max(1, Math.min(rows,
                MathHelper.ceiling_float_int((float)baseHearts / 10.0f)));
        int absorptionStartSlot = Math.min(baseHearts, normalRows * 10);
        for (int i = 0; i < totalHearts; ++i) {
            boolean absorptionSlot = i >= baseHearts;
            int slot = absorptionSlot ? absorptionStartSlot + i - baseHearts : i;
            int x = left + slot % 10 * 8;
            int rowInOverlay = absorptionSlot ? slot / 10 : i / 10 % rows;
            int y = top - rowInOverlay * 10 + jitter - (i == regen ? 2 : 0);
            int heartStage = i < baseHearts
                    ? MathHelper.clamp_int(
                            MathHelper.ceiling_float_int((float)health / (float)HEALTH_PER_STEP)
                                    - i * STEPS_PER_HEART,
                            0,
                            STEPS_PER_HEART
                    )
                    : 0;
            boolean heartIsActive = heartStage > 0 || i == regen;
            if (i < baseHearts && !heartIsActive && i >= rows * 10) {
                // Let a lost overlay layer reveal the still-visible border underneath it.
                continue;
            }
            int borderColor = i >= baseHearts || !heartIsActive
                    ? HeartColorData.NO_TINT
                    : this.getCompactOverlayBorderColor(i, rows);
            this.drawHeartBackground(x, y, background, topTexture, borderColor, heartStage, row);
        }

        for (int i = 0; i < baseHearts; ++i) {
            int x = left + i % 10 * 8;
            int rowInOverlay = i / 10 % rows;
            int y = top - rowInOverlay * 10 + jitter - (i == regen ? 2 : 0);
            int heartColor = this.getStoredOrTierHeartColor(i);
            if (highlight) {
                this.bind(hearts);
                if (i * 2 + 1 < healthLast || i * 2 + 1 == healthLast) {
                    this.drawTexturedModalRect(x, y, 0, 0, 9, 9);
                }
            }
            int heartStage = HEART_STAGE_TEXTURE_X[MathHelper.clamp_int(
                    MathHelper.ceiling_float_int((float)health / (float)HEALTH_PER_STEP) - i * STEPS_PER_HEART,
                    0,
                    STEPS_PER_HEART
            )];
            this.drawHeartWithColor(x, y, heartStage, row, heartColor);
        }

        int absorptionSlots = totalHearts - baseHearts;
        for (int i = baseHearts; i < totalHearts; ++i) {
            int slot = absorptionStartSlot + i - baseHearts;
            int x = left + slot % 10 * 8;
            int rowInOverlay = slot / 10;
            int y = top - rowInOverlay * 10 + jitter - (i == regen ? 2 : 0);
            int absorptionPoints = absorb - (absorptionSlots - 1 - (i - baseHearts)) * STEPS_PER_HEART;
            int heartStage = HEART_STAGE_TEXTURE_X[MathHelper.clamp_int(
                    MathHelper.ceiling_float_int((float)absorptionPoints / (float)HEALTH_PER_STEP),
                    0,
                    STEPS_PER_HEART
            )];
            this.bind(hearts);
            this.drawHeartAt(x, y, heartStage, 6);
        }
    }

    private int getCompactRegenerationHeartIndex(int health) {
        if (health <= 0) {
            return -1;
        }

        int visibleHeartCount = MathHelper.ceiling_float_int(
                (float)health / (float)(HEALTH_PER_STEP * STEPS_PER_HEART)
        );
        int topLayerStart = (visibleHeartCount - 1) / 10 * 10;
        int topLayerSize = visibleHeartCount - topLayerStart;
        return topLayerStart + this.mc.ingameGUI.getUpdateCounter() % Math.max(1, topLayerSize);
    }

    private int getCompactOverlayBorderColor(int heartIndex, int overlayRows) {
        int slotsPerOverlay = Math.max(1, overlayRows) * 10;
        if (!Config.HEART_COLOR_TIERS_ENABLED || heartIndex < slotsPerOverlay) {
            return HeartColorData.NO_TINT;
        }

        // Keep each overlay slot's colour stable as more hearts are added.
        // With two rows, indices 20-39 use tier 10 and indices 40-59 use 20.
        int overlayGroup = heartIndex / slotsPerOverlay;
        return this.getConfiguredTierHeartColor(overlayGroup * 10);
    }

    private int getStoredOrTierHeartColor(int heartIndex) {
        int storedColor = this.getStoredHeartColor(heartIndex);
        if (storedColor != NO_STORED_HEART_COLOR) {
            return storedColor;
        }
        return this.getConfiguredTierHeartColor(heartIndex);
    }

    private void drawHeartBackground(int x, int y, int u, int v, int color) {
        if (color == HeartColorData.NO_TINT) {
            this.bind(icons);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexturedModalRect(x, y, u, v, 9, 9);
            return;
        }

        HeartTintRenderer.renderTintedHudShape(
                this.mc.getTextureManager(),
                VANILLA_ICONS,
                x,
                y,
                u,
                v,
                9,
                9,
                this.zLevel,
                color
        );
    }

    private void drawHeartBackground(int x, int y, int u, int v, int color, int heartStage, int row) {
        if (color == HeartColorData.NO_TINT || heartStage <= 0 || heartStage >= STEPS_PER_HEART) {
            this.drawHeartBackground(x, y, u, v, color);
            return;
        }

        HeartTintRenderer.renderTintedHudShapeMasked(
                this.mc.getTextureManager(),
                VANILLA_ICONS,
                u,
                v,
                hearts,
                HEART_STAGE_TEXTURE_X[heartStage],
                row * 9,
                x,
                y,
                9,
                9,
                this.zLevel,
                color
        );
    }

    private void drawHeartWithColor(int x, int y, int heartStageImage, int row, int color) {
        if (color == HeartColorData.NO_TINT) {
            this.bind(hearts);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawHeartAt(x, y, heartStageImage, row);
            return;
        }

        HeartTintRenderer.renderHudIcon(
                this.mc.getTextureManager(),
                hearts,
                x,
                y,
                heartStageImage,
                row * 9,
                9,
                9,
                this.zLevel,
                color
        );
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int getConfiguredTierHeartColor(int heartIndex) {
        if (!Config.HEART_COLOR_TIERS_ENABLED || heartIndex < 0
                || Config.HEART_COLOR_TIER_THRESHOLDS == null
                || Config.HEART_COLOR_TIER_COLORS == null) {
            return HeartColorData.NO_TINT;
        }

        int tierCount = Math.min(
                Config.HEART_COLOR_TIER_THRESHOLDS.length,
                Config.HEART_COLOR_TIER_COLORS.length
        );
        int color = HeartColorData.NO_TINT;
        for (int i = 0; i < tierCount; ++i) {
            if (Config.HEART_COLOR_TIER_THRESHOLDS[i] > heartIndex) {
                break;
            }
            color = Config.HEART_COLOR_TIER_COLORS[i] & 0xFFFFFF;
        }
        return color;
    }

    private int getStoredHeartColor(int heartIndex) {
        if (this.mc.thePlayer == null || heartIndex < 0) {
            return NO_STORED_HEART_COLOR;
        }
        ExtendedPlayerProperties properties = ExtendedPlayerProperties.get(this.mc.thePlayer);
        if (properties == null) {
            return NO_STORED_HEART_COLOR;
        }
        int baseHeartCount = Math.max(0, Config.STARTING_HEARTS);
        return properties.getHeartCrystalColorForBonusVisualIndex(heartIndex - baseHeartCount);
    }

    public void drawHeartAt(int x, int y, int heartStageImage, int row) {
        this.drawTexturedModalRect(x, y, heartStageImage, row * 9, 9, 9);
    }
}
