package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;

public class WoodenSpikes extends AbstractSpike {

    public WoodenSpikes(Properties properties) {
        super(properties);
    }

    // Copy the matching planks, so each wood keeps its own sounds, map color and (for nether wood) fire resistance.
    public static Properties createProperties(Block planks) {
        return Properties.ofFullCopy(planks);
    }

    @Override
    public Type getType() {
        return Type.WOODEN;
    }
}
