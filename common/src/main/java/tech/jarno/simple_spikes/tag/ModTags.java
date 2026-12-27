package tech.jarno.simple_spikes.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;

public class ModTags {
    /** Every spike block, for other mods and datapacks. */
    public static final TagKey<Block> SPIKES = TagKey.create(Registries.BLOCK, SimpleSpikes.id("spikes"));
    /** Every spike item, for other mods, datapacks and recipes. */
    public static final TagKey<Item> SPIKE_ITEMS = TagKey.create(Registries.ITEM, SimpleSpikes.id("spikes"));
}
