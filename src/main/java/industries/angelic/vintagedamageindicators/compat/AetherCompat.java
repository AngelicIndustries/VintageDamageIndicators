package industries.angelic.vintagedamageindicators.compat;

import net.minecraft.entity.EntityLivingBase;

import cpw.mods.fml.common.Loader;

/**
 * The Aether marks its bosses with its own IAetherBoss, not vanilla's IBossDisplayData. It has no Maven artifact to
 * compile against, so the interface is looked up once by name.
 */
public final class AetherCompat {

    private static final String BOSS_INTERFACE = "com.gildedgames.the_aether.api.player.util.IAetherBoss";

    private static boolean resolved;
    private static Class<?> bossInterface;

    private AetherCompat() {}

    public static boolean isBoss(EntityLivingBase entity) {
        if (!resolved) {
            resolved = true;
            if (Loader.isModLoaded("aether_legacy")) {
                try {
                    bossInterface = Class.forName(BOSS_INTERFACE, false, AetherCompat.class.getClassLoader());
                } catch (ClassNotFoundException ignored) {}
            }
        }
        return bossInterface != null && bossInterface.isInstance(entity);
    }
}
