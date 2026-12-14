package tech.jarno.simple_spikes;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.BalmConfig;
import net.blay09.mods.balm.platform.module.BalmModule;
import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.blay09.mods.balm.world.level.block.BalmBlockRegistrar;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.item.ModItems;

import java.util.Objects;

public class SimpleSpikes implements BalmModule {

    public static final Logger logger = LoggerFactory.getLogger(SimpleSpikes.class);

    public static final String MOD_ID = "simple_spikes";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static SimpleSpikesConfig config() {
        return Objects.requireNonNull(Balm.config().getActiveConfig(SimpleSpikesConfig.class));
    }

    @Override
    public void registerConfig(BalmConfig config) {
        config.registerConfig(SimpleSpikesConfig.class);
    }

    @Override
    public void registerBlocks(BalmBlockRegistrar blocks) {
        ModBlocks.initialize(blocks);
    }

    @Override
    public void registerCreativeModeTabs(BalmCreativeModeTabRegistrar creativeModeTabs) {
        ModItems.initialize(creativeModeTabs);
    }

    @Override
    public Identifier getId() {
        return id("common");
    }
}
