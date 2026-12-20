package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.util.ModPresence;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Draws a 36-vertex unit slab box using {@code gl_VertexID} with an empty VAO.
 * Routes through Angelica's GLStateManager when present so VAO/draw tracking stays consistent,
 * and uses raw GL30/GL11 on vanilla and Beddium.
 */
final class MistCoreBoxDrawer {
    private static final boolean ANGELICA_LOADED = ModPresence.isLoaded("angelica");
    private static int vao;
    private static int previousVao;
    private static boolean batchActive;

    private MistCoreBoxDrawer() {
    }

    static void beginBatch() {
        if (batchActive) {
            return;
        }
        if (ANGELICA_LOADED) {
            if (vao == 0) {
                vao = AngelicaBridge.genVertexArrays();
                if (vao == 0) {
                    throw new IllegalStateException("Unable to allocate Mist core box VAO");
                }
            }
            previousVao = AngelicaBridge.getBoundVao();
            AngelicaBridge.bindVertexArray(vao);
        } else {
            if (vao == 0) {
                vao = GL30.glGenVertexArrays();
                if (vao == 0) {
                    throw new IllegalStateException("Unable to allocate Mist core box VAO");
                }
            }
            previousVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
            GL30.glBindVertexArray(vao);
        }
        batchActive = true;
    }

    static void drawCube() {
        if (ANGELICA_LOADED) {
            AngelicaBridge.drawArrays(GL11.GL_TRIANGLES, 0, 36);
        } else {
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 36);
        }
    }

    static void drawFullscreenTriangle() {
        if (ANGELICA_LOADED) {
            AngelicaBridge.drawArrays(GL11.GL_TRIANGLES, 0, 3);
        } else {
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
        }
    }

    static void endBatch() {
        if (!batchActive) {
            return;
        }
        batchActive = false;
        if (ANGELICA_LOADED) {
            AngelicaBridge.bindVertexArray(previousVao);
        } else {
            GL30.glBindVertexArray(previousVao);
        }
    }

    static void release() {
        endBatch();
        if (vao != 0) {
            if (ANGELICA_LOADED) {
                AngelicaBridge.deleteVertexArrays(vao);
            } else {
                GL30.glDeleteVertexArrays(vao);
            }
            vao = 0;
        }
    }

    /** Loaded only when Angelica is present. */
    private static final class AngelicaBridge {
        private AngelicaBridge() {
        }

        private static int genVertexArrays() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.glGenVertexArrays();
        }

        private static int getBoundVao() {
            return com.gtnewhorizons.angelica.glsm.GLStateManager.getBoundVAO();
        }

        private static void bindVertexArray(int id) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glBindVertexArray(id);
        }

        private static void deleteVertexArrays(int id) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glDeleteVertexArrays(id);
        }

        private static void drawArrays(int mode, int first, int count) {
            com.gtnewhorizons.angelica.glsm.GLStateManager.glDrawArrays(mode, first, count);
        }
    }
}
