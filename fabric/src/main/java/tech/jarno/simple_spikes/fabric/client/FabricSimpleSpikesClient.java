package tech.jarno.simple_spikes.fabric.client;

import net.blay09.mods.balm.client.BalmClient;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ClientModInitializer;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.client.SimpleSpikesClient;

public class FabricSimpleSpikesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BalmClient.initializeMod(SimpleSpikes.MOD_ID, FabricLoadContext.INSTANCE, new SimpleSpikesClient());
    }
}
