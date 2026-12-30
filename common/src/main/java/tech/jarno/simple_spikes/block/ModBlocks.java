package tech.jarno.simple_spikes.block;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.block.BalmBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.EnumMap;
import java.util.Map;

public class ModBlocks {
    // Same odds as vanilla planks.
    private static final int WOOD_IGNITE_ODDS = 5;
    private static final int WOOD_BURN_ODDS = 20;
    // In ticks, as long as a plank: crafting makes 1 spike out of 1 plank.
    private static final int WOOD_FUEL_TIME = 300;

    private static final Map<SpikeType, DeferredObject<Block>> SPIKES = new EnumMap<>(SpikeType.class);

    @FunctionalInterface
    public interface FlammabilityRegistrar {
        void setFlammable(Block block, int igniteOdds, int burnOdds);
    }

    public static void initialize(BalmBlocks blocks) {
        for (SpikeType type : SpikeType.values()) {
            SPIKES.put(type, blocks.registerBlock(id -> createBlock(type, type.createProperties()), type.getId()));
        }
    }

    // Unwaxed copper spikes age; every other spike stays as it is.
    private static SpikeBlock createBlock(SpikeType type, BlockBehaviour.Properties properties) {
        return type.isWeathering() ? new WeatheringCopperSpikeBlock(type, properties) : new SpikeBlock(type, properties);
    }

    /** The registered block of a spike. Only call this once the blocks are registered. */
    public static Block get(SpikeType type) {
        return SPIKES.get(type).get();
    }

    // Makes wooden spikes burn, in fires and as furnace fuel. Each loader passes in its own way to make a block burn. Call
    // it once the blocks and items are registered.
    public static void registerFlammability(FlammabilityRegistrar registrar) {
        for (SpikeType type : SpikeType.values()) {
            if (type.isFlammable()) {
                registrar.setFlammable(get(type), WOOD_IGNITE_ODDS, WOOD_BURN_ODDS);
                Balm.getHooks().setBurnTime(get(type).asItem(), WOOD_FUEL_TIME);
            }
        }
    }
}
