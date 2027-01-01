package tech.jarno.simple_spikes.fabric.datagen;

import net.blay09.mods.balm.api.config.reflection.Comment;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.item.SpikeItem;
import tech.jarno.simple_spikes.tag.ModTags;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class SpikeLanguageProvider extends FabricLanguageProvider {
    public SpikeLanguageProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        for (SpikeType type : SpikeType.values()) {
            translations.add(ModBlocks.get(type), englishName(type));
        }

        translations.add("itemGroup.simple_spikes.simple_spikes", "Simple Spikes");

        // %1$s is the damage, as a number.
        translations.add(SpikeItem.DAMAGE_KEY, "%1$s damage per hit");
        translations.add(SpikeItem.HARMLESS_KEY, "Deals no damage");
        translations.add(SpikeItem.NEVER_KILLS_KEY, "Never kills");
        translations.add(SpikeItem.IGNORES_ARMOR_KEY, "Ignores armor");
        translations.add(SpikeItem.BOUNCY_KEY, "Bouncy");
        translations.add(SpikeItem.STRONGER_WATERLOGGED_KEY, "Double damage when waterlogged");
        translations.add(SpikeItem.BLAST_PROOF_KEY, "Blast-proof");
        translations.add(SpikeItem.WEAKENS_WITH_AGE_KEY, "Weakens as it ages");

        addConfigTranslations(translations);
        translations.add(ModTags.SPIKES, "Spikes");
        translations.add(ModTags.SPIKE_ITEMS, "Spikes");
        translations.add(ModTags.IMMUNE_TO_SPIKES, "Immune to Spikes");
        translations.add(ModTags.AVOIDS_SPIKES, "Avoids Spikes");

        // %1$s is the victim. The ".player" messages are used when someone else hurt the victim shortly before.
        translations.add("death.attack.simple_spike", "%1$s found out spikes are sharp");
        translations.add("death.attack.simple_spike.player", "%1$s stepped on spikes while trying to escape %2$s");
        translations.add("death.attack.simple_spike_ignore_armor", "%1$s was pierced by a spike");
        translations.add("death.attack.simple_spike_ignore_armor.player", "%1$s was pierced by a spike while trying to escape %2$s");
        translations.add("death.attack.simple_spike_slime", "%1$s didn't bounce high enough");
        translations.add("death.attack.simple_spike_slime.player", "%1$s got bounced by %2$s");
        translations.add("death.attack.simple_spike_fall", "%1$s fell onto spikes");
        translations.add("death.attack.simple_spike_fall.player", "%1$s fell onto spikes while trying to escape %2$s");
    }

    // The names shown in the config screen, by field name. Each field's tooltip is its @Comment.
    private static final Map<String, String> CONFIG_NAMES = Map.ofEntries(
            Map.entry("damage", "Damage"),
            Map.entry("damage.wood", "Wood"),
            Map.entry("damage.stone", "Stone"),
            Map.entry("damage.copper", "Copper"),
            Map.entry("damage.copperWeakensWithAge", "Copper weakens with age"),
            Map.entry("damage.iron", "Iron"),
            Map.entry("damage.gold", "Gold"),
            Map.entry("damage.amethyst", "Amethyst"),
            Map.entry("damage.prismarine", "Prismarine"),
            Map.entry("damage.obsidian", "Obsidian"),
            Map.entry("damage.diamond", "Diamond"),
            Map.entry("damage.netherite", "Netherite"),
            Map.entry("damage.slime", "Slime"),
            Map.entry("damage.fallDamageMultiplier", "Fall damage multiplier"),
            Map.entry("damage.killsCountAsPlayerKills", "Kills count as player kills"),
            Map.entry("targets", "Targets"),
            Map.entry("targets.hurtPlayers", "Hurt players"),
            Map.entry("targets.sneakingProtects", "Sneaking protects"),
            Map.entry("targets.hurtPets", "Hurt pets"),
            Map.entry("targets.hurtVillagers", "Hurt villagers"),
            Map.entry("pathfinding", "Pathfinding"),
            Map.entry("pathfinding.petsAndVillagersAvoidSpikes", "Pets and villagers avoid spikes")
    );

    // The keys the config screens look up: a title, then a name and a tooltip for each category and setting. Balm's
    // screen, and the setting names on NeoForge, use config.simple_spikes.*. NeoForge's own screen title and category
    // headings use simple_spikes.configuration.*. Both get every key, so nothing shows up as a raw key.
    private static void addConfigTranslations(TranslationBuilder translations) {
        for (String prefix : List.of("config." + SimpleSpikes.MOD_ID, SimpleSpikes.MOD_ID + ".configuration")) {
            translations.add(prefix + ".title", "Simple Spikes");
            translations.add(prefix + ".common.title", "Simple Spikes");
            Set<String> paths = new HashSet<>();
            for (Field category : configFields(SimpleSpikesConfig.class)) {
                addConfigEntry(translations, prefix, category.getName(), category, paths);
                for (Field setting : configFields(category.getType())) {
                    addConfigEntry(translations, prefix, category.getName() + "." + setting.getName(), setting, paths);
                }
            }
            if (!paths.equals(CONFIG_NAMES.keySet())) {
                throw new IllegalStateException("CONFIG_NAMES has names for settings that are gone: " + CONFIG_NAMES.keySet().stream().filter(path -> !paths.contains(path)).toList());
            }
        }
    }

    private static void addConfigEntry(TranslationBuilder translations, String prefix, String path, Field field, Set<String> paths) {
        paths.add(path);
        String name = CONFIG_NAMES.get(path);
        Comment comment = field.getAnnotation(Comment.class);
        if (name == null || comment == null) {
            throw new IllegalStateException("Config entry " + path + " needs a name in CONFIG_NAMES and a @Comment");
        }
        translations.add(prefix + "." + path, name);
        translations.add(prefix + "." + path + ".tooltip", comment.value());
    }

    // The fields Balm turns into settings: public and neither static nor final.
    private static List<Field> configFields(Class<?> type) {
        return Arrays.stream(type.getFields())
                .filter(field -> !Modifier.isStatic(field.getModifiers()) && !Modifier.isFinal(field.getModifiers()))
                .toList();
    }

    // DARK_OAK becomes "Dark Oak Spikes".
    private static String englishName(SpikeType type) {
        return Arrays.stream(type.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" ")) + " Spikes";
    }
}
