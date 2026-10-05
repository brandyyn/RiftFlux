package com.voidsrift.riftflux.mixin;

import cpw.mods.fml.relauncher.FMLRelaunchLog;
import java.util.List;
import java.util.Set;
import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.lib.tree.AnnotationNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.InsnList;
import org.spongepowered.asm.lib.tree.InsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Disables FalseTweaks' mipmap workers only while RiftFlux owns the no-mipmap atlas path. */
public final class MipmapMixinPlugin implements IMixinConfigPlugin {
    private static final String FALSE_TWEAKS_MIXIN =
            "com.falsepattern.falsetweaks.mixin.mixins.client.mipmapfix.TextureMapMixin";

    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) { }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass,
            String mixinClassName, IMixinInfo mixinInfo) {
        // Priority 2000 applies after FalseTweaks (1000). Its injected worker
        // lifecycle must be removed together: starting workers without the
        // skipped join leaves the thread-local engine alive for the next atlas.
        for (MethodNode method : targetClass.methods) {
            if (!isFalseTweaksHandler(method)
                    || !(method.name.endsWith("initWorkers")
                    || method.name.endsWith("scheduleToThreads")
                    || method.name.endsWith("waitForWorkEnd"))) {
                continue;
            }
            method.instructions = new InsnList();
            method.instructions.add(new InsnNode(Opcodes.RETURN));
            method.tryCatchBlocks.clear();
            if (method.localVariables != null) {
                method.localVariables.clear();
            }
            method.maxStack = 0;
            FMLRelaunchLog.info("[RiftFlux] Disabled FalseTweaks mipmap worker handler %s (DisableMipmapping).",
                    method.name);
        }
    }

    private static boolean isFalseTweaksHandler(MethodNode method) {
        if (!method.desc.endsWith(")V") || method.visibleAnnotations == null) {
            return false;
        }
        for (AnnotationNode annotation : method.visibleAnnotations) {
            if (!"Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;".equals(annotation.desc)
                    || annotation.values == null) {
                continue;
            }
            for (int index = 0; index < annotation.values.size(); index += 2) {
                if ("mixin".equals(annotation.values.get(index))
                        && FALSE_TWEAKS_MIXIN.equals(annotation.values.get(index + 1))) {
                    return true;
                }
            }
        }
        return false;
    }
}
