package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.tag.ModTags;

import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class SpikeLanguageProvider extends FabricLanguageProvider {
    public SpikeLanguageProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        for (SpikeType type : SpikeType.values()) {
            translations.add(ModBlocks.get(type).asBlock(), englishName(type));
        }

        translations.add("itemGroup.simple_spikes.simple_spikes", "Simple Spikes");
        translations.add(ModTags.SPIKES, "Spikes");
        translations.add(ModTags.SPIKE_ITEMS, "Spikes");

        // %1$s is the victim. The ".player" messages are used when someone else hurt the victim shortly before.
        translations.add("death.attack.simple_spike", "%1$s found out spikes are sharp");
        translations.add("death.attack.simple_spike.player", "%1$s stepped on spikes while trying to escape %2$s");
        translations.add("death.attack.simple_spike_ignore_armor", "%1$s was pierced by a spike");
        translations.add("death.attack.simple_spike_ignore_armor.player", "%1$s was pierced by a spike while trying to escape %2$s");
        translations.add("death.attack.simple_spike_slime", "%1$s didn't bounce high enough");
        translations.add("death.attack.simple_spike_slime.player", "%1$s got bounced by %2$s");
    }

    // DARK_OAK becomes "Dark Oak Spikes".
    private static String englishName(SpikeType type) {
        return Arrays.stream(type.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(" ")) + " Spikes";
    }
}
