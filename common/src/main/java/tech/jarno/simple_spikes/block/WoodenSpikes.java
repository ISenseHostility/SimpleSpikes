package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class WoodenSpikes extends AbstractSpike {

    public WoodenSpikes(Properties properties) {
        super(properties);
    }

    public static Properties createProperties() {
        return Properties.ofFullCopy(Blocks.OAK_PLANKS);
    }

    @Override
    public Type getType() {
        return Type.WOODEN;
    }
}