package com.voidsrift.riftflux.mist;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL20;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

/** Original GLSL 1.20 Mist fog shader. Uniform locations are resolved once per program. */
final class MistShader {
    private final String name;
    private int program;
    private final Object2IntOpenHashMap<String> uniforms = new Object2IntOpenHashMap<String>();

    MistShader() { this("fog"); }

    MistShader(String name) { this.name = name; }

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
                    "viewport_origin", "viewport_size"}) {
                uniforms.put(name, GL20.glGetUniformLocation(program, name));
            }
        }
        GL20.glUseProgram(program);
        GL20.glUniform1i(uniforms.getInt("DiffuseSampler"), 0);
        GL20.glUniform1i(uniforms.getInt("LightmapSampler"), 1);
    }

    void integer(String name, int value) { GL20.glUniform1i(uniforms.getInt(name), value); }
    void value(String name, float value) { GL20.glUniform1f(uniforms.getInt(name), value); }
    void pair(String name, float x, float y) { GL20.glUniform2f(uniforms.getInt(name), x, y); }
    void color(String name, net.minecraft.util.Vec3 value) {
        GL20.glUniform3f(uniforms.getInt(name), (float)value.xCoord, (float)value.yCoord, (float)value.zCoord);
    }

    void release() {
        if (program != 0) GL20.glDeleteProgram(program);
        program = 0; uniforms.clear();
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
        int shader = GL20.glCreateShader(type);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == 0)
            throw new IllegalStateException("Mist shader compile failed: " + GL20.glGetShaderInfoLog(shader, 8192));
        return shader;
    }
}
