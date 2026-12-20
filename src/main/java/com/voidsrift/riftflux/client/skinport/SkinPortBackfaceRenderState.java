package com.voidsrift.riftflux.client.skinport;

import com.voidsrift.riftflux.mixinhooks.SkinPortArmPartFlag;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

import it.unimi.dsi.fastutil.booleans.BooleanArrayList;

/**
 * Marks the synchronous SkinPort arm-render window. Only registered arm
 * trees use the backface path; the rest of the player model keeps normal
 * face culling so body, leg, and unrelated overlay backfaces cannot leak
 * through the model.
 */
public final class SkinPortBackfaceRenderState {
    private static final boolean ANGELICA_LOADED =
            com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private static final ThreadLocal<BooleanArrayList> CULL_SCOPES =
            new ThreadLocal<BooleanArrayList>() {
                @Override
                protected BooleanArrayList initialValue() {
                    return new BooleanArrayList(4);
                }
            };
    private static final ThreadLocal<ModelRenderer> FIRST_PERSON_LEFT_ARM =
            new ThreadLocal<ModelRenderer>();
    private static final ThreadLocal<ModelRenderer> FIRST_PERSON_RIGHT_ARM =
            new ThreadLocal<ModelRenderer>();
    // Open scopes across all threads. ModelRenderer.render consults this state for
    // every model part in the game, so it bails out on this field before any
    // ThreadLocal or map lookup. Only the thread that opened a scope relies on
    // a nonzero value; others that observe one still check their own ThreadLocal.
    private static int openCullScopes;
    private static int openLeftArmScopes;

    private SkinPortBackfaceRenderState() {
    }

    /** Registers an arm root and all of its sleeve/custom child parts. */
    public static void registerArmPartTree(ModelRenderer part) {
        if (part == null || !(part instanceof SkinPortArmPartFlag)) {
            return;
        }
        SkinPortArmPartFlag flag = (SkinPortArmPartFlag) part;
        if (flag.riftflux$isSkinPortArmPart()) {
            return;
        }
        flag.riftflux$setSkinPortArmPart(true);
        if (part.childModels != null) {
            for (Object child : part.childModels) {
                if (child instanceof ModelRenderer) {
                    registerArmPartTree((ModelRenderer) child);
                }
            }
        }
    }

    public static void begin() {
        CULL_SCOPES.get().add(isCullEnabled());
        openCullScopes++;
    }

    /** Marks the actual left arm while Battlegear delegates its empty-hand draw to SkinPort. */
    public static ModelRenderer beginFirstPersonLeftArm(ModelRenderer leftArm) {
        ModelRenderer previous = FIRST_PERSON_LEFT_ARM.get();
        FIRST_PERSON_LEFT_ARM.set(leftArm);
        openLeftArmScopes++;
        return previous;
    }

    public static void endFirstPersonLeftArm(ModelRenderer previous) {
        openLeftArmScopes--;
        if (previous == null) {
            FIRST_PERSON_LEFT_ARM.remove();
        } else {
            FIRST_PERSON_LEFT_ARM.set(previous);
        }
    }

    public static ModelRenderer getFirstPersonLeftArm() {
        return openLeftArmScopes == 0 ? null : FIRST_PERSON_LEFT_ARM.get();
    }

    /** Requests the same corrected texture mesh for a thaumometer's right hand. */
    public static ModelRenderer beginFirstPersonRightArm(ModelRenderer rightArm) {
        ModelRenderer previous = FIRST_PERSON_RIGHT_ARM.get();
        FIRST_PERSON_RIGHT_ARM.set(rightArm);
        return previous;
    }

    public static void endFirstPersonRightArm(ModelRenderer previous) {
        if (previous == null) {
            FIRST_PERSON_RIGHT_ARM.remove();
        } else {
            FIRST_PERSON_RIGHT_ARM.set(previous);
        }
    }

    public static ModelRenderer getFirstPersonRightArm() {
        return FIRST_PERSON_RIGHT_ARM.get();
    }

    public static void end() {
        BooleanArrayList scopes = CULL_SCOPES.get();
        boolean previousCullEnabled = scopes.removeBoolean(scopes.size() - 1);
        openCullScopes--;
        setCullEnabled(previousCullEnabled);
    }

    public static boolean isActiveFor(ModelRenderer part) {
        if (openCullScopes == 0 || !(part instanceof SkinPortArmPartFlag)
                || !((SkinPortArmPartFlag) part).riftflux$isSkinPortArmPart()) {
            return false;
        }
        BooleanArrayList scopes = CULL_SCOPES.get();
        return !scopes.isEmpty();
    }

    public static boolean hasOpenCullScope() {
        return openCullScopes != 0;
    }

    public static boolean isCullEnabled() {
        return ANGELICA_LOADED
                ? AngelicaCullState.isCullEnabled()
                : GL11.glIsEnabled(GL11.GL_CULL_FACE);
    }

    public static void setCullEnabled(boolean enabled) {
        if (ANGELICA_LOADED) {
            AngelicaCullState.setCullEnabled(enabled);
        } else if (enabled) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        } else {
            GL11.glDisable(GL11.GL_CULL_FACE);
        }
    }

    private static final class AngelicaCullState {

        private AngelicaCullState() {
        }

        private static boolean isCullEnabled() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.glIsEnabled(GL11.GL_CULL_FACE);
        }

        private static void setCullEnabled(boolean enabled) {
            if (enabled) {
                com.gtnewhorizons.angelica.glsm.GLStateManager.enableCull();
            } else {
                com.gtnewhorizons.angelica.glsm.GLStateManager.disableCull();
            }
        }
    }
}
