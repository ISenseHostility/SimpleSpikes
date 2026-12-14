package tech.jarno.simple_spikes.client;

import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.minecraft.resources.Identifier;

import static tech.jarno.simple_spikes.SimpleSpikes.id;

public class SimpleSpikesClient implements BalmClientModule {
    @Override
    public Identifier getId() {
        return id("client");
    }
}
