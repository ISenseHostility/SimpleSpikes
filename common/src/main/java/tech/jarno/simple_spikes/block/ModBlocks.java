package tech.jarno.simple_spikes.block;

import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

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

    // Same odds as vanilla planks.
    private static final int WOOD_IGNITE_ODDS = 5;
    private static final int WOOD_BURN_ODDS = 20;

    @FunctionalInterface
    public interface FlammabilityRegistrar {
        void setFlammable(Block block, int igniteOdds, int burnOdds);
    }

    private record SpikeEntry(
            String name,
            Function<BlockBehaviour.Properties, Block> factory,
            Supplier<BlockBehaviour.Properties> properties,
            UnaryOperator<Item.Properties> itemProperties,
            boolean flammable,
            Consumer<DeferredBlock> setter
    ) {}

    private static SpikeEntry spike(String name, Function<BlockBehaviour.Properties, Block> factory, Supplier<BlockBehaviour.Properties> properties, Consumer<DeferredBlock> setter) {
        return new SpikeEntry(name, factory, properties, UnaryOperator.identity(), false, setter);
    }

    private static SpikeEntry wood(String name, Supplier<Block> planks, boolean flammable, Consumer<DeferredBlock> setter) {
        return new SpikeEntry(name, WoodenSpikes::new, () -> WoodenSpikes.createProperties(planks.get()), UnaryOperator.identity(), flammable, setter);
    }

    private static final List<SpikeEntry> SPIKES = List.of(
            spike("copper_spikes", CopperSpikes::new, CopperSpikes::createProperties, b -> copperSpikes = b),
            spike("diamond_spikes", DiamondSpikes::new, DiamondSpikes::createProperties, b -> diamondSpikes = b),
            spike("gold_spikes", GoldSpikes::new, GoldSpikes::createProperties, b -> goldSpikes = b),
            spike("iron_spikes", IronSpikes::new, IronSpikes::createProperties, b -> ironSpikes = b),
            new SpikeEntry("netherite_spikes", NetheriteSpikes::new, NetheriteSpikes::createProperties, Item.Properties::fireResistant, false, b -> netheriteSpikes = b),
            spike("slime_spikes", SlimeSpikes::new, SlimeSpikes::createProperties, b -> slimeSpikes = b),

            // stone variants
            spike("stone_spikes", StoneSpikes::new, () -> StoneSpikes.createProperties(Blocks.STONE), b -> stoneSpikes = b),
            spike("cobblestone_spikes", StoneSpikes::new, () -> StoneSpikes.createProperties(Blocks.COBBLESTONE), b -> cobblestoneSpikes = b),

            // wooden variants
            wood("oak_spikes", () -> Blocks.OAK_PLANKS, true, b -> oakSpikes = b),
            wood("dark_oak_spikes", () -> Blocks.DARK_OAK_PLANKS, true, b -> darkOakSpikes = b),
            wood("birch_spikes", () -> Blocks.BIRCH_PLANKS, true, b -> birchSpikes = b),
            wood("jungle_spikes", () -> Blocks.JUNGLE_PLANKS, true, b -> jungleSpikes = b),
            wood("acacia_spikes", () -> Blocks.ACACIA_PLANKS, true, b -> acaciaSpikes = b),
            wood("spruce_spikes", () -> Blocks.SPRUCE_PLANKS, true, b -> spruceSpikes = b),
            wood("warped_spikes", () -> Blocks.WARPED_PLANKS, false, b -> warpedSpikes = b),
            wood("crimson_spikes", () -> Blocks.CRIMSON_PLANKS, false, b -> crimsonSpikes = b),
            wood("cherry_spikes", () -> Blocks.CHERRY_PLANKS, true, b -> cherrySpikes = b),
            wood("mangrove_spikes", () -> Blocks.MANGROVE_PLANKS, true, b -> mangroveSpikes = b),
            wood("pale_oak_spikes", () -> Blocks.PALE_OAK_PLANKS, true, b -> paleOakSpikes = b)
    );

    private static final DeferredBlock[] registered = new DeferredBlock[SPIKES.size()];

    public static void initialize(BalmBlockRegistrar blocks) {
        for (int i = 0; i < SPIKES.size(); i++) {
            SpikeEntry entry = SPIKES.get(i);
            DeferredBlock block = blocks.register(entry.name, entry.factory, entry.properties)
                    .withDefaultItem(entry.itemProperties)
                    .asDeferredBlock();
            entry.setter.accept(block);
            registered[i] = block;
        }
    }

    // Each loader passes in its own way to make a block burn. Call it once the blocks are registered.
    public static void registerFlammability(FlammabilityRegistrar registrar) {
        for (int i = 0; i < SPIKES.size(); i++) {
            if (SPIKES.get(i).flammable) {
                registrar.setFlammable(registered[i].asBlock(), WOOD_IGNITE_ODDS, WOOD_BURN_ODDS);
            }
        }
    }
}
