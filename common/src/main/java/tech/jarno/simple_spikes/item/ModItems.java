package tech.jarno.simple_spikes.item;

import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.minecraft.network.chat.Component;
import tech.jarno.simple_spikes.block.ModBlocks;

public class ModItems {

    // Spike items are registered together with their blocks in ModBlocks (see withDefaultItem()).
    public static void initialize(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register("simple_spikes", (id, builder) ->
                builder.title(Component.translatable(id.toLanguageKey("itemGroup")))
                        .icon(ModBlocks.diamondSpikes::createStack)
                        .displayItems((parameters, output) -> {
                            output.accept(ModBlocks.copperSpikes);
                            output.accept(ModBlocks.diamondSpikes);
                            output.accept(ModBlocks.goldSpikes);
                            output.accept(ModBlocks.ironSpikes);
                            output.accept(ModBlocks.netheriteSpikes);
                            output.accept(ModBlocks.slimeSpikes);
                            output.accept(ModBlocks.stoneSpikes);
                            output.accept(ModBlocks.oakSpikes);
                            output.accept(ModBlocks.darkOakSpikes);
                            output.accept(ModBlocks.birchSpikes);
                            output.accept(ModBlocks.jungleSpikes);
                            output.accept(ModBlocks.acaciaSpikes);
                            output.accept(ModBlocks.spruceSpikes);
                            output.accept(ModBlocks.warpedSpikes);
                            output.accept(ModBlocks.crimsonSpikes);
                            output.accept(ModBlocks.mangroveSpikes);
                            output.accept(ModBlocks.cherrySpikes);
                            output.accept(ModBlocks.paleOakSpikes);
                            output.accept(ModBlocks.cobblestoneSpikes);
                        })
        );
    }
}
