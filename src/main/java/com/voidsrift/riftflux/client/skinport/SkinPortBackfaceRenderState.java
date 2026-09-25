package com.voidsrift.riftflux.client.skinport;

import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Marks the synchronous SkinPort arm-render window. Only registered arm
 * trees use the backface path; the rest of the player model keeps normal
 * face culling so body, leg, and unrelated overlay backfaces cannot leak
 * through the model.
 */
public final class SkinPortBackfaceRenderState {
    private static final boolean ANGELICA_LOADED =
            com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
    private static final ThreadLocal<Deque<Boolean>> CULL_SCOPES = new ThreadLocal<Deque<Boolean>>();
    private static final ThreadLocal<ModelRenderer> FIRST_PERSON_LEFT_ARM =
            new ThreadLocal<ModelRenderer>();
    private static final Map<ModelRenderer, Boolean> ARM_PARTS =
            new WeakHashMap<ModelRenderer, Boolean>();

    private SkinPortBackfaceRenderState() {
    }

    /** Registers an arm root and all of its sleeve/custom child parts. */
    public static void registerArmPartTree(ModelRenderer part) {
        if (part == null || ARM_PARTS.put(part, Boolean.TRUE) != null) {
            return;
        }
        if (part.childModels != null) {
            for (Object child : part.childModels) {
                if (child instanceof ModelRenderer) {
                    registerArmPartTree((ModelRenderer) child);
                }
            }
        }
    }

    public static void begin() {
        Deque<Boolean> scopes = CULL_SCOPES.get();
        if (scopes == null) {
            scopes = new ArrayDeque<Boolean>();
            CULL_SCOPES.set(scopes);
        }
        scopes.push(isCullEnabled());
    }

    /** Marks the actual left arm while Battlegear delegates its empty-hand draw to SkinPort. */
    public static ModelRenderer beginFirstPersonLeftArm(ModelRenderer leftArm) {
        ModelRenderer previous = FIRST_PERSON_LEFT_ARM.get();
        FIRST_PERSON_LEFT_ARM.set(leftArm);
        return previous;
    }

    public static void endFirstPersonLeftArm(ModelRenderer previous) {
        if (previous == null) {
            FIRST_PERSON_LEFT_ARM.remove();
        } else {
            FIRST_PERSON_LEFT_ARM.set(previous);
        }
    }

    public static ModelRenderer getFirstPersonLeftArm() {
        return FIRST_PERSON_LEFT_ARM.get();
    }

    public static void end() {
        Deque<Boolean> scopes = CULL_SCOPES.get();
        boolean previousCullEnabled = scopes.pop();
        setCullEnabled(previousCullEnabled);
        if (scopes.isEmpty()) {
            CULL_SCOPES.remove();
        }
    }

    public static boolean isActiveFor(ModelRenderer part) {
        Deque<Boolean> scopes = CULL_SCOPES.get();
        return scopes != null && !scopes.isEmpty() && ARM_PARTS.containsKey(part);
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
