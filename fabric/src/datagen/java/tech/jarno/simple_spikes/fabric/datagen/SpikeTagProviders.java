package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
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
    public static class Blocks extends FabricTagProvider.BlockTagProvider {
        public Blocks(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            for (SpikeType type : SpikeType.values()) {
                ResourceKey<Block> block = ResourceKey.create(Registries.BLOCK, type.getId());
                SpikeMaterial material = type.getMaterial();
                tag(ModTags.SPIKES).add(block);
                tag(material.getMineableWith()).add(block);
                TagKey<Block> toolTier = material.getNeededToolTier();
                if (toolTier != null) {
                    tag(toolTier).add(block);
                }
            }
            // Like obsidian itself: the Ender Dragon can't fly through it and break it.
            tag(BlockTags.DRAGON_IMMUNE).add(ResourceKey.create(Registries.BLOCK, SpikeType.OBSIDIAN.getId()));
            tag(ModTags.MINECOLONIES_DANGEROUS_BLOCKS).addTag(ModTags.SPIKES);
        }
    }

    public static class Items extends FabricTagProvider.ItemTagProvider {
        public Items(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries, Blocks blockTags) {
            super(output, registries, blockTags);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            copy(ModTags.SPIKES, ModTags.SPIKE_ITEMS);
        }
    }

    public static class EntityTypes extends FabricTagProvider<EntityType<?>> {
        public EntityTypes(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, Registries.ENTITY_TYPE, registries);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            // Empty, so spikes hurt every mob, and only pets and villagers walk around them, unless a datapack adds some.
            tag(ModTags.IMMUNE_TO_SPIKES);
            tag(ModTags.AVOIDS_SPIKES);
        }
    }
}
