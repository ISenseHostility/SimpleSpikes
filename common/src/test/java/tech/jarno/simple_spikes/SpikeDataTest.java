package tech.jarno.simple_spikes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;
import tech.jarno.simple_spikes.tag.ModTags;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
            DATA + "loot_tables/blocks/%s.json"
    );

    // Recipes are named after what they make, but not always just that: netherite_spikes_smithing makes
    // netherite_spikes. So the recipe checks go by the result in each recipe.
    private static final Path RECIPES = GENERATED.resolve(DATA + "recipes");
    private static final Path RECIPE_ADVANCEMENTS = GENERATED.resolve(DATA + "advancements/recipes/misc");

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
    void hasRecipe(SpikeType type) throws IOException {
        List<String> recipes = recipesFor(type);
        if (type.getPreviousAge().isPresent()) {
            // Like exposed copper blocks, aged copper spikes only come from aging.
            assertTrue(recipes.isEmpty(), type.getId() + " should only come from aging, but " + recipes + " make it");
            return;
        }
        assertFalse(recipes.isEmpty(), "No recipe makes " + type.getId() + ". Run the data generators.");
        for (String recipe : recipes) {
            Path advancement = RECIPE_ADVANCEMENTS.resolve(recipe + ".json");
            assertTrue(Files.isRegularFile(advancement), "Missing " + advancement + ", so the recipe book never shows " + recipe + ". Run the data generators.");
        }
    }

    @Test
    void netheriteSpikesAreAnUpgradeOfDiamondSpikes() throws IOException {
        List<String> recipes = recipesFor(SpikeType.NETHERITE);
        assertEquals(List.of("netherite_spikes_smithing"), recipes, "Netherite spikes should only come from the smithing table");
        JsonObject recipe = readJson(RECIPES.resolve("netherite_spikes_smithing.json")).getAsJsonObject();
        assertEquals("minecraft:smithing_transform", recipe.get("type").getAsString());
        assertEquals("minecraft:netherite_upgrade_smithing_template", recipe.getAsJsonObject("template").get("item").getAsString());
        assertEquals(SpikeType.DIAMOND.getId().toString(), recipe.getAsJsonObject("base").get("item").getAsString());
        assertEquals("minecraft:netherite_ingot", recipe.getAsJsonObject("addition").get("item").getAsString());
    }

    // Stone spikes can also be cut in a stonecutter, 1 spike from 1 block. Crafting costs the same: 3 blocks for 3.
    @Test
    void stoneSpikesCanBeCutInAStonecutter() throws IOException {
        Map<String, String> materials = Map.of(
                "stone_spikes", "stone",
                "cobblestone_spikes", "cobblestone",
                "deepslate_spikes", "cobbled_deepslate",
                "blackstone_spikes", "blackstone",
                "prismarine_spikes", "prismarine");
        Set<String> cut = new HashSet<>();
        for (Path path : listJson(RECIPES)) {
            JsonObject recipe = readJson(path).getAsJsonObject();
            if (!recipe.get("type").getAsString().equals("minecraft:stonecutting")) {
                continue;
            }
            String spike = resultOf(path).replace("simple_spikes:", "");
            String material = materials.get(spike);
            assertEquals(spike + "_from_" + material + "_stonecutting", nameOf(path));
            assertEquals("minecraft:" + material, recipe.getAsJsonObject("ingredient").get("item").getAsString(), path + " cuts the wrong block");
            assertEquals(1, recipe.get("count").getAsInt(), path + " should make 1 spike");
            cut.add(spike);
        }
        assertEquals(materials.keySet(), cut, "Wrong set of spikes from the stonecutter. Run the data generators.");
    }

    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasTextures(SpikeType type) {
        for (String file : TEXTURES) {
            Path path = MAIN.resolve(file.formatted(type.getTextureSource().getName()));
            assertTrue(Files.isRegularFile(path), "Missing texture " + path);
        }
    }

    // Copper spikes age from new to oxidized, and each age has a waxed twin that honeycomb makes and an axe undoes.
    @Test
    void copperSpikesAgeInOrder() throws IOException {
        List<SpikeType> ages = List.of(SpikeType.COPPER, SpikeType.EXPOSED_COPPER, SpikeType.WEATHERED_COPPER, SpikeType.OXIDIZED_COPPER);
        for (int age = 0; age < ages.size(); age++) {
            SpikeType type = ages.get(age);
            assertEquals(age, type.getCopperAge(), type + " has the wrong age");
            assertEquals(age + 1 < ages.size() ? Optional.of(ages.get(age + 1)) : Optional.empty(), type.getNextAge(), type + " ages into the wrong spike");
            assertEquals(age > 0 ? Optional.of(ages.get(age - 1)) : Optional.empty(), type.getPreviousAge(), type + " scrapes back to the wrong spike");

            assertEquals(Optional.of(SpikeType.COPPER), type.getFirstAge(), type + " should be like new after lightning strikes it");
            SpikeType waxed = type.getWaxed().orElseThrow(() -> new AssertionError(type + " can't be waxed"));
            assertEquals(Optional.of(type), waxed.getUnwaxed(), waxed + " unwaxes to the wrong spike");
            assertEquals(age, waxed.getCopperAge(), waxed + " has the wrong age");
            assertTrue(waxed.getNextAge().isEmpty() && waxed.getWaxed().isEmpty(), waxed + " should neither age nor take more wax");
            assertTrue(waxed.getFirstAge().isEmpty() && waxed.getPreviousAge().isEmpty(), waxed + " should not change when lightning strikes it");

            JsonObject recipe = readJson(RECIPES.resolve(waxed.getName() + "_from_honeycomb.json")).getAsJsonObject();
            Set<String> ingredients = recipe.getAsJsonArray("ingredients").asList().stream().map(ingredient -> ingredient.getAsJsonObject().get("item").getAsString()).collect(Collectors.toSet());
            assertEquals(Set.of(type.getId().toString(), "minecraft:honeycomb"), ingredients, waxed + " should be made from " + type + " and a honeycomb");
        }
        for (SpikeType type : SpikeType.values()) {
            if (!ages.contains(type) && !type.isWaxed()) {
                assertEquals(0, type.getCopperAge(), type + " isn't copper, so it can't age");
                assertTrue(type.getNextAge().isEmpty() && type.getWaxed().isEmpty(), type + " isn't copper, so it can't age or be waxed");
            }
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

    // MineColonies citizens have their own pathfinding, which only walks around the blocks in MineColonies' own tag.
    @Test
    void mineColoniesCitizensWalkAroundSpikes() throws IOException {
        JsonObject tag = readJson(GENERATED.resolve("data/minecolonies/tags/blocks/dangerousblocks.json")).getAsJsonObject();
        assertFalse(tag.has("replace") && tag.get("replace").getAsBoolean(), "The tag should add to what MineColonies and datapacks put in it");
        Set<String> values = tag.getAsJsonArray("values").asList().stream().map(JsonElement::getAsString).collect(Collectors.toSet());
        assertEquals(Set.of("#simple_spikes:spikes"), values, "minecolonies:dangerousblocks should have every spike. Run the data generators.");
    }

    // Datapacks fill these tags. They have to ship, so datapacks can find them, and they have to be empty, so by default spikes
    // hurt every mob, and only pets and villagers walk around them.
    @Test
    void entityTagsAreEmptyByDefault() throws IOException {
        for (TagKey<EntityType<?>> tag : List.of(ModTags.IMMUNE_TO_SPIKES, ModTags.AVOIDS_SPIKES)) {
            Path path = GENERATED.resolve("data/" + tag.location().getNamespace() + "/tags/entity_types/" + tag.location().getPath() + ".json");
            assertTrue(Files.isRegularFile(path), "Missing tag " + path + ". Run the data generators.");
            JsonObject json = readJson(path).getAsJsonObject();
            assertFalse(json.has("replace") && json.get("replace").getAsBoolean(), "The tag should add to what datapacks put in it");
            assertTrue(json.getAsJsonArray("values").isEmpty(), tag.location() + " should be empty by default");
        }
    }

    // The Ender Dragon breaks every block it flies through except the ones in this tag, which has obsidian in it.
    @Test
    void dragonsCannotBreakObsidianSpikes() throws IOException {
        Path path = GENERATED.resolve("data/minecraft/tags/blocks/dragon_immune.json");
        assertTrue(Files.isRegularFile(path), "Missing tag " + path + ". Run the data generators.");
        JsonObject tag = readJson(path).getAsJsonObject();
        assertFalse(tag.has("replace") && tag.get("replace").getAsBoolean(), "The tag should add to Minecraft's own blocks");
        Set<String> values = tag.getAsJsonArray("values").asList().stream().map(JsonElement::getAsString).collect(Collectors.toSet());
        assertEquals(Set.of(SpikeType.OBSIDIAN.getId().toString()), values, "Only obsidian spikes should stop the Ender Dragon");
    }

    // Overworld wooden spikes burn in fires and furnaces, like the planks they are made of. Nothing else does.
    @Test
    void onlyOverworldWoodBurns() {
        Set<SpikeType> burning = Arrays.stream(SpikeType.values()).filter(SpikeType::isFlammable).collect(Collectors.toSet());
        assertEquals(Set.of(SpikeType.OAK, SpikeType.SPRUCE, SpikeType.BIRCH, SpikeType.JUNGLE, SpikeType.ACACIA, SpikeType.DARK_OAK,
                SpikeType.MANGROVE, SpikeType.CHERRY, SpikeType.BAMBOO), burning);
    }

    // A spike can point any of the six ways, so its block state needs a model for each.
    @ParameterizedTest
    @EnumSource(SpikeType.class)
    void hasAModelForEveryFacing(SpikeType type) throws IOException {
        JsonObject variants = readJson(GENERATED.resolve(ASSETS + "blockstates/" + type.getName() + ".json")).getAsJsonObject()
                .getAsJsonObject("variants");
        for (Direction facing : Direction.values()) {
            String key = "facing=" + facing.getSerializedName();
            assertTrue(variants.has(key), type.getName() + " has no model for " + key + ". Run the data generators.");
        }
    }

    // Every spike damage type needs a death message, for a death with and without a mob or player to blame.
    @Test
    void damageTypesHaveDeathMessages() throws IOException {
        JsonObject lang = readJson(GENERATED.resolve(ASSETS + "lang/en_us.json")).getAsJsonObject();
        List<Path> damageTypes = listJson(MAIN.resolve("data/simple_spikes/damage_type"));
        assertFalse(damageTypes.isEmpty(), "Found no damage types");
        for (Path path : damageTypes) {
            String key = "death.attack." + readJson(path).getAsJsonObject().get("message_id").getAsString();
            assertTrue(lang.has(key), "No death message " + key + " for " + path);
            assertTrue(lang.has(key + ".player"), "No death message " + key + ".player for " + path);
        }
    }

    // Mobs killed by spikes only drop what they drop for players if a server turns that on, and then every way spikes kill counts.
    @Test
    void spikeKillsOnlyCountAsPlayerKillsIfTurnedOn() throws IOException {
        assertFalse(new SimpleSpikesConfig().damage.killsCountAsPlayerKills, "Mob farms should work as before by default");
        Set<String> listed = ModDamageTypes.ALL.stream().map(type -> type.location().getPath()).collect(Collectors.toSet());
        Set<String> files = listJson(MAIN.resolve("data/simple_spikes/damage_type")).stream().map(SpikeDataTest::nameOf).collect(Collectors.toSet());
        assertEquals(files, listed, "ModDamageTypes.ALL doesn't match the damage types");
    }

    // Falling onto spikes counts as a fall, like pointed dripstone's stalagmite: Feather Falling protects from it and
    // armor doesn't.
    @Test
    void fallingOntoSpikesIsAFall() throws IOException {
        for (String tag : List.of("is_fall", "bypasses_armor")) {
            JsonObject json = readJson(MAIN.resolve("data/minecraft/tags/damage_type/" + tag + ".json")).getAsJsonObject();
            Set<String> values = json.getAsJsonArray("values").asList().stream().map(JsonElement::getAsString).collect(Collectors.toSet());
            assertTrue(values.contains("simple_spikes:simple_spike_fall"), "simple_spikes:simple_spike_fall is not in minecraft:" + tag);
        }
    }

    // A mixin that isn't in the list does nothing, and one that is gone crashes the game.
    @Test
    void everyMixinIsListed() throws IOException {
        Set<String> listed = readJson(MAIN.resolve("simple_spikes.mixins.json")).getAsJsonObject().getAsJsonArray("mixins").asList().stream()
                .map(JsonElement::getAsString)
                .collect(Collectors.toSet());
        try (Stream<Path> files = Files.list(Path.of("src/main/java/tech/jarno/simple_spikes/mixin"))) {
            Set<String> mixins = files.map(path -> path.getFileName().toString().replace(".java", "")).collect(Collectors.toSet());
            assertEquals(mixins, listed, "simple_spikes.mixins.json doesn't match the mixin classes");
        }
    }

    // Every config setting needs a name and a tooltip in the config screen. The data generator writes them, and fails
    // if a setting has no name.
    @Test
    void configHasNamesAndTooltips() throws IOException {
        JsonObject lang = readJson(GENERATED.resolve(ASSETS + "lang/en_us.json")).getAsJsonObject();
        for (Field category : configFields(SimpleSpikesConfig.class)) {
            List<Field> settings = configFields(category.getType());
            assertFalse(settings.isEmpty(), "Config category " + category.getName() + " has no settings");
            for (Field setting : settings) {
                String key = "config.simple_spikes." + category.getName() + "." + setting.getName();
                assertTrue(lang.has(key), "No name for config setting " + key + ". Run the data generators.");
                assertTrue(lang.has(key + ".tooltip"), "No tooltip for config setting " + key + ". Run the data generators.");
            }
        }
    }

    @Test
    void generatesNoRecipesForSpikesThatAreGone() throws IOException {
        Set<String> ids = Arrays.stream(SpikeType.values()).map(type -> type.getId().toString()).collect(Collectors.toSet());
        Set<String> recipes = new HashSet<>();
        for (Path path : listJson(RECIPES)) {
            String result = resultOf(path);
            assertTrue(ids.contains(result), path + " makes " + result + ", which is no spike in SpikeType. Run the data generators.");
            recipes.add(nameOf(path));
        }
        for (Path path : listJson(RECIPE_ADVANCEMENTS)) {
            assertTrue(recipes.contains(nameOf(path)), path + " unlocks a recipe that is gone. Run the data generators.");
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

    // The names, without .json, of the recipes that make this spike.
    private static List<String> recipesFor(SpikeType type) throws IOException {
        List<String> recipes = new ArrayList<>();
        for (Path path : listJson(RECIPES)) {
            if (resultOf(path).equals(type.getId().toString())) {
                recipes.add(nameOf(path));
            }
        }
        return recipes;
    }

    private static String resultOf(Path recipe) throws IOException {
        // Stonecutting recipes name the result directly.
        JsonElement result = readJson(recipe).getAsJsonObject().get("result");
        return result.isJsonObject() ? result.getAsJsonObject().get("item").getAsString() : result.getAsString();
    }

    private static List<Path> listJson(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(path -> path.toString().endsWith(".json")).sorted().toList();
        }
    }

    private static String nameOf(Path path) {
        return path.getFileName().toString().replace(".json", "");
    }

    // The fields Balm turns into config settings: public and neither static nor final.
    private static List<Field> configFields(Class<?> type) {
        return Arrays.stream(type.getFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()))
                .toList();
    }

    private static JsonElement readJson(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path));
    }
}
