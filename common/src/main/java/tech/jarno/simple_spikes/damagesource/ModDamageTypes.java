package tech.jarno.simple_spikes.damagesource;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

import java.util.List;

import static tech.jarno.simple_spikes.SimpleSpikes.id;

public class ModDamageTypes {
    public static final ResourceKey<DamageType> SPIKE = ResourceKey.create(Registries.DAMAGE_TYPE, id("simple_spike"));
    public static final ResourceKey<DamageType> SPIKE_IGNORE_ARMOR = ResourceKey.create(Registries.DAMAGE_TYPE, id("simple_spike_ignore_armor"));
    public static final ResourceKey<DamageType> SPIKE_SLIME = ResourceKey.create(Registries.DAMAGE_TYPE, id("simple_spike_slime"));
    // Falling onto spikes. Tagged like a fall, as pointed dripstone's stalagmite is, so Feather Falling protects from it.
    public static final ResourceKey<DamageType> SPIKE_FALL = ResourceKey.create(Registries.DAMAGE_TYPE, id("simple_spike_fall"));

    /** Every damage type above. */
    public static final List<ResourceKey<DamageType>> ALL = List.of(SPIKE, SPIKE_IGNORE_ARMOR, SPIKE_SLIME, SPIKE_FALL);

    /** Whether this is damage from a spike, a fall onto one included. */
    public static boolean isSpike(DamageSource source) {
        return ALL.stream().anyMatch(source::is);
    }
}