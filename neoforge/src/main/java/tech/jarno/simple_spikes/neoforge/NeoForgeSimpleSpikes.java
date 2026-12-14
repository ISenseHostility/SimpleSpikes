package tech.jarno.simple_spikes.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import tech.jarno.simple_spikes.SimpleSpikes;

@Mod(SimpleSpikes.MOD_ID)
public class NeoForgeSimpleSpikes {

    public NeoForgeSimpleSpikes(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);

        Balm.initializeMod(SimpleSpikes.MOD_ID, context, new SimpleSpikes());
    }

}
