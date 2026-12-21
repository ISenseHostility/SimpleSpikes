package tech.jarno.simple_spikes.item;

import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import static tech.jarno.simple_spikes.SimpleSpikes.id;

public class ModItems {
    private static final Map<SpikeType, DeferredObject<Item>> SPIKES = new EnumMap<>(SpikeType.class);

    public static void initialize(BalmItems items) {
        for (SpikeType type : SpikeType.values()) {
            SPIKES.put(type, items.registerItem(
                    id -> new BlockItem(ModBlocks.get(type), type.createItemProperties(new Item.Properties())),
                    type.getId()));
        }

        // The tab lists the spikes in the order of SpikeType, from wood up to netherite.
        items.registerCreativeModeTab(() -> new ItemStack(get(SpikeType.DIAMOND)), id("simple_spikes"));
        items.addToCreativeModeTab(id("simple_spikes"), () -> Arrays.stream(SpikeType.values())
                .map(ModItems::get)
                .toArray(ItemLike[]::new));
    }

    /** The registered item of a spike. Only call this once the items are registered. */
    public static Item get(SpikeType type) {
        return SPIKES.get(type).get();
    }
}
