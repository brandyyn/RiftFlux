package com.voidsrift.riftflux.mixin.late.signpic;

import java.util.List;
import net.minecraft.client.gui.ChatLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches SignPicture's CustomChatRender$PicChatHook.updateLines() when chat lines have not changed
 * and no SignPic picture lines are present, avoiding O(N^2) ArrayList front-insertions and
 * LinkedList/PicChatID allocations on every HUD frame.
 */
@Pseudo
@Mixin(targets = "com.kamesuta.mc.signpic.render.CustomChatRender$PicChatHook", remap = false)
public abstract class MixinSignPicChatHook_CacheLines {

    @Shadow(remap = false)
    private List<ChatLine> chatLinesHook;

    @Shadow(remap = false)
    private List<ChatLine> chatList;

    @Shadow(remap = false)
    public abstract boolean isEnable();

    @Shadow(remap = false)
    public abstract int getLineSplit();

    @Unique
    private boolean riftflux$cached;

    @Unique
    private boolean riftflux$hasPicLines;

    @Unique
    private int riftflux$lastSize;

    @Unique
    private int riftflux$lastSplit;

    @Unique
    private ChatLine riftflux$lastFirst;

    @Unique
    private ChatLine riftflux$lastLast;

    @Inject(method = "updateLines()V", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$skipUnchangedChatLines(CallbackInfo ci) {
        if (!this.isEnable()) {
            this.riftflux$cached = false;
            this.riftflux$lastFirst = null;
            this.riftflux$lastLast = null;
            ci.cancel();
            return;
        }
        List<ChatLine> hook = this.chatLinesHook;
        if (hook == null) {
            return;
        }
        if (this.riftflux$cached && !this.riftflux$hasPicLines) {
            int size = hook.size();
            int split = this.getLineSplit();
            if (size == this.riftflux$lastSize && split == this.riftflux$lastSplit) {
                if (size == 0 || (hook.get(0) == this.riftflux$lastFirst && hook.get(size - 1) == this.riftflux$lastLast)) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "updateLines()V", at = @At("RETURN"), remap = false, require = 1)
    private void riftflux$recordChatLinesState(CallbackInfo ci) {
        List<ChatLine> hook = this.chatLinesHook;
        if (hook == null || !this.isEnable()) {
            this.riftflux$cached = false;
            this.riftflux$lastFirst = null;
            this.riftflux$lastLast = null;
            return;
        }
        int size = hook.size();
        this.riftflux$lastSize = size;
        this.riftflux$lastSplit = this.getLineSplit();
        this.riftflux$lastFirst = size > 0 ? hook.get(0) : null;
        this.riftflux$lastLast = size > 0 ? hook.get(size - 1) : null;
        this.riftflux$hasPicLines = this.chatList != null && size != this.chatList.size();
        this.riftflux$cached = true;
    }
}
