package industries.angelic.vintagedamageindicators.api;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import industries.angelic.vintagedamageindicators.VintageDamageIndicators;

final class HudStyleLoader {

    private static final ResourceLocation FILE = new ResourceLocation(VintageDamageIndicators.MODID, "hud_styles.json");

    private HudStyleLoader() {}

    static List<HudStyles.Rules> load(IResourceManager resources) {
        List<HudStyles.Rules> layers = new ArrayList<>();
        try {
            for (IResource resource : resources.getAllResources(FILE)) {
                try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                    JsonObject root = new JsonParser().parse(reader)
                        .getAsJsonObject();
                    HudStyles.Rules rules = new HudStyles.Rules();
                    read(root, "types", resources, rules::addType);
                    read(root, "entities", resources, rules::addEntity);
                    read(root, "classes", resources, rules::addClass);
                    layers.add(rules);
                } catch (IOException | RuntimeException e) {
                    VintageDamageIndicators.LOG.warn("Skipping invalid " + FILE, e);
                }
            }
        } catch (FileNotFoundException ignored) {
            // No active pack supplies styles.
        } catch (IOException e) {
            VintageDamageIndicators.LOG.warn("Could not read " + FILE, e);
        }
        return layers;
    }

    private static void read(JsonObject root, String section, IResourceManager resources,
        BiConsumer<String, HudStyle> register) {
        if (!root.has(section)) return;
        if (!root.get(section)
            .isJsonObject()) {
            VintageDamageIndicators.LOG.warn("Expected an object for {} in {}", section, FILE);
            return;
        }
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject(section)
            .entrySet()) {
            String key = entry.getKey();
            try {
                JsonObject fields = entry.getValue()
                    .getAsJsonObject();
                HudStyle style = new HudStyle();
                if (fields.has("type")) style.type(string(fields, "type"));
                if (fields.has("fillColor")) style.fillColor(color(fields, "fillColor"));
                if (fields.has("emptyColor")) style.emptyColor(color(fields, "emptyColor"));
                texture(fields, "frame", resources, style::frame);
                texture(fields, "background", resources, style::background);
                texture(fields, "icon", resources, style::icon);
                texture(fields, "friendlyIcon", resources, style::friendlyIcon);
                register.accept(key, style);
            } catch (RuntimeException e) {
                VintageDamageIndicators.LOG
                    .warn("Skipping " + section + "." + key + " in " + FILE + " - " + e.getMessage());
            }
        }
    }

    private static String string(JsonObject fields, String key) {
        JsonElement value = fields.get(key);
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive()
            .isString()) {
            throw new IllegalArgumentException("Expected a string for " + key);
        }
        return value.getAsString();
    }

    private static int color(JsonObject fields, String key) {
        String value = string(fields, key);
        if (!value.matches("#[0-9A-Fa-f]{6}")) throw new IllegalArgumentException("Expected #RRGGBB for " + key);
        return Integer.parseInt(value.substring(1), 16);
    }

    private static void texture(JsonObject fields, String key, IResourceManager resources,
        Consumer<ResourceLocation> setter) {
        if (!fields.has(key)) return;
        String value = string(fields, key);
        if (!value.matches("[a-z0-9_.-]+:[A-Za-z0-9_.-]+(/[A-Za-z0-9_.-]+)*[.]png") || value.contains("..")) {
            throw new IllegalArgumentException("Invalid texture " + value);
        }
        int colon = value.indexOf(':');
        ResourceLocation texture = new ResourceLocation(value.substring(0, colon), value.substring(colon + 1));
        try (InputStream ignored = resources.getResource(texture)
            .getInputStream()) {
            setter.accept(texture);
        } catch (IOException e) {
            VintageDamageIndicators.LOG.warn("Missing {} texture {} in {}", key, texture, FILE);
        }
    }
}
