package tech.jarno.simple_spikes.block;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import tech.jarno.simple_spikes.item.SpikeItem;

import java.util.EnumMap;
import java.util.Map;

public class ModBlocks {
    // Same odds as vanilla planks.
    private static final int WOOD_IGNITE_ODDS = 5;
    private static final int WOOD_BURN_ODDS = 20;
    // In ticks, as long as a plank: crafting makes 1 spike out of 1 plank.
    private static final int WOOD_FUEL_TIME = 300;

    private static final Map<SpikeType, DeferredBlock> SPIKES = new EnumMap<>(SpikeType.class);

    @FunctionalInterface
    public interface FlammabilityRegistrar {
        void setFlammable(Block block, int igniteOdds, int burnOdds);
    }

    public static void initialize(BalmBlockRegistrar blocks) {
        for (SpikeType type : SpikeType.values()) {
            DeferredBlock block = blocks.register(type.getName(), properties -> createBlock(type, properties), type::createProperties)
                    .withItem((spike, properties) -> new SpikeItem(type, spike, properties), type::createItemProperties)
                    .asDeferredBlock();
            SPIKES.put(type, block);
        }
    }

    // Unwaxed copper spikes age; every other spike stays as it is.
    private static SpikeBlock createBlock(SpikeType type, BlockBehaviour.Properties properties) {
        return type.isWeathering() ? new WeatheringCopperSpikeBlock(type, properties) : new SpikeBlock(type, properties);
    }

    public static DeferredBlock get(SpikeType type) {
        return SPIKES.get(type);
    }

    // Makes wooden spikes burn, in fires and as furnace fuel. Each loader passes in its own way to make a block burn. Call
    // it once the blocks and items are registered.
    public static void registerFlammability(FlammabilityRegistrar registrar) {
        for (SpikeType type : SpikeType.values()) {
            if (type.isFlammable()) {
                registrar.setFlammable(get(type).asBlock(), WOOD_IGNITE_ODDS, WOOD_BURN_ODDS);
                Balm.hooks().setBurnTime(get(type).asItem(), WOOD_FUEL_TIME);
            }
        }
    }
}
