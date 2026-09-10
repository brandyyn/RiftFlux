package com.voidsrift.riftflux.earthworks;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

final class EarthworksRecipeLoader {
    private static final String RECIPE_ROOT = "assets/earthworks/recipes";
    private static final Charset UTF8 = Charset.forName("UTF-8");

    private EarthworksRecipeLoader() {
    }

    public static void registerRecipes() {
        List<RecipeResource> resources = findRecipeResources();
        if (resources.isEmpty()) {
            throw new IllegalStateException("Earthworks recipe resources are missing from the RiftFlux classpath.");
        }
        for (RecipeResource resource : resources) {
            registerRecipe(resource.name, resource.open());
        }
    }

    private static List<RecipeResource> findRecipeResources() {
        List<RecipeResource> resources = new ArrayList<RecipeResource>();
        Set<String> names = new HashSet<String>();
        ClassLoader loader = EarthworksRecipeLoader.class.getClassLoader();
        try {
            Enumeration<URL> roots = loader.getResources(RECIPE_ROOT);
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                if ("file".equals(root.getProtocol())) {
                    File directory = new File(new URI(root.toString()));
                    File[] files = directory.listFiles();
                    if (files == null) {
                        continue;
                    }
                    Arrays.sort(files, new Comparator<File>() {
                        @Override
                        public int compare(File left, File right) {
                            return left.getName().compareTo(right.getName());
                        }
                    });
                    for (File file : files) {
                        if (file.isFile() && file.getName().endsWith(".json") && names.add(file.getName())) {
                            resources.add(new RecipeResource(file.getName(), file));
                        }
                    }
                } else if ("jar".equals(root.getProtocol())) {
                    JarURLConnection connection = (JarURLConnection) root.openConnection();
                    JarFile jar = connection.getJarFile();
                    String prefix = RECIPE_ROOT + "/";
                    List<JarEntry> entries = new ArrayList<JarEntry>();
                    Enumeration<JarEntry> jarEntries = jar.entries();
                    while (jarEntries.hasMoreElements()) {
                        JarEntry entry = jarEntries.nextElement();
                        if (!entry.isDirectory() && entry.getName().startsWith(prefix)
                                && entry.getName().indexOf('/', prefix.length()) < 0
                                && entry.getName().endsWith(".json")) {
                            entries.add(entry);
                        }
                    }
                    Collections.sort(entries, new Comparator<JarEntry>() {
                        @Override
                        public int compare(JarEntry left, JarEntry right) {
                            return left.getName().compareTo(right.getName());
                        }
                    });
                    for (JarEntry entry : entries) {
                        String name = entry.getName().substring(prefix.length());
                        if (names.add(name)) {
                            resources.add(new RecipeResource(name, jar, entry));
                        }
                    }
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to enumerate Earthworks recipe resources.", exception);
        }
        return resources;
    }

    private static void registerRecipe(String name, InputStream stream) {
        try {
            Reader reader = new InputStreamReader(stream, UTF8);
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            reader.close();
            if ("_factories.json".equals(name)) {
                return;
            }
            if (isRemovedFramedRecipe(name)) {
                return;
            }
            if (!conditionsPass(json, name)) {
                return;
            }
            String type = requiredString(json, "type", name);
            ItemStack output = parseStack(json.getAsJsonObject("result"), name + ":result");
            if ("minecraft:crafting_shaped".equals(type) || "forge:ore_shaped".equals(type)) {
                registerShaped(json, output, name);
            } else if ("minecraft:crafting_shapeless".equals(type)
                    || "forge:ore_shapeless".equals(type)
                    || "earthworks:shapeless_return".equals(type)) {
                registerShapeless(json, output, name);
            } else {
                throw new IllegalStateException("Unsupported Earthworks recipe type " + type + " in " + name);
            }
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to register Earthworks recipe " + name + ".", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to register Earthworks recipe " + name + ".", exception);
        } finally {
            try {
                stream.close();
            } catch (Exception exception) {
                throw new IllegalStateException("Unable to close Earthworks recipe " + name + ".", exception);
            }
        }
    }

    /**
     * The timber-framed daub/plaster patterns and their material item are no
     * longer registered by the RiftFlux port. Their source recipe files remain
     * in the upstream resource set, so filter them before parsing; otherwise
     * the loader would try to resolve removed items and abort all Earthworks
     * recipe registration.
     */
    private static boolean isRemovedFramedRecipe(String name) {
        return "item_timber.json".equals(name)
                || name.startsWith("daub_cob_")
                || name.startsWith("plaster_");
    }

    private static void registerShaped(JsonObject json, ItemStack output, String name) {
        JsonArray pattern = json.getAsJsonArray("pattern");
        JsonObject key = json.getAsJsonObject("key");
        if (pattern == null || key == null) {
            throw new IllegalStateException("Shaped recipe has no pattern/key: " + name);
        }
        List<Object> arguments = new ArrayList<Object>();
        for (JsonElement line : pattern) {
            arguments.add(line.getAsString());
        }
        for (java.util.Map.Entry<String, JsonElement> entry : key.entrySet()) {
            if (entry.getKey().length() != 1) {
                throw new IllegalStateException("Recipe key is not one character: " + name);
            }
            arguments.add(Character.valueOf(entry.getKey().charAt(0)));
            arguments.add(parseIngredient(entry.getValue(), name));
        }
        ShapedOreRecipe recipe = new ShapedOreRecipe(output, arguments.toArray(new Object[arguments.size()]));
        if (json.has("mirrored") && json.get("mirrored").isJsonPrimitive()
                && "true".equalsIgnoreCase(json.get("mirrored").getAsString())) {
            recipe.setMirrored(true);
        }
        GameRegistry.addRecipe(recipe);
    }

    private static void registerShapeless(JsonObject json, ItemStack output, String name) {
        JsonArray ingredients = json.getAsJsonArray("ingredients");
        if (ingredients == null || ingredients.size() == 0) {
            throw new IllegalStateException("Shapeless recipe has no ingredients: " + name);
        }
        List<Object> arguments = new ArrayList<Object>();
        for (JsonElement ingredient : ingredients) {
            arguments.add(parseIngredient(ingredient, name));
        }
        GameRegistry.addRecipe(new ShapelessOreRecipe(output, arguments.toArray(new Object[arguments.size()])));
    }

    private static boolean conditionsPass(JsonObject json, String name) {
        if (!json.has("conditions")) {
            return true;
        }
        JsonArray conditions = json.getAsJsonArray("conditions");
        for (JsonElement conditionElement : conditions) {
            JsonObject condition = conditionElement.getAsJsonObject();
            String type = requiredString(condition, "type", name + ":condition");
            if ("quark_compat".equals(type) && !ModConfig.earthworksQuark) {
                return false;
            }
            if ("bwm_compat".equals(type) && !ModConfig.earthworksBetterWithMods) {
                return false;
            }
            if ("vert_planks".equals(type)
                    && Loader.isModLoaded("quark")
                    && !ModConfig.earthworksPersistentPlanks) {
                return false;
            }
            if ("quark_planks".equals(type)
                    && (!Loader.isModLoaded("quark") || ModConfig.earthworksPersistentPlanks)) {
                return false;
            }
        }
        return true;
    }

    private static Object parseIngredient(JsonElement element, String recipeName) {
        if (element.isJsonArray()) {
            throw new IllegalStateException("Ingredient alternatives are unsupported in 1.7.10 recipe port: " + recipeName);
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("ore")) {
            return object.get("ore").getAsString();
        }
        if (object.has("item")) {
            return parseStack(object, recipeName + ":ingredient");
        }
        throw new IllegalStateException("Ingredient has neither item nor ore: " + recipeName);
    }

    private static ItemStack parseStack(JsonObject object, String name) {
        String itemName = requiredString(object, "item", name);
        int count = object.has("count") ? object.get("count").getAsInt() : 1;
        int metadata = object.has("data") ? object.get("data").getAsInt() : 0;
        Item item = resolveItem(itemName);
        if (item == null) {
            throw new IllegalStateException("Unknown item " + itemName + " in " + name);
        }
        return new ItemStack(item, count, metadata);
    }

    private static Item resolveItem(String fullName) {
        int separator = fullName.indexOf(':');
        String namespace = separator < 0 ? "minecraft" : fullName.substring(0, separator);
        String name = separator < 0 ? fullName : fullName.substring(separator + 1);
        if (EarthworksContent.ORIGINAL_NAMESPACE.equals(namespace)) {
            return EarthworksContent.resolveOriginalItem(name);
        }
        Item item = GameRegistry.findItem(namespace, name);
        if (item != null) {
            return item;
        }
        Block block = GameRegistry.findBlock(namespace, name);
        return block == null ? null : Item.getItemFromBlock(block);
    }

    private static String requiredString(JsonObject object, String property, String name) {
        if (!object.has(property)) {
            throw new IllegalStateException("Missing " + property + " in " + name);
        }
        return object.get(property).getAsString();
    }

    private static final class RecipeResource {
        private final String name;
        private final File file;
        private final JarFile jar;
        private final JarEntry entry;

        private RecipeResource(String name, File file) {
            this.name = name;
            this.file = file;
            this.jar = null;
            this.entry = null;
        }

        private RecipeResource(String name, JarFile jar, JarEntry entry) {
            this.name = name;
            this.file = null;
            this.jar = jar;
            this.entry = entry;
        }

        private InputStream open() {
            try {
                return file != null ? new FileInputStream(file) : jar.getInputStream(entry);
            } catch (Exception exception) {
                throw new IllegalStateException("Unable to open Earthworks recipe " + name + ".", exception);
            }
        }
    }
}
