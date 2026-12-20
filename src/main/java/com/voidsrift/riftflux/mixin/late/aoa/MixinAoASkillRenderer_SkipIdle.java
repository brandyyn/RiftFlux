package com.voidsrift.riftflux.mixin.late.aoa;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eliminates all 16 Advent of Ascension skill renderers' per-RenderTickEvent (START + END)
 * ConfigurationHelper allocations when a GUI is open or KeyPressEvent.skills is false, and
 * caches ScaledResolution when the skill HUD is open.
 */
@Pseudo
@Mixin(
        targets = {
                "net.nevermine.skill.anima.animaRenderer",
                "net.nevermine.skill.augury.auguryRenderer",
                "net.nevermine.skill.butchery.butcheryRenderer",
                "net.nevermine.skill.creation.creationSkillRenderer",
                "net.nevermine.skill.expedition.expeditionRenderer",
                "net.nevermine.skill.extraction.extractionRenderer",
                "net.nevermine.skill.foraging.foragingRenderer",
                "net.nevermine.skill.hauling.haulingRenderer",
                "net.nevermine.skill.hermetism.hermetismRenderer",
                "net.nevermine.skill.hunter.hunterRenderer",
                "net.nevermine.skill.infusion.infusionRenderer",
                "net.nevermine.skill.innervation.innervationRenderer",
                "net.nevermine.skill.logging.loggingRenderer",
                "net.nevermine.skill.robbery.robberyRenderer",
                "net.nevermine.skill.runation.runationRenderer",
                "net.nevermine.skill.vulcanism.vulcanismRenderer"
        },
        remap = false
)
public abstract class MixinAoASkillRenderer_SkipIdle {

    @Shadow(remap = false)
    Minecraft mc;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_SKILLS_ENABLED = riftflux$resolveSkillsFlag();

    @Unique
    private static MethodHandle riftflux$resolveSkillsFlag() {
        try {
            Class<?> cls = Class.forName("net.nevermine.event.player.KeyPressEvent");
            Field f = cls.getField("skills");
            return MethodHandles.lookup().unreflectGetter(f)
                    .asType(MethodType.methodType(boolean.class));
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "onRender(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipIdleSkillRender(TickEvent.RenderTickEvent event, CallbackInfo ci) {
        Minecraft client = this.mc;
        if (client == null || client.currentScreen != null) {
            ci.cancel();
            return;
        }
        if (RIFTFLUX$GET_SKILLS_ENABLED != null) {
            try {
                if (!(boolean) RIFTFLUX$GET_SKILLS_ENABLED.invokeExact()) {
                    ci.cancel();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @Redirect(
            method = "onTickRender()V",
            at = @At(
                    value = "NEW",
                    target = "(Lnet/minecraft/client/Minecraft;II)Lnet/minecraft/client/gui/ScaledResolution;"
            ),
            require = 0
    )
    private ScaledResolution riftflux$cacheScaledResolution(Minecraft client, int width, int height) {
        return ScaledResolutionCache.get(client, width, height);
    }
}
