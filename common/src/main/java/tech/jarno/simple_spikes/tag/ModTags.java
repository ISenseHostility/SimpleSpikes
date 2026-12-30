package tech.jarno.simple_spikes.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;

public class ModTags {
    /** Every spike block, for other mods and datapacks. */
    public static final TagKey<Block> SPIKES = TagKey.create(Registries.BLOCK, SimpleSpikes.id("spikes"));
    /** Every spike item, for other mods, datapacks and recipes. */
    public static final TagKey<Item> SPIKE_ITEMS = TagKey.create(Registries.ITEM, SimpleSpikes.id("spikes"));
    /**
     * MineColonies' tag for blocks its citizens, visitors and mercenaries walk around. They have their own pathfinding, so
     * {@link tech.jarno.simple_spikes.block.SpikeAvoidance} can't reach them. Its raiders ignore the tag and still walk onto spikes.
     */
    public static final TagKey<Block> MINECOLONIES_DANGEROUS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("minecolonies", "dangerousblocks"));
}
