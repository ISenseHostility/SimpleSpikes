package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.Variant;
import net.minecraft.data.models.blockstates.VariantProperties;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.ModelTemplates;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.Optional;

public class SpikeModelProvider extends FabricModelProvider {
    // The shared spike shape, drawn in Blockbench. It lives in src/main/resources, as it isn't generated.
    private static final ModelTemplate SPIKES = new ModelTemplate(
            Optional.of(SimpleSpikes.id("block/spikes")), Optional.empty(), TextureSlot.TEXTURE, TextureSlot.PARTICLE);

    public SpikeModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        for (SpikeType type : SpikeType.values()) {
            Block block = ModBlocks.get(type);
            ResourceLocation blockModel = SPIKES.create(block, TextureMapping.defaultTexture(block), generators.modelOutput);
            generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, blockModel)));

            // The item is drawn flat, from its own texture.
            Item item = block.asItem();
            ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(item), generators.modelOutput);
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        // Spike items are generated with their blocks.
    }
}
