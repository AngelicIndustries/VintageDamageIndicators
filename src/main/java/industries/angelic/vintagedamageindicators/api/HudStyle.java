package industries.angelic.vintagedamageindicators.api;

import java.util.Locale;
import java.util.Objects;

import net.minecraft.util.ResourceLocation;

import industries.angelic.vintagedamageindicators.MobTypes;

/** Partial HUD override. Omitted fields inherit the previous value. Colors are 24-bit RGB. */
public final class HudStyle {

    private String type;
    private ResourceLocation frame;
    private ResourceLocation background;
    private ResourceLocation icon;
    private ResourceLocation friendlyIcon;
    private Integer fillColor;
    private Integer emptyColor;

    static String typeId(String id) {
        String key = id.trim()
            .toLowerCase(Locale.ROOT);
        if (!key.matches("([a-z0-9_.-]+:)?[a-z0-9_./-]+")) {
            throw new IllegalArgumentException("Invalid mob type " + id);
        }
        return key;
    }

    public HudStyle type(String id) {
        type = typeId(id);
        return this;
    }

    public HudStyle type(MobTypes id) {
        type = id.getId();
        return this;
    }

    public HudStyle frame(ResourceLocation texture) {
        frame = Objects.requireNonNull(texture);
        return this;
    }

    public HudStyle background(ResourceLocation texture) {
        background = Objects.requireNonNull(texture);
        return this;
    }

    /** Sets the icon for both sides. Call friendlyIcon afterwards to supply a separate ally icon. */
    public HudStyle icon(ResourceLocation texture) {
        icon = Objects.requireNonNull(texture);
        friendlyIcon = texture;
        return this;
    }

    public HudStyle friendlyIcon(ResourceLocation texture) {
        friendlyIcon = Objects.requireNonNull(texture);
        return this;
    }

    public HudStyle fillColor(int rgb) {
        fillColor = rgb & 0xFFFFFF;
        return this;
    }

    public HudStyle emptyColor(int rgb) {
        emptyColor = rgb & 0xFFFFFF;
        return this;
    }

    public String getType() {
        return type;
    }

    public ResourceLocation getFrame() {
        return frame;
    }

    public ResourceLocation getBackground() {
        return background;
    }

    public ResourceLocation getIcon(boolean friendly) {
        return friendly ? friendlyIcon : icon;
    }

    public Integer getFillColor() {
        return fillColor;
    }

    public Integer getEmptyColor() {
        return emptyColor;
    }

    void apply(HudStyle other) {
        if (other == null) return;
        if (other.type != null) type = other.type;
        if (other.frame != null) frame = other.frame;
        if (other.background != null) background = other.background;
        if (other.icon != null) icon = other.icon;
        if (other.friendlyIcon != null) friendlyIcon = other.friendlyIcon;
        if (other.fillColor != null) fillColor = other.fillColor;
        if (other.emptyColor != null) emptyColor = other.emptyColor;
    }
}
