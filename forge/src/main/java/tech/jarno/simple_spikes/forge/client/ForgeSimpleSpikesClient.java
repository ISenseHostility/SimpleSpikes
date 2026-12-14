package tech.jarno.simple_spikes.forge.client;

import net.blay09.mods.balm.client.BalmClientRegistrars;
import tech.jarno.simple_spikes.client.SimpleSpikesClient;

public class ForgeSimpleSpikesClient {

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.registerModule(new SimpleSpikesClient());
    }

}
