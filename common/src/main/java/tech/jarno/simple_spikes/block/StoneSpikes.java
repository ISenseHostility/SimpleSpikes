package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class StoneSpikes extends AbstractSpike {

    public StoneSpikes(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.ofFullCopy(Blocks.STONE)
                .requiresCorrectToolForDrops();
    }

    @Override
    public Type getType() {
        return Type.STONE;
    }
}