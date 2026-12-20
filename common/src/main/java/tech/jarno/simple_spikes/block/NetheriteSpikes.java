package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class NetheriteSpikes extends AbstractSpike {

    public NetheriteSpikes(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.ofFullCopy(Blocks.NETHERITE_BLOCK)
                .requiresCorrectToolForDrops();
    }

    @Override
    public Type getType() {
        return Type.NETHERITE;
    }
}