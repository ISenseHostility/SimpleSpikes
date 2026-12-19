package tech.jarno.simple_spikes.block;

import net.blay09.mods.balm.api.block.BalmBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static tech.jarno.simple_spikes.SimpleSpikes.id;

public class ModBlocks {
    public static Block copperSpikes;
    public static Block diamondSpikes;
    public static Block goldSpikes;
    public static Block ironSpikes;
    public static Block netheriteSpikes;
    public static Block slimeSpikes;
    public static Block stoneSpikes;
    public static Block cobblestoneSpikes;
    public static Block oakSpikes;
    public static Block darkOakSpikes;
    public static Block birchSpikes;
    public static Block jungleSpikes;
    public static Block acaciaSpikes;
    public static Block spruceSpikes;
    public static Block warpedSpikes;
    public static Block crimsonSpikes;
    public static Block mangroveSpikes;
    public static Block cherrySpikes;

    // Same odds as vanilla planks.
    private static final int WOOD_IGNITE_ODDS = 5;
    private static final int WOOD_BURN_ODDS = 20;

    @FunctionalInterface
    public interface FlammabilityRegistrar {
        void setFlammable(Block block, int igniteOdds, int burnOdds);
    }

    private record SpikeEntry(
            String name,
            Supplier<Block> factory,
            boolean flammable,
            Consumer<Block> setter
    ) {}

    private static SpikeEntry spike(String name, Supplier<Block> factory, Consumer<Block> setter) {
        return new SpikeEntry(name, factory, false, setter);
    }

    private static SpikeEntry wood(String name, Supplier<Block> planks, boolean flammable, Consumer<Block> setter) {
        return new SpikeEntry(name, () -> new WoodenSpikes(planks.get()), flammable, setter);
    }

    private static final List<SpikeEntry> SPIKES = List.of(
            spike("copper_spikes", CopperSpikes::new, b -> copperSpikes = b),
            spike("diamond_spikes", DiamondSpikes::new, b -> diamondSpikes = b),
            spike("gold_spikes", GoldSpikes::new, b -> goldSpikes = b),
            spike("iron_spikes", IronSpikes::new, b -> ironSpikes = b),
            spike("netherite_spikes", NetheriteSpikes::new, b -> netheriteSpikes = b),
            spike("slime_spikes", SlimeSpikes::new, b -> slimeSpikes = b),

            // stone variants
            spike("stone_spikes", () -> new StoneSpikes(Blocks.STONE), b -> stoneSpikes = b),
            spike("cobblestone_spikes", () -> new StoneSpikes(Blocks.COBBLESTONE), b -> cobblestoneSpikes = b),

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
            wood("mangrove_spikes", () -> Blocks.MANGROVE_PLANKS, true, b -> mangroveSpikes = b)
    );

    private static final Block[] registered = new Block[SPIKES.size()];

    public static void initialize(BalmBlocks blocks) {
        for (int i = 0; i < SPIKES.size(); i++) {
            SpikeEntry entry = SPIKES.get(i);
            int index = i;
            blocks.registerBlock(
                    () -> {
                        Block b = entry.factory.get();
                        entry.setter.accept(b);
                        registered[index] = b;
                        return b;
                    },
                    id(entry.name)
            );
        }
    }

    // Each loader passes in its own way to make a block burn. Call it once the blocks are registered.
    public static void registerFlammability(FlammabilityRegistrar registrar) {
        for (int i = 0; i < SPIKES.size(); i++) {
            if (SPIKES.get(i).flammable) {
                registrar.setFlammable(registered[i], WOOD_IGNITE_ODDS, WOOD_BURN_ODDS);
            }
        }
    }
}
