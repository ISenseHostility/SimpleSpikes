package tech.jarno.simple_spikes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * An unwaxed copper spike. Like a copper block, it slowly ages from new to exposed, weathered and oxidized, and ages
 * faster next to older copper. Being a {@link WeatheringCopper}, it also counts as copper to the copper blocks around
 * it.
 */
public class WeatheringCopperSpikeBlock extends SpikeBlock implements WeatheringCopper {

    public WeatheringCopperSpikeBlock(SpikeType type, Properties properties) {
        super(type, properties);
    }

    @Override
    public WeatherState getAge() {
        return WeatherState.values()[getType().getCopperAge()];
    }

    @Override
    public Optional<BlockState> getNext(BlockState state) {
        return getType().getNextAge().map(next -> ModBlocks.get(next).asBlock().withPropertiesOf(state));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return getType().getNextAge().isPresent();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        changeOverTime(state, level, pos, random);
    }
}
