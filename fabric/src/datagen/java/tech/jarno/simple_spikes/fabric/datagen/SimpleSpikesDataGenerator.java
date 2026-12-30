package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Generates every file that follows from the list of spikes in {@link tech.jarno.simple_spikes.block.SpikeType}:
 * block states, models, loot tables, recipes with their recipe book unlocks, tags and English names.
 * Run it with {@code ./gradlew :fabric:runDatagen}; it writes to {@code common/src/generated/resources}.
 */
public class SimpleSpikesDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(SpikeModelProvider::new);
        pack.addProvider(SpikeLootTableProvider::new);
        pack.addProvider(SpikeRecipeProvider::new);
        SpikeTagProviders.Blocks blockTags = pack.addProvider(SpikeTagProviders.Blocks::new);
        pack.addProvider((output, registries) -> new SpikeTagProviders.Items(output, registries, blockTags));
        pack.addProvider(SpikeTagProviders.EntityTypes::new);
        pack.addProvider(SpikeLanguageProvider::new);
    }
}
