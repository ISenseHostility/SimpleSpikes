package tech.jarno.simple_spikes.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;

@Mod(SimpleSpikes.MOD_ID)
public class NeoForgeSimpleSpikes {

    public NeoForgeSimpleSpikes(IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modEventBus);

        Balm.initializeMod(SimpleSpikes.MOD_ID, context, new SimpleSpikes());

        modEventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() ->
                ModBlocks.registerFlammability(((FireBlock) Blocks.FIRE)::setFlammable)));
    }

}
