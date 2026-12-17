package industries.angelic.vintagedamageindicators.compat;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.Loader;
import industries.angelic.uraltezauber.api.ownership.ISpellOwned;

/** Uralte Zauber's summons belong to whoever cast them. */
public final class UralteZauberCompat {

    private static Boolean loaded;

    private UralteZauberCompat() {}

    /** Whether the entity is a summon of the viewer or of someone on the viewer's team. */
    public static boolean isOnViewersSide(EntityLivingBase entity, EntityPlayer viewer) {
        if (loaded == null) {
            loaded = Loader.isModLoaded("uraltezauber");
        }
        if (!loaded || !(entity instanceof ISpellOwned owned)) {
            return false;
        }
        UUID ownerId = owned.getSpellOwnerId();
        if (ownerId != null && ownerId.equals(viewer.getUniqueID())) {
            return true;
        }
        Entity owner = owned.getSpellOwnerEntity();
        return owner == viewer || owner instanceof EntityLivingBase living && living.isOnSameTeam(viewer);
    }
}
