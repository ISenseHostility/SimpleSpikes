package tech.jarno.simple_spikes.fabric.datagen;

import com.mojang.math.Quadrant;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeBlock;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.Optional;

public class SpikeModelProvider extends FabricModelProvider {
    // The shared spike shape, drawn in Blockbench. It lives in src/main/resources, as it isn't generated.
    private static final ModelTemplate SPIKES = new ModelTemplate(
            Optional.of(SimpleSpikes.id("block/spikes")), Optional.empty(), TextureSlot.TEXTURE, TextureSlot.PARTICLE);

    // Turns the model, which points up, to point the way the spike faces. Vanilla's own copy of this is private.
    private static final PropertyDispatch<VariantMutator> ROTATIONS = PropertyDispatch.modify(SpikeBlock.FACING)
            .select(Direction.UP, variant -> variant)
            .select(Direction.DOWN, VariantMutator.X_ROT.withValue(Quadrant.R180))
            .select(Direction.NORTH, VariantMutator.X_ROT.withValue(Quadrant.R90))
            .select(Direction.EAST, VariantMutator.X_ROT.withValue(Quadrant.R90).then(VariantMutator.Y_ROT.withValue(Quadrant.R90)))
            .select(Direction.SOUTH, VariantMutator.X_ROT.withValue(Quadrant.R90).then(VariantMutator.Y_ROT.withValue(Quadrant.R180)))
            .select(Direction.WEST, VariantMutator.X_ROT.withValue(Quadrant.R90).then(VariantMutator.Y_ROT.withValue(Quadrant.R270)));

    public SpikeModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        for (SpikeType type : SpikeType.values()) {
            Block block = ModBlocks.get(type).asBlock();
            // Waxed copper spikes use the textures of the unwaxed ones, as waxed copper blocks do.
            Block textures = ModBlocks.get(type.getTextureSource()).asBlock();
            Identifier blockModel = SPIKES.create(block, TextureMapping.defaultTexture(textures), generators.modelOutput);
            generators.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, new MultiVariant(WeightedList.of(new Variant(blockModel))))
                    .with(ROTATIONS));

            // The item is drawn flat, from its own texture.
            Item item = block.asItem();
            Identifier itemModel = ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(textures.asItem()), generators.modelOutput);
            generators.itemModelOutput.accept(item, ItemModelUtils.plainModel(itemModel));
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        // Spike items are generated with their blocks.
    }
}
