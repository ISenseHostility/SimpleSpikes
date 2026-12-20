package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class IronSpikes extends AbstractSpike {

    public IronSpikes(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.ofFullCopy(Blocks.IRON_BLOCK)
                .requiresCorrectToolForDrops();
    }

    @Override
    public Type getType() {
        return Type.IRON;
    }
}