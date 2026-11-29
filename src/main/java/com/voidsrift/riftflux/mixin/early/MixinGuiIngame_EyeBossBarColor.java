package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import com.voidsrift.riftflux.client.BossBarClassification;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.boss.BossStatus;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(GuiIngame.class)
public abstract class MixinGuiIngame_EyeBossBarColor extends Gui {
    @Shadow
    protected Minecraft mc;

    @Inject(method = "renderBossHealth", at = @At("HEAD"), cancellable = true)
    private void riftflux$renderCustomBossBar(CallbackInfo ci) {
        int kind = BossBarClassification.get(BossStatus.bossName);
        boolean eyeOfCthulhu = (kind & BossBarClassification.EYE) != 0;
        boolean voidGod = (kind & BossBarClassification.VOID_GOD) != 0;
        if (!eyeOfCthulhu && !voidGod) {
            return;
        }

        if (BossStatus.bossName == null || BossStatus.statusBarTime <= 0) {
            ci.cancel();
            return;
        }

        --BossStatus.statusBarTime;
        FontRenderer fontRenderer = this.mc.fontRenderer;
        ScaledResolution scaled = ScaledResolutionCache.get(this.mc);
        int width = scaled.getScaledWidth();
        int barWidth = 182;
        int x = width / 2 - barWidth / 2;
        int y = 12;
        int fill = (int) (BossStatus.healthScale * (float) (barWidth + 1));

        this.drawTexturedModalRect(x, y, 0, 74, barWidth, 5);
        this.drawTexturedModalRect(x, y, 0, 74, barWidth, 5);
        if (fill > 0) {
            if (voidGod) {
                GL11.glColor4f(0.32F, 0.04F, 0.42F, 1.0F);
            } else {
                GL11.glColor4f(0.9F, 0.15F, 0.15F, 1.0F);
            }
            this.drawTexturedModalRect(x, y, 0, 79, fill, 5);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        String name = BossStatus.bossName;
        fontRenderer.drawStringWithShadow(
                name,
                width / 2 - fontRenderer.getStringWidth(name) / 2,
                y - 10,
                voidGod ? 0xFFAA00 : 0xFFFFFF);
        this.mc.getTextureManager().bindTexture(icons);
        ci.cancel();
    }

}
