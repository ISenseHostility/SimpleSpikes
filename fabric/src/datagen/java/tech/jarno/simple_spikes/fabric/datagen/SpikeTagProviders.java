package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.block.SpikeMaterial;
import tech.jarno.simple_spikes.block.SpikeType;
import tech.jarno.simple_spikes.tag.ModTags;

import java.util.concurrent.CompletableFuture;

public class SpikeTagProviders {
    public static class Blocks extends FabricTagsProvider.BlockTagsProvider {
        public Blocks(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            for (SpikeType type : SpikeType.values()) {
                ResourceKey<Block> block = ResourceKey.create(Registries.BLOCK, type.getId());
                SpikeMaterial material = type.getMaterial();
                builder(ModTags.SPIKES).add(block);
                builder(material.getMineableWith()).add(block);
                TagKey<Block> toolTier = material.getNeededToolTier();
                if (toolTier != null) {
                    builder(toolTier).add(block);
                }
            }
            // Like obsidian itself: the Ender Dragon can't fly through it and break it.
            builder(BlockTags.DRAGON_IMMUNE).add(ResourceKey.create(Registries.BLOCK, SpikeType.OBSIDIAN.getId()));
            builder(ModTags.MINECOLONIES_DANGEROUS_BLOCKS).addTag(ModTags.SPIKES);
        }
    }

    public static class Items extends FabricTagsProvider.ItemTagsProvider {
        public Items(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries, Blocks blockTags) {
            super(output, registries, blockTags);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            copy(ModTags.SPIKES, ModTags.SPIKE_ITEMS);
        }
    }

    public static class EntityTypes extends FabricTagsProvider<EntityType<?>> {
        public EntityTypes(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, Registries.ENTITY_TYPE, registries);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            // Empty, so spikes hurt every mob, and only pets and villagers walk around them, unless a datapack adds some.
            builder(ModTags.IMMUNE_TO_SPIKES);
            builder(ModTags.AVOIDS_SPIKES);
        }
    }
}
