package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class StoneSpikes extends AbstractSpike {

    public StoneSpikes() {
        super(Properties.ofFullCopy(Blocks.STONE)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.STONE;
    }
}