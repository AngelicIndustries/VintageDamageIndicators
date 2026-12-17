package industries.angelic.vintagedamageindicators.compat;

import net.minecraft.entity.EntityLivingBase;

import com.bobmowzie.mowziesmobs.server.entity.foliaath.EntityFoliaath;

import cpw.mods.fml.common.Loader;

/** A Foliaath lies hidden as a bush until it springs up, so the HUD only shows it once it's up. */
public final class MowziesMobsCompat {

    private static Boolean loaded;

    private MowziesMobsCompat() {}

    public static boolean isHudSuppressed(EntityLivingBase entity) {
        if (loaded == null) {
            loaded = Loader.isModLoaded("mowziesmobs");
        }
        // Mowzie's own "active": set once its rising animation is 80% done
        return loaded && entity instanceof EntityFoliaath foliaath && !foliaath.active;
    }
}
