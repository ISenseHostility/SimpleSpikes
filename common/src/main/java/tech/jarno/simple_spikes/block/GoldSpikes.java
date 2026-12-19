package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class GoldSpikes extends AbstractSpike {

    public GoldSpikes() {
        super(Properties.ofFullCopy(Blocks.GOLD_BLOCK)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.GOLD;
    }
}