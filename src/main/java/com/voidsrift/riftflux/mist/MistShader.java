package com.voidsrift.riftflux.mist;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL20;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

/** Original GLSL 1.20 Mist fog shader. Uniform locations are resolved once per program. */
final class MistShader {
    private final String name;
    private final boolean emptyLight;
    private final boolean halfResolution;
    private int program;
    private final Object2ObjectOpenHashMap<String, UniformValue> values = new Object2ObjectOpenHashMap<String, UniformValue>();

    private static final class UniformValue {
        final int location;
        int kind, integer;
        float x, y, z;

        UniformValue(int location) { this.location = location; }
    }

    MistShader() { this("fog"); }

    MistShader(String name) { this(name, false); }

    MistShader(String name, boolean emptyLight) { this(name, emptyLight, false); }

    MistShader(String name, boolean emptyLight, boolean halfResolution) {
        this.name = name; this.emptyLight = emptyLight; this.halfResolution = halfResolution;
    }

    void bind() {
        if (program == 0) {
            int vertex = compile(name + ".vert", GL20.GL_VERTEX_SHADER);
            int fragment = compile(name + ".frag", GL20.GL_FRAGMENT_SHADER);
            program = GL20.glCreateProgram();
            GL20.glAttachShader(program, vertex);
            GL20.glAttachShader(program, fragment);
            GL20.glLinkProgram(program);
            GL20.glDeleteShader(vertex);
            GL20.glDeleteShader(fragment);
            if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == 0)
                throw new IllegalStateException("Mist shader link failed: " + GL20.glGetProgramInfoLog(program, 8192));
            for (String name : new String[]{"DiffuseSampler", "fog_mode", "fog_density", "fog_color", "tex_size",
                    "center", "main_color", "fog_smooth", "offset", "alpha", "deep", "LightmapSampler",
                    "viewport_origin", "viewport_size", "roof_matrix", "SceneDepthSampler", "roof_size",
                    "RoofSampler", "RoofDepthSampler", "RoofAlphaSampler", "SceneSampler", "scene_size",
                    "inverse_roof_matrix", "planes[0]", "plane_count", "roof_origin", "roof_span"}) {
                int location = GL20.glGetUniformLocation(program, name);
                values.put(name, new UniformValue(location));
            }
            GL20.glUseProgram(program);
            integer("DiffuseSampler", 0);
            integer("LightmapSampler", 1);
        }
        GL20.glUseProgram(program);
    }

    // Uniform storage belongs to this private linked program, not its current binding.
    // Rebinding preserves values; release/relink invalidates every cached upload.
    void integer(String name, int value) {
        UniformValue v = values.get(name);
        if (v.location < 0 || v.kind == 1 && v.integer == value) return;
        GL20.glUniform1i(v.location, value);
        v.kind = 1; v.integer = value;
    }
    void value(String name, float value) {
        UniformValue v = values.get(name);
        if (v.location < 0 || v.kind == 2 && same(v.x, value)) return;
        GL20.glUniform1f(v.location, value);
        v.kind = 2; v.x = value;
    }
    void pair(String name, float x, float y) {
        UniformValue v = values.get(name);
        if (v.location < 0 || v.kind == 3 && same(v.x, x) && same(v.y, y)) return;
        GL20.glUniform2f(v.location, x, y);
        v.kind = 3; v.x = x; v.y = y;
    }
    void color(String name, net.minecraft.util.Vec3 value) {
        UniformValue v = values.get(name);
        float x = (float)value.xCoord, y = (float)value.yCoord, z = (float)value.zCoord;
        if (v.location < 0 || v.kind == 4 && same(v.x, x) && same(v.y, y) && same(v.z, z)) return;
        GL20.glUniform3f(v.location, x, y, z);
        v.kind = 4; v.x = x; v.y = y; v.z = z;
    }

    private static boolean same(float a, float b) {
        return Float.floatToRawIntBits(a) == Float.floatToRawIntBits(b);
    }

    void matrix(java.nio.FloatBuffer matrix) {
        GL20.glUniformMatrix4(values.get("roof_matrix").location, false, matrix);
    }

    void inverseMatrix(java.nio.FloatBuffer matrix) {
        GL20.glUniformMatrix4(values.get("inverse_roof_matrix").location, false, matrix);
    }

    void planes(java.nio.FloatBuffer planes, int count) {
        integer("plane_count", count);
        GL20.glUniform4(values.get("planes[0]").location, planes);
    }

    void release() {
        if (program != 0) GL20.glDeleteProgram(program);
        program = 0; values.clear();
    }

    private int compile(String name, int type) {
        String source;
        try (InputStream input = Minecraft.getMinecraft().getResourceManager().getResource(
                new ResourceLocation("mist:shaders/" + name)).getInputStream()) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) bytes.write(buffer, 0, count);
            source = new String(bytes.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new IllegalStateException("Cannot load Mist shader " + name, error);
        }
        if (type == GL20.GL_FRAGMENT_SHADER) source = specializeSource(source, emptyLight, halfResolution);
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0)
            throw new IllegalStateException("Mist shader compile failed: " + GL20.glGetShaderInfoLog(shader, 8192));
        return shader;
    }

    /** Resolve our two permutation switches before compatibility AST translation.
     * Angelica's legacy-GLSL translator can drop local declarations and outputs
     * inside preprocessor branches, even with a matching #define. Native driver
     * preprocessing alone therefore cannot validate these variants. This runs
     * only at compilation; unrelated resource-pack directives remain intact.
     */
    static String specializeSource(String source, boolean emptyLight, boolean halfResolution) {
        String[] lines = source.split("\n", -1);
        boolean[] owned = new boolean[lines.length + 1];
        boolean[] keep = new boolean[lines.length + 1];
        keep[0] = true;
        int depth = 0;
        StringBuilder result = new StringBuilder(source.length());
        for (int i = 0; i < lines.length; i++) {
            String directive = lines[i].trim();
            boolean emit = keep[depth];
            if (directive.startsWith("#ifdef ") || directive.startsWith("#ifndef ")
                    || directive.startsWith("#if ")) {
                boolean inverse = directive.startsWith("#ifndef ");
                String name = directive.substring(directive.indexOf(' ') + 1).trim();
                boolean ours = name.equals("MIST_EMPTY_LIGHT") || name.equals("MIST_HALF_RESOLUTION");
                boolean selected = name.equals("MIST_EMPTY_LIGHT") ? emptyLight : halfResolution;
                owned[++depth] = ours;
                keep[depth] = keep[depth - 1] && (!ours || selected != inverse);
                if (ours) emit = false;
            } else if (directive.equals("#else") && depth > 0) {
                if (owned[depth]) {
                    keep[depth] = keep[depth - 1] && !keep[depth];
                    emit = false;
                }
            } else if (directive.startsWith("#elif ") && depth > 0 && owned[depth]) {
                throw new IllegalArgumentException("Mist permutation blocks do not support #elif");
            } else if (directive.equals("#endif") && depth > 0) {
                if (owned[depth]) emit = false;
                else emit = keep[depth - 1];
                depth--;
            }
            if (emit) result.append(lines[i]);
            // Keep original line numbers for driver/compiler diagnostics.
            if (i + 1 < lines.length) result.append('\n');
        }
        if (depth != 0) throw new IllegalArgumentException("Unclosed Mist shader conditional");
        return result.toString();
    }
}
