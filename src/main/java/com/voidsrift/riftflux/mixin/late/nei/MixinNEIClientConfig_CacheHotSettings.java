package com.voidsrift.riftflux.mixin.late.nei;

import codechicken.lib.config.ConfigTag;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.config.ConfigSet;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Caches resolved ConfigTag references for NEI's per-frame boolean settings
 * ("inventory.widgetsenabled", "inventory.hidden", "world.highlight_tips"), avoiding repeated
 * dotted-path parsing and dual ConfigSet HashMap lookups on every RenderTickEvent and overlay pass.
 * Invalidates automatically whenever NEIClientConfig.world or global ConfigSet references change,
 * whenever any GUI screen is open (so live option edits apply immediately), or when the underlying
 * ConfigTag's string value changes.
 */
@Mixin(value = NEIClientConfig.class, remap = false)
public abstract class MixinNEIClientConfig_CacheHotSettings {
    @Shadow
    public static ConfigSet global;

    @Shadow
    public static ConfigSet world;

    @Unique private static ConfigSet riftflux$cachedWorld;
    @Unique private static ConfigSet riftflux$cachedGlobal;
    @Unique private static boolean riftflux$inGuiLast;

    @Unique private static ConfigTag riftflux$widgetsWorldTag;
    @Unique private static boolean riftflux$widgetsWorldChecked;
    @Unique private static ConfigTag riftflux$widgetsGlobalTag;
    @Unique private static ConfigTag riftflux$widgetsLastTag;
    @Unique private static String riftflux$widgetsValueRef;
    @Unique private static boolean riftflux$widgetsBool;

    @Unique private static ConfigTag riftflux$hiddenWorldTag;
    @Unique private static boolean riftflux$hiddenWorldChecked;
    @Unique private static ConfigTag riftflux$hiddenGlobalTag;
    @Unique private static ConfigTag riftflux$hiddenLastTag;
    @Unique private static String riftflux$hiddenValueRef;
    @Unique private static boolean riftflux$hiddenBool;

    @Unique private static ConfigTag riftflux$tipsWorldTag;
    @Unique private static boolean riftflux$tipsWorldChecked;
    @Unique private static ConfigTag riftflux$tipsGlobalTag;
    @Unique private static ConfigTag riftflux$tipsLastTag;
    @Unique private static String riftflux$tipsValueRef;
    @Unique private static boolean riftflux$tipsBool;

    @Unique
    private static boolean riftflux$syncStateAndCheckInGui() {
        ConfigSet w = world;
        ConfigSet g = global;
        Minecraft mc = Minecraft.getMinecraft();
        boolean inGui = mc != null && mc.currentScreen != null;
        if (w != riftflux$cachedWorld || g != riftflux$cachedGlobal || inGui != riftflux$inGuiLast) {
            riftflux$cachedWorld = w;
            riftflux$cachedGlobal = g;
            riftflux$inGuiLast = inGui;
            riftflux$widgetsWorldTag = null;
            riftflux$widgetsWorldChecked = false;
            riftflux$widgetsGlobalTag = null;
            riftflux$widgetsLastTag = null;
            riftflux$widgetsValueRef = null;
            riftflux$hiddenWorldTag = null;
            riftflux$hiddenWorldChecked = false;
            riftflux$hiddenGlobalTag = null;
            riftflux$hiddenLastTag = null;
            riftflux$hiddenValueRef = null;
            riftflux$tipsWorldTag = null;
            riftflux$tipsWorldChecked = false;
            riftflux$tipsGlobalTag = null;
            riftflux$tipsLastTag = null;
            riftflux$tipsValueRef = null;
        }
        return inGui;
    }

    @WrapOperation(
            method = "getBooleanSetting(Ljava/lang/String;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/nei/NEIClientConfig;getSetting(Ljava/lang/String;)Lcodechicken/lib/config/ConfigTag;"
            ),
            require = 1
    )
    private static ConfigTag riftflux$cacheHotSettingTag(String key, Operation<ConfigTag> original) {
        if ("inventory.widgetsenabled".equals(key)) {
            if (riftflux$syncStateAndCheckInGui()) {
                return original.call(key);
            }
            ConfigSet w = world;
            if (w != null && w.config != null) {
                if (!riftflux$widgetsWorldChecked) {
                    riftflux$widgetsWorldTag = w.config.getTag(key, false);
                    riftflux$widgetsWorldChecked = true;
                }
                if (riftflux$widgetsWorldTag != null && riftflux$widgetsWorldTag.value != null) {
                    riftflux$widgetsLastTag = riftflux$widgetsWorldTag;
                    return riftflux$widgetsWorldTag;
                }
            }
            if (riftflux$widgetsGlobalTag != null) {
                riftflux$widgetsLastTag = riftflux$widgetsGlobalTag;
                return riftflux$widgetsGlobalTag;
            }
            ConfigTag resolved = original.call(key);
            riftflux$widgetsGlobalTag = resolved;
            riftflux$widgetsLastTag = resolved;
            return resolved;
        }
        if ("inventory.hidden".equals(key)) {
            if (riftflux$syncStateAndCheckInGui()) {
                return original.call(key);
            }
            ConfigSet w = world;
            if (w != null && w.config != null) {
                if (!riftflux$hiddenWorldChecked) {
                    riftflux$hiddenWorldTag = w.config.getTag(key, false);
                    riftflux$hiddenWorldChecked = true;
                }
                if (riftflux$hiddenWorldTag != null && riftflux$hiddenWorldTag.value != null) {
                    riftflux$hiddenLastTag = riftflux$hiddenWorldTag;
                    return riftflux$hiddenWorldTag;
                }
            }
            if (riftflux$hiddenGlobalTag != null) {
                riftflux$hiddenLastTag = riftflux$hiddenGlobalTag;
                return riftflux$hiddenGlobalTag;
            }
            ConfigTag resolved = original.call(key);
            riftflux$hiddenGlobalTag = resolved;
            riftflux$hiddenLastTag = resolved;
            return resolved;
        }
        if ("world.highlight_tips".equals(key)) {
            if (riftflux$syncStateAndCheckInGui()) {
                return original.call(key);
            }
            ConfigSet w = world;
            if (w != null && w.config != null) {
                if (!riftflux$tipsWorldChecked) {
                    riftflux$tipsWorldTag = w.config.getTag(key, false);
                    riftflux$tipsWorldChecked = true;
                }
                if (riftflux$tipsWorldTag != null && riftflux$tipsWorldTag.value != null) {
                    riftflux$tipsLastTag = riftflux$tipsWorldTag;
                    return riftflux$tipsWorldTag;
                }
            }
            if (riftflux$tipsGlobalTag != null) {
                riftflux$tipsLastTag = riftflux$tipsGlobalTag;
                return riftflux$tipsGlobalTag;
            }
            ConfigTag resolved = original.call(key);
            riftflux$tipsGlobalTag = resolved;
            riftflux$tipsLastTag = resolved;
            return resolved;
        }
        return original.call(key);
    }

    @WrapOperation(
            method = "getBooleanSetting(Ljava/lang/String;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lcodechicken/lib/config/ConfigTag;getBooleanValue()Z"
            ),
            require = 1
    )
    private static boolean riftflux$cacheHotBooleanParse(ConfigTag tag, Operation<Boolean> original) {
        if (tag != null) {
            String value = tag.value;
            if (tag == riftflux$widgetsLastTag) {
                if (value != null && value == riftflux$widgetsValueRef) {
                    return riftflux$widgetsBool;
                }
                boolean parsed = original.call(tag);
                if (value != null) {
                    riftflux$widgetsValueRef = value;
                    riftflux$widgetsBool = parsed;
                }
                return parsed;
            }
            if (tag == riftflux$hiddenLastTag) {
                if (value != null && value == riftflux$hiddenValueRef) {
                    return riftflux$hiddenBool;
                }
                boolean parsed = original.call(tag);
                if (value != null) {
                    riftflux$hiddenValueRef = value;
                    riftflux$hiddenBool = parsed;
                }
                return parsed;
            }
            if (tag == riftflux$tipsLastTag) {
                if (value != null && value == riftflux$tipsValueRef) {
                    return riftflux$tipsBool;
                }
                boolean parsed = original.call(tag);
                if (value != null) {
                    riftflux$tipsValueRef = value;
                    riftflux$tipsBool = parsed;
                }
                return parsed;
            }
        }
        return original.call(tag);
    }
}
