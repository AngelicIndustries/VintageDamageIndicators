package industries.angelic.vintagedamageindicators.compat;

import cpw.mods.fml.common.Loader;
import industries.angelic.nimblespiders.api.NimbleSpidersApi;

/**
 * Nimble Spiders turns climbing spiders onto the wall or ceiling they cling to, in their world heading. The HUD draws
 * them upright at its own angles instead, through Nimble Spiders' API. Versions without the API are left as they are.
 */
public final class NimbleSpidersCompat {

    private static final String API_CLASS = "industries.angelic.nimblespiders.api.NimbleSpidersApi";

    private static Boolean available;

    private NimbleSpidersCompat() {}

    public static void beginUprightRender() {
        if (isAvailable()) {
            NimbleSpidersApi.beginUprightRender();
        }
    }

    public static void endUprightRender() {
        if (isAvailable()) {
            NimbleSpidersApi.endUprightRender();
        }
    }

    private static boolean isAvailable() {
        if (available == null) {
            available = Loader.isModLoaded("nimble-spiders") && hasApi();
        }
        return available;
    }

    private static boolean hasApi() {
        try {
            Class.forName(API_CLASS, false, NimbleSpidersCompat.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
