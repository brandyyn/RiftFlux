/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.ResourceLocation
 */
package diversity.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.ResourceLocation;

public class ResourceTools {
    // Identity map: looked up by entity class from Diversity renderers every frame.
    private static final Map<Class, ResourceLocation> resources = new it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap<Class, ResourceLocation>();

    public static void register(Class entityClass, String resourcePath) {
        if (resourcePath != null) {
            resources.put(entityClass, new ResourceLocation("diversity", resourcePath));
        }
    }

    public static ResourceLocation getResource(Class entityClass) {
        return resources.get(entityClass);
    }
}

