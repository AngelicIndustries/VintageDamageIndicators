package industries.angelic.vintagedamageindicators.client;

import static industries.angelic.vintagedamageindicators.client.HudPreviewMath.*;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.vintagedamageindicators.Config;
import industries.angelic.vintagedamageindicators.MobTypes;
import industries.angelic.vintagedamageindicators.VintageDamageIndicators;
import industries.angelic.vintagedamageindicators.api.HudStyle;

/** Panel artwork shared by the live HUD and entity previews. */
public final class HudPanel {

    private static final ResourceLocation HEALTH = new ResourceLocation(
        VintageDamageIndicators.MODID,
        "textures/gui/damage_indicator_health.png");
    private static final ResourceLocation TINT_MASK = new ResourceLocation(
        VintageDamageIndicators.MODID,
        "textures/gui/health_tint.png");

    private HudPanel() {}

    public static void background(Gui gui, HudStyle style) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(style.getBackground());
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, Config.hudIndicatorBackgroundOpacity);
        gui.drawTexturedModalRect(0, 0, 0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glDisable(GL11.GL_BLEND);
    }

    public static float healthRatio(EntityLivingBase entity) {
        float max = entity == null ? 0 : entity.getMaxHealth();
        return max <= 0 ? 0 : Math.max(0, Math.min(1, entity.getHealth() / max));
    }

    public static void foreground(Gui gui, HudStyle style, boolean friendly, float ratio) {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.getTextureManager()
            .bindTexture(style.getFrame());
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        gui.drawTexturedModalRect(0, 0, 0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        minecraft.getTextureManager()
            .bindTexture(style.getIcon(friendly));
        Gui.func_146110_a(ICON_X, ICON_Y, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        GL11.glDisable(GL11.GL_BLEND);

        int v = healthBarV(
            MobTypes.BOSS.getId()
                .equals(style.getType()));
        drawBar(gui, v + HEALTH_BAR_HEIGHT, HEALTH_BAR_WIDTH, style.getEmptyColor());
        int width = Math.round(HEALTH_BAR_WIDTH * ratio);
        if (width > 0) drawBar(gui, v, width, style.getFillColor());
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void drawBar(Gui gui, int v, int width, Integer color) {
        if (color == null || Config.colorblindHealthBar) {
            GL11.glColor4f(1, 1, 1, 1);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(HEALTH);
            gui.drawTexturedModalRect(HEALTH_BAR_X, HEALTH_BAR_Y, 0, v, width, HEALTH_BAR_HEIGHT);
        } else {
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TINT_MASK);
            Gui.func_146110_a(
                HEALTH_BAR_X,
                HEALTH_BAR_Y,
                0,
                0,
                width,
                HEALTH_BAR_HEIGHT,
                HEALTH_BAR_WIDTH,
                HEALTH_BAR_HEIGHT);
        }
    }
}
