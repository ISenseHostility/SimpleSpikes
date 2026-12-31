package tech.jarno.simple_spikes.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import tech.jarno.simple_spikes.SimpleSpikes;

public class ModTags {
    /** Every spike block, for other mods and datapacks. */
    public static final TagKey<Block> SPIKES = TagKey.create(Registries.BLOCK, SimpleSpikes.id("spikes"));
    /** Every spike item, for other mods, datapacks and recipes. */
    public static final TagKey<Item> SPIKE_ITEMS = TagKey.create(Registries.ITEM, SimpleSpikes.id("spikes"));
    /** Mobs spikes never hurt. Empty by default: it is there for datapacks, modpacks and other mods to fill. */
    public static final TagKey<EntityType<?>> IMMUNE_TO_SPIKES = TagKey.create(Registries.ENTITY_TYPE, SimpleSpikes.id("immune_to_spikes"));
    /**
     * Mobs that walk around spikes, as pets and villagers do, whatever {@code petsAndVillagersAvoidSpikes} is set to. Empty
     * by default, like {@link #IMMUNE_TO_SPIKES}.
     */
    public static final TagKey<EntityType<?>> AVOIDS_SPIKES = TagKey.create(Registries.ENTITY_TYPE, SimpleSpikes.id("avoids_spikes"));
}
