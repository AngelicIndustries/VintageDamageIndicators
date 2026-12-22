package industries.angelic.vintagedamageindicators;

import java.util.Locale;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import industries.angelic.vintagedamageindicators.compat.AetherCompat;
import industries.angelic.vintagedamageindicators.varinstances.VarInstanceCommon;

public enum MobTypes {

    PLAYER(false),
    UNDEAD(true),
    UNDEAD_ANIMAL(false),
    ANIMAL(false),
    WATER_ANIMAL(false),
    AMBIENT(false),
    MONSTER(true),
    WATER_MONSTER(true),
    ARTHROPOD(false),
    ARTHROPOD_MONSTER(true),
    WATER_ARTHROPOD(false),
    GOLEM(false),
    MONSTER_GOLEM(true),
    PLANT(false),
    PLANT_MONSTER(true),
    ELEMENTAL(true),
    VILLAGER(false),
    HOSTILE_HUMAN(true),
    ILLAGER(true),
    UNKNOWN(false),
    BOSS(true);

    private static final String TEXTURE_PATH = "vintagedamageindicators:textures/gui/mob_types/";

    private final String id;
    private final boolean hostile;
    private final ResourceLocation texture;
    private final ResourceLocation friendlyTexture;

    MobTypes(boolean hostile) {
        this.hostile = hostile;
        id = name().toLowerCase(Locale.ROOT);
        texture = new ResourceLocation(TEXTURE_PATH + id + ".png");
        // A hostile type's icon is red; on the viewer's side it shows the same icon in green
        friendlyTexture = hostile ? new ResourceLocation(TEXTURE_PATH + id + "_friendly.png") : texture;
    }

    public static MobTypes getTypeFor(EntityLivingBase entity) {
        if (VintageDamageIndicators.varInstanceCommon != null) {
            VarInstanceCommon.EntityOverride eo = VintageDamageIndicators.varInstanceCommon
                .getEntityOverride(entity.getClass());
            if (eo != null) {
                return eo.type;
            }
        }

        if (entity instanceof EntityPlayer) {
            return PLAYER;
        }
        if (entity instanceof IBossDisplayData || AetherCompat.isBoss(entity)) {
            return BOSS;
        }
        if (entity instanceof EntityVillager) {
            return VILLAGER;
        }
        if (isIllagerLike(entity)) {
            return ILLAGER;
        }
        if (entity instanceof EntityGolem && entity instanceof IMob) {
            return MONSTER_GOLEM;
        }
        if (entity instanceof EntityGolem) {
            return GOLEM;
        }

        boolean hostile = entity instanceof IMob;
        boolean water = entity instanceof EntityWaterMob;
        EnumCreatureAttribute creatureAttribute = entity.getCreatureAttribute();

        if (creatureAttribute == EnumCreatureAttribute.UNDEAD) {
            return hostile ? UNDEAD : UNDEAD_ANIMAL;
        }
        if (entity instanceof EntityBlaze) {
            return ELEMENTAL;
        }
        if (entity instanceof EntityWitch) {
            return HOSTILE_HUMAN;
        }
        if (creatureAttribute == EnumCreatureAttribute.ARTHROPOD) {
            if (water) {
                return WATER_ARTHROPOD;
            }
            return hostile ? ARTHROPOD_MONSTER : ARTHROPOD;
        }
        if (water) {
            return hostile ? WATER_MONSTER : WATER_ANIMAL;
        }
        if (hostile) {
            return MONSTER;
        }
        if (entity instanceof EntityAmbientCreature) {
            return AMBIENT;
        }
        if (entity instanceof EntityAnimal) {
            return ANIMAL;
        }

        return UNKNOWN;
    }

    private static boolean isIllagerLike(EntityLivingBase entity) {
        String className = entity.getClass()
            .getName()
            .toLowerCase(Locale.ROOT);
        return (className.contains("illager") && !className.contains("villager")) || className.contains("pillager")
            || className.contains("evoker")
            || className.contains("vindicator")
            || className.contains("illusioner")
            || className.contains("ravager");
    }

    public String getId() {
        return id;
    }

    public boolean isHostile() {
        return hostile;
    }

    public ResourceLocation getTexture() {
        return texture;
    }

    /** The icon for a mob of this type on the viewer's side: green, the same shape. */
    public ResourceLocation getFriendlyTexture() {
        return friendlyTexture;
    }
}
