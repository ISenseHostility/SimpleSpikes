package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class CopperSpikes extends AbstractSpike {

    public CopperSpikes() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_BLOCK)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.COPPER;
    }
}