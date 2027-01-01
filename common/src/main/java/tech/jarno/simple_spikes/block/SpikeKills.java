package tech.jarno.simple_spikes.block;

import net.minecraft.world.damagesource.DamageSource;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

/**
 * Lets mobs that spikes kill drop what they drop when a player kills them, if the config says so. Minecraft asks in two
 * places whether a player did it, so there are two mixins: {@code LivingEntityMixin} for the XP and worn equipment, and
 * {@code LootItemKilledByPlayerConditionMixin} for loot such as blaze rods.
 */
public final class SpikeKills {

    private SpikeKills() {
    }

    /** Whether a death from this damage drops what a player kill does. */
    public static boolean countsAsPlayerKill(DamageSource source) {
        return SimpleSpikesConfig.get().damage.killsCountAsPlayerKills && ModDamageTypes.isSpike(source);
    }
}
