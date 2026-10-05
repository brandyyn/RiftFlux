package com.voidsrift.riftflux.mixin;

import cpw.mods.fml.relauncher.FMLRelaunchLog;
import java.util.List;
import java.util.Set;
import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.lib.Type;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.lib.tree.InsnList;
import org.spongepowered.asm.lib.tree.InsnNode;
import org.spongepowered.asm.lib.tree.MethodNode;
import org.spongepowered.asm.lib.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Plugin for RiftFlux's dropped item limiter, which replaces Angelica's. Registered only while
 * EnableDroppedItemRenderTweaks is on (see RFEarlyMixins).
 *
 * <p>Angelica patches its own limiter into RenderGlobal whenever its Dynamic Item Render Distance option is on at
 * launch. RiftFlux's mixin has a higher priority, so it is applied after Angelica's; this plugin then empties
 * Angelica's two handler methods so they cost nothing and never hide items. Angelica's option itself is kept as
 * the in-game on/off switch for RiftFlux's limiter.
 */
public final class ItemRenderMixinPlugin implements IMixinConfigPlugin {
    private static final String ANGELICA_RESET_HANDLER = "sodium$resetEntitycount";
    private static final String ANGELICA_GATE_HANDLER = "sodium$renderEntityItems";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        for (MethodNode method : targetClass.methods) {
            // Mixin prefixes merged handler names (for example localvar$zzb000$sodium$renderEntityItems).
            if (method.name.endsWith(ANGELICA_RESET_HANDLER) || method.name.endsWith(ANGELICA_GATE_HANDLER)) {
                neutralize(method);
                FMLRelaunchLog.info("[RiftFlux] Replaced Angelica dropped item limiter handler %s with RiftFlux's.", method.name);
            }
        }
    }

    /** Void handlers just return; the gate handler returns its incoming flag unchanged. */
    private static void neutralize(MethodNode method) {
        Type returnType = Type.getReturnType(method.desc);
        InsnList body = new InsnList();
        if (returnType.getSort() == Type.BOOLEAN) {
            int flagIndex = (method.access & Opcodes.ACC_STATIC) != 0 ? 0 : 1;
            body.add(new VarInsnNode(Opcodes.ILOAD, flagIndex));
            body.add(new InsnNode(Opcodes.IRETURN));
        } else {
            body.add(new InsnNode(Opcodes.RETURN));
        }
        method.instructions = body;
        method.tryCatchBlocks.clear();
        if (method.localVariables != null) {
            method.localVariables.clear();
        }
        method.maxStack = 1;
    }
}
