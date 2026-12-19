package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class DiamondSpikes extends AbstractSpike {

    public DiamondSpikes() {
        super(Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.DIAMOND;
    }
}