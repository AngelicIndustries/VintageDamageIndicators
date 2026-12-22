package industries.angelic.vintagedamageindicators.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import industries.angelic.vintagedamageindicators.MobTypes;
import industries.angelic.vintagedamageindicators.VintageDamageIndicators;

/** Client-side HUD registrations. Register on the client thread during init. Resources reload independently. */
public final class HudStyles {

    private static final ResourceLocation FRAME = new ResourceLocation(
        VintageDamageIndicators.MODID,
        "textures/gui/damage_indicator.png");
    private static final ResourceLocation BACKGROUND = new ResourceLocation(
        VintageDamageIndicators.MODID,
        "textures/gui/damage_indicator_background.png");
    private static final Map<String, MobTypes> BUILT_INS = new HashMap<>();
    private static final Rules CODE = new Rules();
    private static final List<Rules> LAYERS = new ArrayList<>();

    static {
        for (MobTypes type : MobTypes.values()) {
            BUILT_INS.put(type.getId(), type);
        }
        LAYERS.add(CODE);
    }

    private HudStyles() {}

    /** Define a custom type or change a built-in one. Use modid:name for new types. */
    public static void registerType(String id, HudStyle style) {
        CODE.addType(id, style);
    }

    public static void registerType(MobTypes type, HudStyle style) {
        registerType(type.getId(), style);
    }

    /** Match an exact EntityList name, e.g. WitherBoss. */
    public static void registerEntity(String name, HudStyle style) {
        CODE.addEntity(name, style);
    }

    /** Match the exact runtime class, including mobs without a registry name. */
    public static void registerEntity(Class<? extends EntityLivingBase> entityClass, HudStyle style) {
        CODE.addClass(entityClass.getName(), style);
    }

    public static void registerReloadListener(IReloadableResourceManager manager) {
        manager.registerReloadListener(HudStyles::reload);
    }

    static void reload(IResourceManager resources) {
        LAYERS.clear();
        LAYERS.add(CODE);
        LAYERS.addAll(HudStyleLoader.load(resources));
    }

    /** Returns an independent snapshot, including the effective type and both icons. */
    public static HudStyle resolve(EntityLivingBase entity) {
        return resolve(entity, MobTypes.getTypeFor(entity));
    }

    /** Also used by previews with an unsaved base type. */
    public static HudStyle resolve(EntityLivingBase entity, MobTypes base) {
        return resolve(
            entity == null ? null : EntityList.getEntityString(entity),
            entity == null ? null
                : entity.getClass()
                    .getName(),
            base,
            LAYERS);
    }

    static HudStyle resolve(String name, String className, MobTypes base, List<Rules> layers) {
        // Resolve the type first so a later assignment can use an earlier pack's type definition.
        String id = base.getId();
        for (Rules layer : layers) {
            HudStyle byName = layer.entities.get(name);
            HudStyle byClass = layer.classes.get(className);
            if (byName != null && byName.getType() != null) id = byName.getType();
            if (byClass != null && byClass.getType() != null) id = byClass.getType();
        }
        MobTypes fallback = BUILT_INS.getOrDefault(id, base);
        HudStyle result = new HudStyle().type(base)
            .frame(FRAME)
            .background(BACKGROUND)
            .icon(fallback.getTexture())
            .friendlyIcon(fallback.getFriendlyTexture());
        for (Rules layer : layers) {
            result.apply(layer.types.get(id));
            result.apply(layer.entities.get(name));
            result.apply(layer.classes.get(className));
        }
        return result;
    }

    static final class Rules {

        private final Map<String, HudStyle> types = new HashMap<>();
        private final Map<String, HudStyle> entities = new HashMap<>();
        private final Map<String, HudStyle> classes = new HashMap<>();

        void addType(String id, HudStyle style) {
            if (style.getType() != null) throw new IllegalArgumentException("Only entities can be assigned a type");
            types.computeIfAbsent(HudStyle.typeId(id), key -> new HudStyle())
                .apply(style);
        }

        void addEntity(String name, HudStyle style) {
            entities.computeIfAbsent(name, key -> new HudStyle())
                .apply(style);
        }

        void addClass(String name, HudStyle style) {
            classes.computeIfAbsent(name, key -> new HudStyle())
                .apply(style);
        }
    }
}
