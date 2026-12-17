package industries.angelic.vintagedamageindicators.compat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.Loader;
import thehippomaster.MutantCreatures.CreeperMinion;

/** A tamed Mutant Creatures creeper minion keeps its owner's name. */
public final class MutantCreaturesCompat {

    private static Boolean loaded;

    private MutantCreaturesCompat() {}

    public static boolean isOnViewersSide(EntityLivingBase entity, EntityPlayer viewer) {
        if (loaded == null) {
            loaded = Loader.isModLoaded("MutantCreatures");
        }
        return loaded && entity instanceof CreeperMinion minion
            && minion.getTamed()
            && minion.getOwner()
                .equals(viewer.getCommandSenderName());
    }
}
