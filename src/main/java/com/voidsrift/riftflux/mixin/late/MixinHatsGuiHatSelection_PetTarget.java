package com.voidsrift.riftflux.mixin.late;

import com.voidsrift.riftflux.compat.hats.HatsPetGuiCompat;
import hats.client.gui.GuiHatSelection;
import hats.common.entity.EntityHat;
import java.util.HashMap;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Routes the normal Hats selector to a RiftFlux roster pet when requested. */
@Mixin(value = GuiHatSelection.class, remap = false)
public abstract class MixinHatsGuiHatSelection_PetTarget {
    @Shadow
    public EntityHat hat;

    @Shadow
    public int colourR;

    @Shadow
    public int colourG;

    @Shadow
    public int colourB;

    @Shadow
    public int alpha;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$attachPetTarget(EntityPlayer player, CallbackInfo ci) {
        EntityHat petHat = HatsPetGuiCompat.attachGui((GuiHatSelection) (Object) this);
        if (petHat != null) {
            this.hat = petHat;
        }
    }

    @Inject(method = "initGui", at = @At("HEAD"))
    private void riftflux$initializePetHatState(CallbackInfo ci) {
        GuiHatSelection gui = (GuiHatSelection) (Object) this;
        if (!HatsPetGuiCompat.isTargetGui(gui)) {
            return;
        }
        EntityHat petHat = HatsPetGuiCompat.getActiveHat();
        if (petHat != null) {
            this.hat = petHat;
            this.colourR = petHat.getR();
            this.colourG = petHat.getG();
            this.colourB = petHat.getB();
            this.alpha = petHat.getA();
        }
    }

    @Inject(method = "drawPlayerOnGui", at = @At("HEAD"))
    private void riftflux$refreshPetHat(int x, int y, int scale, float mouseX, float mouseY, CallbackInfo ci) {
        HatsPetGuiCompat.refreshActiveHat(
                (GuiHatSelection) (Object) this,
                this.hat,
                this.colourR,
                this.colourG,
                this.colourB,
                this.alpha
        );
    }

    /**
     * Hats mutates its selected hat from actionPerformed.  Refresh immediately
     * so the preview updates on the same click instead of only after Done.
     */
    @Inject(method = "actionPerformed", at = @At("RETURN"))
    private void riftflux$refreshPetHatAfterSelection(GuiButton button, CallbackInfo ci) {
        GuiHatSelection gui = (GuiHatSelection) (Object) this;
        if (!HatsPetGuiCompat.isTargetGui(gui)) {
            return;
        }
        HatsPetGuiCompat.refreshActiveHat(
                gui,
                this.hat,
                this.colourR,
                this.colourG,
                this.colourB,
                this.alpha
        );
        EntityHat activeHat = HatsPetGuiCompat.getActiveHat();
        if (activeHat != null) {
            this.hat = activeHat;
        }
    }

    @Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
    private void riftflux$returnToSourceOnKey(char typedChar, int keyCode, CallbackInfo ci) {
        if (HatsPetGuiCompat.handleReturnKey((GuiHatSelection) (Object) this, keyCode)) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "drawPlayerOnGui",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/HashMap;get(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object riftflux$usePetHat(HashMap<?, ?> hats, Object key) {
        EntityHat petHat = HatsPetGuiCompat.getActiveHat();
        return petHat == null ? hats.get(key) : petHat;
    }

    @Inject(method = "exitAndUpdate", at = @At("HEAD"), cancellable = true)
    private void riftflux$savePetHat(CallbackInfo ci) {
        GuiHatSelection gui = (GuiHatSelection) (Object) this;
        if (!HatsPetGuiCompat.isTargetGui(gui)) {
            return;
        }
        HatsPetGuiCompat.commit(gui, this.hat, this.colourR, this.colourG, this.colourB, this.alpha);
        ci.cancel();
    }

    @Inject(method = "exitWithoutUpdate", at = @At("HEAD"), cancellable = true)
    private void riftflux$cancelPetHat(CallbackInfo ci) {
        GuiHatSelection gui = (GuiHatSelection) (Object) this;
        if (!HatsPetGuiCompat.isTargetGui(gui)) {
            return;
        }
        HatsPetGuiCompat.cancel(gui);
        ci.cancel();
    }

    @Inject(method = "onGuiClosed", at = @At("RETURN"))
    private void riftflux$clearPetTarget(CallbackInfo ci) {
        HatsPetGuiCompat.clearIf((GuiHatSelection) (Object) this);
    }
}
