package industries.angelic.vintagedamageindicators.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.player.EntityPlayer;

import industries.angelic.vintagedamageindicators.compat.MutantCreaturesCompat;
import industries.angelic.vintagedamageindicators.compat.UralteZauberCompat;

/** Whether a mob is on the viewer's side: tamed by them, summoned by them, or on their scoreboard team. */
public final class MobAllegiance {

    private MobAllegiance() {}

    public static boolean isOnViewersSide(EntityLivingBase entity, EntityPlayer viewer) {
        if (entity == null || viewer == null || entity == viewer) {
            return false;
        }
        // Scoreboard teams; tamed mobs answer for their owner
        if (entity.isOnSameTeam(viewer)) {
            return true;
        }
        if (entity instanceof IEntityOwnable ownable) {
            Object owner = ownable.getOwner();
            if (owner == viewer || owner instanceof EntityLivingBase living && living.isOnSameTeam(viewer)) {
                return true;
            }
        }
        return UralteZauberCompat.isOnViewersSide(entity, viewer)
            || MutantCreaturesCompat.isOnViewersSide(entity, viewer);
    }
}
