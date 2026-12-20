package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class DiamondSpikes extends AbstractSpike {

    public DiamondSpikes(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)
                .requiresCorrectToolForDrops();
    }

    @Override
    public Type getType() {
        return Type.DIAMOND;
    }
}
