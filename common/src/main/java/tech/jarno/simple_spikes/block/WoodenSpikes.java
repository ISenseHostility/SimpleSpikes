package tech.jarno.simple_spikes.block;

import net.minecraft.world.level.block.Blocks;

public class WoodenSpikes extends AbstractSpike {

    public WoodenSpikes() {
        super(Properties.ofFullCopy(Blocks.OAK_PLANKS));
    }

    @Override
    public Type getType() {
        return Type.WOODEN;
    }
}