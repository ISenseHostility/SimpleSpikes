package tech.jarno.simple_spikes.item;

import java.util.List;
import net.blay09.mods.balm.api.item.BalmItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import tech.jarno.simple_spikes.block.ModBlocks;

import static tech.jarno.simple_spikes.SimpleSpikes.id;

public class ModItems {
    public static Item copperSpikesItem;
    public static Item diamondSpikesItem;
    public static Item goldSpikesItem;
    public static Item ironSpikesItem;
    public static Item netheriteSpikesItem;
    public static Item slimeSpikesItem;
    public static Item stoneSpikesItem;
    public static Item oakSpikesItem;
    public static Item darkOakSpikesItem;
    public static Item birchSpikesItem;
    public static Item jungleSpikesItem;
    public static Item acaciaSpikesItem;
    public static Item spruceSpikesItem;
    public static Item warpedSpikesItem;
    public static Item crimsonSpikesItem;
    public static Item mangroveSpikesItem;
    public static Item cherrySpikesItem;
    public static Item cobblestoneSpikesItem;

    public static void initialize(BalmItems items) {
        items.registerItem((location) -> ModItems.copperSpikesItem = new BlockItem(ModBlocks.copperSpikes, new Item.Properties()), id("copper_spikes"));
        items.registerItem((location) -> ModItems.diamondSpikesItem = new BlockItem(ModBlocks.diamondSpikes, new Item.Properties()), id("diamond_spikes"));
        items.registerItem((location) -> ModItems.goldSpikesItem = new BlockItem(ModBlocks.goldSpikes, new Item.Properties()), id("gold_spikes"));
        items.registerItem((location) -> ModItems.ironSpikesItem = new BlockItem(ModBlocks.ironSpikes, new Item.Properties()), id("iron_spikes"));
        items.registerItem((location) -> ModItems.netheriteSpikesItem = new BlockItem(ModBlocks.netheriteSpikes, new Item.Properties().fireResistant()), id("netherite_spikes"));
        items.registerItem((location) -> ModItems.slimeSpikesItem = new BlockItem(ModBlocks.slimeSpikes, new Item.Properties()), id("slime_spikes"));
        items.registerItem((location) -> ModItems.stoneSpikesItem = new BlockItem(ModBlocks.stoneSpikes, new Item.Properties()), id("stone_spikes"));
        items.registerItem((location) -> ModItems.oakSpikesItem = new BlockItem(ModBlocks.oakSpikes, new Item.Properties()), id("oak_spikes"));
        items.registerItem((location) -> ModItems.darkOakSpikesItem = new BlockItem(ModBlocks.darkOakSpikes, new Item.Properties()), id("dark_oak_spikes"));
        items.registerItem((location) -> ModItems.birchSpikesItem = new BlockItem(ModBlocks.birchSpikes, new Item.Properties()), id("birch_spikes"));
        items.registerItem((location) -> ModItems.spruceSpikesItem = new BlockItem(ModBlocks.spruceSpikes, new Item.Properties()), id("spruce_spikes"));
        items.registerItem((location) -> ModItems.cherrySpikesItem = new BlockItem(ModBlocks.cherrySpikes, new Item.Properties()), id("cherry_spikes"));
        items.registerItem((location) -> ModItems.crimsonSpikesItem = new BlockItem(ModBlocks.crimsonSpikes, new Item.Properties()), id("crimson_spikes"));
        items.registerItem((location) -> ModItems.acaciaSpikesItem = new BlockItem(ModBlocks.acaciaSpikes, new Item.Properties()), id("acacia_spikes"));
        items.registerItem((location) -> ModItems.mangroveSpikesItem = new BlockItem(ModBlocks.mangroveSpikes, new Item.Properties()), id("mangrove_spikes"));
        items.registerItem((location) -> ModItems.jungleSpikesItem = new BlockItem(ModBlocks.jungleSpikes, new Item.Properties()), id("jungle_spikes"));
        items.registerItem((location) -> ModItems.warpedSpikesItem = new BlockItem(ModBlocks.warpedSpikes, new Item.Properties()), id("warped_spikes"));
        items.registerItem((location) -> ModItems.cobblestoneSpikesItem = new BlockItem(ModBlocks.cobblestoneSpikes, new Item.Properties()), id("cobblestone_spikes"));

        items.registerCreativeModeTab(() -> new ItemStack(ModItems.diamondSpikesItem), id("simple_spikes"));
        items.addToCreativeModeTab(id("simple_spikes"), () -> new Item[] {
                copperSpikesItem,
                    diamondSpikesItem,
                    goldSpikesItem,
                    ironSpikesItem,
                    netheriteSpikesItem,
                    slimeSpikesItem,
                    stoneSpikesItem,
                    oakSpikesItem,
                    darkOakSpikesItem,
                    birchSpikesItem,
                    jungleSpikesItem,
                    acaciaSpikesItem,
                    spruceSpikesItem,
                    warpedSpikesItem,
                    crimsonSpikesItem,
                    mangroveSpikesItem,
                    cherrySpikesItem,
                    cobblestoneSpikesItem
            }
        );
    }
}
