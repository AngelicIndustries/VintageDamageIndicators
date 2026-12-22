# HUD styles

## Give one boss a different frame

Copy [WitherFrame](../examples/WitherFrame) into `resourcepacks` and enable it.
It adds a solid black frame and a teal health bar to the Wither. You can also zip
the folder's contents with `pack.mcmeta` and `assets` at the root.

Edit `assets/vintagedamageindicators/hud_styles.json`. For just the frame,
keep only the `frame` field.

```json
{
  "entities": {
    "WitherBoss": {
      "frame": "vintagedamageindicators:textures/gui/wither_frame.png"
    }
  }
}
```

Add another entry alongside `WitherBoss` for each boss, e.g. `EnderDragon`.
Use the exact 1.7.10 entity name used by `/summon`, including case and any
mod prefix. Press F3+T to reload after editing.

A texture ID like `mypack:textures/gui/dragon.png` points to
`assets/mypack/textures/gui/dragon.png` in your pack. Use a new path
for each frame. Replacing the default file changes it everywhere.

## Fields

| Field | Value |
| --- | --- |
| `frame` | Transparent PNG drawn over the portrait. Start with [the original](../src/main/resources/assets/vintagedamageindicators/textures/gui/damage_indicator.png). |
| `background` | PNG behind the portrait and text. Uses the configured opacity. |
| `fillColor` | Health remaining, e.g. `"#47FFE6"`. |
| `emptyColor` | Missing health, e.g. `"#47345E"`. |
| `icon` | Square PNG for both sides, normally 18x18. |
| `friendlyIcon` | Separate icon for allies, including pets and summons. |
| `type` | Built-in or custom type ID. Only valid under `entities` or `classes`. |

Frame and background use the top left 208x78 of a 256x256 canvas. Leave
space for the 18x18 icon at (5, 55) and the 124x18 health bar at (81, 25).
The HUD applies shading to RGB colors. Each omitted color keeps its current
texture, including the boss colors when enabled. Colorblind mode always
uses its own bar. The vanilla boss bar and potion strip are separate.

## Types and matching

Use `types` to style a whole category or define a new one. Built-in IDs
match the [enum names](../src/main/java/industries/angelic/vintagedamageindicators/MobTypes.java)
in lowercase. Use `modid:name` for custom IDs. A custom type without its
own icon uses the mob's original icon.

```json
{
  "types": {
    "boss": {
      "frame": "mypack:textures/gui/boss.png"
    },
    "elemental": {
      "icon": "mypack:textures/gui/flame.png",
      "friendlyIcon": "mypack:textures/gui/flame_green.png"
    },
    "mypack:frost": {
      "fillColor": "#80CEFF",
      "icon": "mypack:textures/gui/snowflake.png"
    }
  },
  "entities": {
    "SnowMan": { "type": "mypack:frost" },
    "LavaSlime": { "type": "elemental" },
    "EnderDragon": { "frame": "mypack:textures/gui/dragon.png" }
  },
  "classes": {
    "net.minecraft.entity.boss.EntityWither": { "emptyColor": "#47345E" }
  }
}
```

The HUD starts with the configured or detected type. It resolves the final
type assignment first, then looks up styles for that type. Each layer applies
`types`, then `entities`, then `classes` (exact Java class). Code registrations
come first, followed by packs from low to high priority. Later fields win.
Missing textures log a warning and leave the previous texture in place.

These are client HUD overrides. They leave the override editor's saved
base type and the mob's behavior alone. The preview shows the resolved style.

## Java API

Register on the client thread during mod initialization. Texture paths use
the same format as resource packs.

```java
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.util.ResourceLocation;
import industries.angelic.vintagedamageindicators.MobTypes;
import industries.angelic.vintagedamageindicators.api.HudStyle;
import industries.angelic.vintagedamageindicators.api.HudStyles;
```

```java
HudStyles.registerEntity(EntityWither.class, new HudStyle()
    .frame(new ResourceLocation("mymod", "textures/gui/wither.png"))
    .fillColor(0x47FFE6)
    .emptyColor(0x47345E));

HudStyles.registerType("mymod:frost", new HudStyle()
    .icon(new ResourceLocation("mymod", "textures/gui/frost.png"))
    .friendlyIcon(new ResourceLocation("mymod", "textures/gui/frost_green.png")));
HudStyles.registerEntity("SnowMan", new HudStyle().type("mymod:frost"));

HudStyles.registerType(MobTypes.ELEMENTAL, new HudStyle()
    .icon(new ResourceLocation("mymod", "textures/gui/flame.png")));
HudStyles.registerEntity("LavaSlime", new HudStyle().type(MobTypes.ELEMENTAL));
```

Call `icon` before `friendlyIcon` since `icon` sets both. Registrations
copy the supplied fields and survive resource reloads. Use
`HudStyles.resolve(entity)` to read the active HUD style, including
`getType()`, `getIcon(false)` and `getIcon(true)`. A null color means the
bar uses its texture for that part.
