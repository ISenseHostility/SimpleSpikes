package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;

public class StoneSpikes extends AbstractSpike {

    public StoneSpikes(Block base) {
        super(Properties.ofFullCopy(base)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.STONE;
    }
}