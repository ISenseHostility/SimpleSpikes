package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Block;

public class WoodenSpikes extends AbstractSpike {

    // Copy the matching planks, so each wood keeps its own sounds, map color and (for nether wood) fire resistance.
    public WoodenSpikes(Block planks) {
        super(Properties.ofFullCopy(planks));
    }

    @Override
    public Type getType() {
        return Type.WOODEN;
    }
}