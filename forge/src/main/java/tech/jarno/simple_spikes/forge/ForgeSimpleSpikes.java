package tech.jarno.simple_spikes.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.forge.client.ForgeSimpleSpikesClient;

import java.lang.reflect.Method;

@Mod(SimpleSpikes.MOD_ID)
public class ForgeSimpleSpikes {

    public ForgeSimpleSpikes(FMLJavaModLoadingContext context) {
        final var loadContext = new ForgeLoadContext(context.getModEventBus());

        Balm.initializeMod(SimpleSpikes.MOD_ID, loadContext, new SimpleSpikes());

        context.getModEventBus().addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ForgeSimpleSpikes::registerFlammability));

        if (FMLEnvironment.dist.isClient()) {
            BalmClient.initializeMod(SimpleSpikes.MOD_ID, loadContext, ForgeSimpleSpikesClient::initialize);
        }
    }

    // Forge keeps FireBlock.setFlammable private, so wooden spikes reach it by reflection.
    // Forge 1.20.1 runs on SRG names: m_53444_ is setFlammable.
    private static void registerFlammability() {
        Method setFlammable = ObfuscationReflectionHelper.findMethod(FireBlock.class, "m_53444_", Block.class, int.class, int.class);
        ModBlocks.registerFlammability((block, igniteOdds, burnOdds) -> {
            try {
                setFlammable.invoke(Blocks.FIRE, block, igniteOdds, burnOdds);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not make " + block + " flammable", e);
            }
        });
    }

}
