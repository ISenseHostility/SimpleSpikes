package tech.jarno.simple_spikes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.tag.ModTags;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that every spike in {@link SpikeType} has everything it needs to work in game. Most of these files are
 * written by the data generators, so a failure usually means they need running again: ./gradlew :fabric:runDatagen
 */
class SpikeDataTest {
    private static final Path MAIN = Path.of("src/main/resources");
    private static final Path GENERATED = Path.of("src/generated/resources");

    private static final String ASSETS = "assets/simple_spikes/";
    private static final String DATA = "data/simple_spikes/";

    // Where each generated file of a spike goes, by the spike's name.
    private static final List<String> GENERATED_FILES = List.of(
            ASSETS + "blockstates/%s.json",
            ASSETS + "models/block/%s.json",
            ASSETS + "models/item/%s.json",
            DATA + "recipes/%s.json",
            DATA + "advancements/recipes/misc/%s.json",
            DATA + "loot_tables/blocks/%s.json"
    );

    private static final List<String> TEXTURES = List.of(
            ASSETS + "textures/block/%s.png",
            ASSETS + "textures/item/%s.png"
    );

    @BeforeAll
    static void bootstrap() {
        // Minecraft 1.20.1 can't create the registry keys that the spike list uses before its registries are set up.
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasGeneratedFiles(SpikeType type) {
        for (String file : GENERATED_FILES) {
            Path path = GENERATED.resolve(file.formatted(type.getName()));
            assertTrue(Files.isRegularFile(path), "Missing " + path + ". Run the data generators.");
        }
    }

    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasTextures(SpikeType type) {
        for (String file : TEXTURES) {
            Path path = MAIN.resolve(file.formatted(type.getName()));
            assertTrue(Files.isRegularFile(path), "Missing texture " + path);
        }
    }

    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasName(SpikeType type) throws IOException {
        JsonObject lang = readJson(GENERATED.resolve(ASSETS + "lang/en_us.json")).getAsJsonObject();
        String key = "block.simple_spikes." + type.getName();
        assertTrue(lang.has(key), "No English name for " + key);
    }

    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasToolTags(SpikeType type) throws IOException {
        assertInTag(ModTags.SPIKES, type);
        assertInTag(type.getMaterial().getMineableWith(), type);
        TagKey<Block> toolTier = type.getMaterial().getNeededToolTier();
        if (toolTier != null) {
            assertInTag(toolTier, type);
        }
    }

    @Test
    void generatesNothingForSpikesThatAreGone() throws IOException {
        Set<String> names = Arrays.stream(SpikeType.values()).map(SpikeType::getName).collect(Collectors.toSet());
        for (String file : GENERATED_FILES) {
            Path folder = GENERATED.resolve(file.formatted("x")).getParent();
            try (Stream<Path> files = Files.list(folder)) {
                for (Path path : files.toList()) {
                    String name = path.getFileName().toString().replace(".json", "");
                    assertTrue(names.contains(name), path + " is for no spike in SpikeType. Run the data generators.");
                }
            }
        }
    }

    private static void assertInTag(TagKey<Block> tag, SpikeType type) throws IOException {
        Path path = GENERATED.resolve("data/" + tag.location().getNamespace() + "/tags/blocks/" + tag.location().getPath() + ".json");
        assertTrue(Files.isRegularFile(path), "Missing tag " + path);
        Set<String> values = readJson(path).getAsJsonObject().getAsJsonArray("values").asList().stream()
                .map(JsonElement::getAsString)
                .collect(Collectors.toSet());
        assertTrue(values.contains(type.getId().toString()), type.getId() + " is not in " + path);
    }

    private static JsonElement readJson(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path));
    }
}
