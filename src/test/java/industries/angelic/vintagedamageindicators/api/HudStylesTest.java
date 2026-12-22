package industries.angelic.vintagedamageindicators.api;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.resources.FallbackResourceManager;
import net.minecraft.client.resources.FolderResourcePack;
import net.minecraft.util.ResourceLocation;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import industries.angelic.vintagedamageindicators.MobTypes;

public class HudStylesTest {

    @Rule
    public final TemporaryFolder files = new TemporaryFolder();

    private final FallbackResourceManager resources = new FallbackResourceManager(null);
    private final HudStyles.Rules code = new HudStyles.Rules();

    @Test
    public void exampleOnlyRestylesTheWither() {
        resources.addResourcePack(new FolderResourcePack(new File("examples/WitherFrame")));
        HudStyle wither = resolve("WitherBoss", MobTypes.BOSS);
        assertEquals(
            "textures/gui/wither_frame.png",
            wither.getFrame()
                .getResourcePath());
        assertEquals(Integer.valueOf(0x47FFE6), wither.getFillColor());
        assertEquals(Integer.valueOf(0x47345E), wither.getEmptyColor());
        assertEquals(MobTypes.BOSS.getFriendlyTexture(), wither.getIcon(true));

        HudStyle dragon = resolve("EnderDragon", MobTypes.BOSS);
        assertEquals(
            "textures/gui/damage_indicator.png",
            dragon.getFrame()
                .getResourcePath());
        assertNull(dragon.getFillColor());
        assertNull(dragon.getEmptyColor());
    }

    @Test
    public void resolvesCustomTypeBeforeApplyingOverrides() throws IOException {
        ResourceLocation icon = new ResourceLocation("test:spirit.png");
        ResourceLocation ally = new ResourceLocation("test:ally.png");
        HudStyle type = new HudStyle().icon(icon)
            .friendlyIcon(ally)
            .fillColor(0x335599);
        code.addType("test:spirit", type);
        type.icon(ally);
        code.addEntity("Blaze", new HudStyle().emptyColor(0x111111));
        code.addClass("test.Blaze", new HudStyle().emptyColor(0x222222));
        pack("{'entities':{'Blaze':{'type':'test:spirit'}}}");
        pack("{'types':{'test:spirit':{'fillColor':'#00AAbb'}}}");
        HudStyle result = resolve("Blaze", MobTypes.ELEMENTAL);
        assertEquals("test:spirit", result.getType());
        assertEquals(icon, result.getIcon(false));
        assertEquals(ally, result.getIcon(true));
        assertEquals(Integer.valueOf(0x00AABB), result.getFillColor());
        assertEquals(Integer.valueOf(0x222222), result.getEmptyColor());
    }

    @Test
    public void malformedRulesAndMissingTexturesDoNotHideValidOnes() throws IOException {
        pack("{'classes':{'test.Cow':{'type':'BOSS'}}}");
        pack("{broken");
        pack("{'entities':{'Pig':{'fillColor':'red'},'Cow':{'frame':'demo:missing.png','emptyColor':'#000000'}}}");
        HudStyle cow = resolve("Cow", MobTypes.ANIMAL);
        assertEquals("boss", cow.getType());
        assertEquals(MobTypes.BOSS.getTexture(), cow.getIcon(false));
        assertEquals(
            "textures/gui/damage_indicator.png",
            cow.getFrame()
                .getResourcePath());
        assertEquals(Integer.valueOf(0), cow.getEmptyColor());
        assertNull(resolve("Pig", MobTypes.ANIMAL).getFillColor());
    }

    @Test
    public void removingPackRestoresCodeAndDefaultFields() throws IOException {
        HudStyles.registerType(MobTypes.AMBIENT, new HudStyle().fillColor(0x220022));
        pack("{'types':{'ambient':{'fillColor':'#113355','emptyColor':'#334455'}}}");
        HudStyles.reload(resources);
        try {
            HudStyle active = HudStyles.resolve(null, MobTypes.AMBIENT);
            assertEquals(Integer.valueOf(0x113355), active.getFillColor());
            assertEquals(Integer.valueOf(0x334455), active.getEmptyColor());
        } finally {
            HudStyles.reload(new FallbackResourceManager(null));
        }
        HudStyle restored = HudStyles.resolve(null, MobTypes.AMBIENT);
        assertEquals(Integer.valueOf(0x220022), restored.getFillColor());
        assertNull(restored.getEmptyColor());
    }

    @Test
    public void codeCanSetBuiltInTypeAndOverrideBothIcons() {
        ResourceLocation icon = new ResourceLocation("test:icon.png");
        code.addType("ELEMENTAL", new HudStyle().icon(icon));
        code.addEntity("Slime", new HudStyle().type(MobTypes.ELEMENTAL));
        HudStyle result = resolve("Slime", MobTypes.MONSTER);
        assertEquals("elemental", result.getType());
        assertEquals(icon, result.getIcon(false));
        assertEquals(icon, result.getIcon(true));
    }

    private HudStyle resolve(String name, MobTypes base) {
        List<HudStyles.Rules> layers = new ArrayList<>();
        layers.add(code);
        layers.addAll(HudStyleLoader.load(resources));
        return HudStyles.resolve(name, "test." + name, base, layers);
    }

    private void pack(String json) throws IOException {
        File folder = files.newFolder();
        File file = new File(folder, "assets/vintagedamageindicators/hud_styles.json");
        Files.createDirectories(
            file.getParentFile()
                .toPath());
        Files.write(
            file.toPath(),
            json.replace('\'', '"')
                .getBytes(StandardCharsets.UTF_8));
        resources.addResourcePack(new FolderResourcePack(folder));
    }
}
