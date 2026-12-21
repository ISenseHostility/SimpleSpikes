package tech.jarno.simple_spikes.item;

import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.minecraft.network.chat.Component;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

public class ModItems {

    // Spike items are registered together with their blocks in ModBlocks (see withDefaultItem()).
    public static void initialize(BalmCreativeModeTabRegistrar creativeModeTabs) {
        creativeModeTabs.register("simple_spikes", (id, builder) ->
                builder.title(Component.translatable(id.toLanguageKey("itemGroup")))
                        .icon(() -> ModBlocks.get(SpikeType.DIAMOND).createStack())
                        .displayItems((parameters, output) -> {
                            // Same list and order as registration, so no spike can be left out.
                            for (SpikeType type : SpikeType.values()) {
                                output.accept(ModBlocks.get(type));
                            }
                        })
        );
    }
}
