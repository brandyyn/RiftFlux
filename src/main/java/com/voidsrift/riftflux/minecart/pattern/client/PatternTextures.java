package com.voidsrift.riftflux.minecart.pattern.client;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Cart patterns available on this client: the built-in set plus any a resource pack lists. Packs list patterns in
 * pack.mcmeta like CartLivery packs did ({@code "cartlivery": {"liverylist": ["name", ...]}}) and provide
 * {@code textures/patterns/<name>.png} in the riftflux domain, or {@code textures/livery/<name>.png} in the cartlivery
 * domain for existing CartLivery packs.
 */
public final class PatternTextures implements IResourceManagerReloadListener {
    private static final String[] BUILT_IN = {
            "stripe1", "stripe2", "arrowup", "dblarrow", "corners1", "bottom", "thissideup", "love", "db",
            "railtech", "fragile", "electrical_hazard", "fallout", "radioactive", "railroad", "warning", "flammable",
            "biohazard", "thick_diagonal", "diagonal",
            "ie_check", "ie_crest1", "ie_dual", "ie_dual_alt", "ie_dualend1", "ie_dualend1_alt", "ie_dualend2",
            "ie_dualend2_alt", "ie_dual_base", "ie_dual_base2", "ie_grad1", "ie_min", "ie_min2",
            "k_bolt", "k_diamond1", "k_diamond3", "k_lowrider", "k_slant1", "k_thaum", "k_yotsuba",
            "l_acheron", "l_asklon", "l_drop", "l_misriah", "l_sinoviet"
    };
    private static final String[] DOMAINS = {"riftflux", "cartlivery"};
    private static final String METADATA_SECTION = "cartlivery";

    private static volatile Map<String, ResourceLocation> textures = Collections.emptyMap();
    private static volatile List<String> patterns = Collections.emptyList();

    @Override
    public void onResourceManagerReload(IResourceManager resources) {
        Set<String> names = new LinkedHashSet<String>();
        Collections.addAll(names, BUILT_IN);
        ResourcePackRepository repository = Minecraft.getMinecraft().getResourcePackRepository();
        for (Object entry : repository.getRepositoryEntries()) {
            try {
                IMetadataSection section = ((ResourcePackRepository.Entry) entry).getResourcePack()
                        .getPackMetadata(PatternListSerializer.INSTANCE, METADATA_SECTION);
                if (section instanceof PatternList) {
                    names.addAll(((PatternList) section).names);
                }
            } catch (IOException ignored) {
                // A pack without a readable pack.mcmeta lists no liveries; Minecraft reports the pack problem itself.
            }
        }

        Map<String, ResourceLocation> found = new Object2ObjectOpenHashMap<String, ResourceLocation>();
        for (String name : names) {
            ResourceLocation texture = find(resources, name);
            if (texture != null) {
                found.put(name, texture);
            }
        }
        // Listed by the name players see, so packs' patterns sit among the built-in ones alphabetically.
        final Map<String, String> displayNames = new Object2ObjectOpenHashMap<String, String>();
        for (String name : found.keySet()) {
            displayNames.put(name, displayName(name));
        }
        List<String> sorted = new ArrayList<String>(found.keySet());
        Collections.sort(sorted, new java.util.Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return displayNames.get(a).compareToIgnoreCase(displayNames.get(b));
            }
        });
        textures = found;
        patterns = Collections.unmodifiableList(sorted);
    }

    private static ResourceLocation find(IResourceManager resources, String name) {
        for (String domain : DOMAINS) {
            // CartLivery packs keep their own folder name.
            ResourceLocation location = new ResourceLocation(domain,
                    ("cartlivery".equals(domain) ? "textures/livery/" : "textures/patterns/") + name + ".png");
            try {
                IResource resource = resources.getResource(location);
                InputStream stream = resource.getInputStream();
                stream.close();
                return location;
            } catch (IOException missing) {
                // Try the next domain.
            }
        }
        return null;
    }

    /** Texture of a pattern, or null if no loaded pack provides it. */
    public static ResourceLocation get(String pattern) {
        return pattern == null ? null : textures.get(pattern);
    }

    public static List<String> patterns() {
        return patterns;
    }

    public static String displayName(String pattern) {
        String key = "riftflux.pattern." + pattern;
        String translated = StatCollector.translateToLocal(key);
        return key.equals(translated) ? pattern : translated;
    }

    /** Next or previous pattern, passing through "no pattern" between the last and the first. */
    public static String cycle(String current, boolean forward) {
        List<String> list = patterns;
        if (list.isEmpty()) {
            return "";
        }
        int index = list.indexOf(current) + (forward ? 1 : -1);
        if (index == -2) {
            index = list.size() - 1;
        }
        return index < 0 || index >= list.size() ? "" : list.get(index);
    }

    private static final class PatternList implements IMetadataSection {
        private final List<String> names = new ArrayList<String>();
    }

    private static final class PatternListSerializer extends IMetadataSerializer {
        private static final PatternListSerializer INSTANCE = new PatternListSerializer();

        @Override
        public IMetadataSection parseMetadataSection(String section, JsonObject json) {
            PatternList list = new PatternList();
            if (json.has(METADATA_SECTION) && json.get(METADATA_SECTION).isJsonObject()) {
                JsonObject patterns = json.getAsJsonObject(METADATA_SECTION);
                if (patterns.has("liverylist") && patterns.get("liverylist").isJsonArray()) {
                    JsonArray names = patterns.getAsJsonArray("liverylist");
                    for (JsonElement name : names) {
                        if (name.isJsonPrimitive()) {
                            list.names.add(name.getAsString());
                        }
                    }
                }
            }
            return list;
        }
    }
}
