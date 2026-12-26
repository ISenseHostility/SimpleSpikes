package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.core.Direction;
import net.minecraft.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.data.models.blockstates.PropertyDispatch;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.Optional;

public class SpikeModelProvider extends FabricModelProvider {
    // The shared spike shape, drawn in Blockbench. It lives in src/main/resources, as it isn't generated.
    private static final ModelTemplate SPIKES = new ModelTemplate(
            Optional.of(SimpleSpikes.id("block/spikes")), Optional.empty(), TextureSlot.TEXTURE, TextureSlot.PARTICLE);

    // Vanilla's own, for lightning rods and end rods. It is private in this version, so it is copied here.
    private static final PropertyDispatch ROTATIONS_COLUMN_WITH_FACING = PropertyDispatch.property(BlockStateProperties.FACING)
            .select(Direction.DOWN, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R180))
            .select(Direction.UP, Variant.variant())
            .select(Direction.NORTH, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90))
            .select(Direction.SOUTH, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180))
            .select(Direction.WEST, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270))
            .select(Direction.EAST, Variant.variant().with(VariantProperties.X_ROT, VariantProperties.Rotation.R90).with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90));

    public SpikeModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        for (SpikeType type : SpikeType.values()) {
            Block block = ModBlocks.get(type);
            // Waxed copper spikes use the textures of the unwaxed ones, as waxed copper blocks do.
            Block textures = ModBlocks.get(type.getTextureSource());
            ResourceLocation blockModel = SPIKES.create(block, TextureMapping.defaultTexture(textures), generators.modelOutput);
            // The model points up. Like a lightning rod's, it is turned to point the way the spike faces.
            generators.blockStateOutput.accept(MultiVariantGenerator.multiVariant(block, Variant.variant().with(VariantProperties.MODEL, blockModel))
                    .with(ROTATIONS_COLUMN_WITH_FACING));

            // The item is drawn flat, from its own texture.
            Item item = block.asItem();
            ModelTemplates.FLAT_ITEM.create(ModelLocationUtils.getModelLocation(item), TextureMapping.layer0(textures.asItem()), generators.modelOutput);
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        // Spike items are generated with their blocks.
    }
}
