package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class SpikeLootTableProvider extends FabricBlockLootSubProvider {
    public SpikeLootTableProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        // Each spike drops itself, unless an explosion destroys it.
        for (SpikeType type : SpikeType.values()) {
            dropSelf(ModBlocks.get(type).asBlock());
        }
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        // Give each table its own random sequence, as vanilla's block loot tables have.
        super.generate((key, table) -> output.accept(key, table.setRandomSequence(key.identifier())));
    }
}
