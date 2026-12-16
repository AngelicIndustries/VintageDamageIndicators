package industries.angelic.vintagedamageindicators.util;

import java.io.File;
import java.net.URL;
import java.security.CodeSource;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.registry.EntityRegistry;
import industries.angelic.vintagedamageindicators.VintageDamageIndicators;

public class MobUtil {

    private static final Map<Class<? extends Entity>, String> MOD_NAMES = new HashMap<>();

    public static void printMobNames() {
        VintageDamageIndicators.LOG.info("=========Mob List=========");
        VintageDamageIndicators.LOG.info(
            "The printing of this list is for you to know which mob has which name. You can disable this print in the configs.");
        for (Object e : EntityList.stringToClassMapping.keySet()) {
            VintageDamageIndicators.LOG.info(e + " (" + EntityList.stringToClassMapping.get(e) + ")");
        }
        VintageDamageIndicators.LOG.info("=============================");
    }

    public static String getClassByName(String name) {
        Object res = EntityList.stringToClassMapping.get(name);
        if (res != null) {

            return ((Class) res).getCanonicalName();
        }
        return null;
    }

    /** The name of the mod an entity class comes from, for the debug line on the HUD. */
    public static String getModName(Class<? extends Entity> entityClass) {
        String cached = MOD_NAMES.get(entityClass);
        if (cached == null) {
            cached = resolveModName(entityClass);
            MOD_NAMES.put(entityClass, cached);
        }
        return cached;
    }

    private static String resolveModName(Class<? extends Entity> entityClass) {
        String registered = lookupRegisteredMod(entityClass, false);
        if (registered != null) {
            return registered;
        }

        if (entityClass.getName()
            .startsWith("net.minecraft.")) {
            return "Minecraft";
        }

        // Entities added with a global id have no registration: find the mod by the jar the class came from
        try {
            CodeSource codeSource = entityClass.getProtectionDomain()
                .getCodeSource();
            URL location = codeSource == null ? null : codeSource.getLocation();
            if (location != null && "file".equals(location.getProtocol())) {
                File classSource = new File(location.toURI()).getCanonicalFile();
                for (ModContainer mod : Loader.instance()
                    .getModList()) {
                    File modSource = mod.getSource();
                    if (modSource != null && modSource.getCanonicalFile()
                        .equals(classSource)) {
                        return mod.getName();
                    }
                }
            }
        } catch (Exception ignored) {}

        // Last resort: the mod of the nearest registered superclass
        registered = lookupRegisteredMod(entityClass, true);
        return registered != null ? registered : "Unknown";
    }

    private static String lookupRegisteredMod(Class<? extends Entity> entityClass, boolean superclasses) {
        try {
            EntityRegistry.EntityRegistration registration = EntityRegistry.instance()
                .lookupModSpawn(entityClass, superclasses);
            if (registration != null && registration.getContainer() != null) {
                return registration.getContainer()
                    .getName();
            }
        } catch (RuntimeException ignored) {}
        return null;
    }
}
