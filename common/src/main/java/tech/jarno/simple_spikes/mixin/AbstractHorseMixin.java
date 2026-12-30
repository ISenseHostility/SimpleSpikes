package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeTargets;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

/**
 * Keeps riders that spikes don't hurt safe in a spike pit, on a horse or a llama. Those hurt their riders as much as the
 * fall hurt them, extra damage included. Such a rider takes the fall as if there were no spikes.
 */
@Mixin({AbstractHorse.class, Llama.class})
public abstract class AbstractHorseMixin extends LivingEntity {

    private AbstractHorseMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    // The horse has taken its damage, and its riders are next.
    @Inject(method = "causeFallDamage", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/AbstractHorse;isVehicle()Z"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/horse/Llama;isVehicle()Z")
    }, cancellable = true)
    private void simple_spikes$spareProtectedRiders(float fallDistance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!source.is(ModDamageTypes.SPIKE_FALL)) {
            return;
        }
        for (Entity rider : getIndirectPassengers()) {
            if (SpikeTargets.shouldHurt(rider)) {
                rider.hurt(source, calculateFallDamage(fallDistance, multiplier));
            } else {
                rider.hurt(damageSources().fall(), calculateFallDamage(fallDistance, 1.0F));
            }
        }
        playBlockFallSound();
        cir.setReturnValue(true);
    }
}
