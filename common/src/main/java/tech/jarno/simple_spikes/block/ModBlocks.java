package tech.jarno.simple_spikes.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {
    public static DeferredBlock copperSpikes;
    public static DeferredBlock diamondSpikes;
    public static DeferredBlock goldSpikes;
    public static DeferredBlock ironSpikes;
    public static DeferredBlock netheriteSpikes;
    public static DeferredBlock slimeSpikes;
    public static DeferredBlock stoneSpikes;
    public static DeferredBlock cobblestoneSpikes;
    public static DeferredBlock oakSpikes;
    public static DeferredBlock darkOakSpikes;
    public static DeferredBlock birchSpikes;
    public static DeferredBlock jungleSpikes;
    public static DeferredBlock acaciaSpikes;
    public static DeferredBlock spruceSpikes;
    public static DeferredBlock warpedSpikes;
    public static DeferredBlock crimsonSpikes;
    public static DeferredBlock mangroveSpikes;
    public static DeferredBlock cherrySpikes;
    public static DeferredBlock paleOakSpikes;

    private record SpikeEntry(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            Supplier<BlockBehaviour.Properties> properties,
            Consumer<DeferredBlock> setter
    ) {}

    private static final List<SpikeEntry> SPIKES = List.of(
            new SpikeEntry("copper_spikes", CopperSpikes::new, CopperSpikes::createProperties, b -> copperSpikes = b),
            new SpikeEntry("diamond_spikes", DiamondSpikes::new, DiamondSpikes::createProperties, b -> diamondSpikes = b),
            new SpikeEntry("gold_spikes", GoldSpikes::new, GoldSpikes::createProperties, b -> goldSpikes = b),
            new SpikeEntry("iron_spikes", IronSpikes::new, IronSpikes::createProperties, b -> ironSpikes = b),
            new SpikeEntry("netherite_spikes", NetheriteSpikes::new, NetheriteSpikes::createProperties, b -> netheriteSpikes = b),
            new SpikeEntry("slime_spikes", SlimeSpikes::new, SlimeSpikes::createProperties, b -> slimeSpikes = b),

            // stone variants
            new SpikeEntry("stone_spikes", StoneSpikes::new, StoneSpikes::createProperties, b -> stoneSpikes = b),
            new SpikeEntry("cobblestone_spikes", StoneSpikes::new, StoneSpikes::createProperties, b -> cobblestoneSpikes = b),

            // wooden variants
            new SpikeEntry("oak_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> oakSpikes = b),
            new SpikeEntry("dark_oak_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> darkOakSpikes = b),
            new SpikeEntry("birch_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> birchSpikes = b),
            new SpikeEntry("jungle_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> jungleSpikes = b),
            new SpikeEntry("acacia_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> acaciaSpikes = b),
            new SpikeEntry("spruce_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> spruceSpikes = b),
            new SpikeEntry("warped_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> warpedSpikes = b),
            new SpikeEntry("crimson_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> crimsonSpikes = b),
            new SpikeEntry("cherry_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> cherrySpikes = b),
            new SpikeEntry("mangrove_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> mangroveSpikes = b),
            new SpikeEntry("pale_oak_spikes", WoodenSpikes::new, WoodenSpikes::createProperties, b -> paleOakSpikes = b)
    );

    public static void initialize(BalmBlockRegistrar blocks) {
        for (SpikeEntry entry : SPIKES) {
            entry.setter.accept(blocks.register(entry.name, entry.factory, entry.properties)
                    .withDefaultItem()
                    .asDeferredBlock());
        }
    }
}
