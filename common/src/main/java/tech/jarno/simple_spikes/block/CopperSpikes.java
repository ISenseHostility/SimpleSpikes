package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CopperSpikes extends AbstractSpike {

    public CopperSpikes(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public static BlockBehaviour.Properties createProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK.weathering().unaffected())
                .requiresCorrectToolForDrops();
    }

    @Override
    public Type getType() {
        return Type.COPPER;
    }
}