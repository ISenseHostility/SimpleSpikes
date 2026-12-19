package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class NetheriteSpikes extends AbstractSpike {

    public NetheriteSpikes() {
        super(Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public Type getType() {
        return Type.NETHERITE;
    }
}