package com.voidsrift.riftflux.mixin.early.signpicture;

import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.ChatLine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Preserve SignPicture's live grouping/loading checks without quadratic ArrayList front insertion. */
@Pseudo
@Mixin(targets = "com.kamesuta.mc.signpic.render.CustomChatRender$PicChatHook", remap = false)
public abstract class MixinPicChatHook_LinearRebuild {
    @Shadow @Final private List<ChatLine> chatLinesHook;
    @Shadow @Final private List<ChatLine> chatList;
    @Unique private boolean riftflux$rebuilding;

    @Inject(method = "updateLines", at = @At("HEAD"), require = 1)
    private void riftflux$beginRebuild(CallbackInfo ci) {
        riftflux$rebuilding = false;
    }

    @Redirect(method = "updateLines", at = @At(value = "INVOKE",
            target = "Ljava/util/List;add(ILjava/lang/Object;)V"), require = 3, expect = 3)
    private void riftflux$appendLine(List<Object> lines, int index, Object line) {
        // All three installed 2.8.0 call sites insert at zero. Reverse each completed list once instead.
        lines.add(line);
    }

    @Inject(method = "updateLines", at = @At(value = "INVOKE",
            target = "Ljava/util/List;iterator()Ljava/util/Iterator;", ordinal = 1), require = 1)
    private void riftflux$restoreGroupingOrder(CallbackInfo ci) {
        Collections.reverse(chatList);
        riftflux$rebuilding = true;
    }

    @Inject(method = "updateLines", at = @At("RETURN"), require = 1)
    private void riftflux$restoreDisplayOrder(CallbackInfo ci) {
        // The disabled-feature early return must leave the existing chat list alone.
        if (riftflux$rebuilding) {
            Collections.reverse(chatLinesHook);
            riftflux$rebuilding = false;
        }
    }
}
