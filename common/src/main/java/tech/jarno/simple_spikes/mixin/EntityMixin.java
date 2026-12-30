package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.simple_spikes.block.SpikeTargets;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

/**
 * Keeps riders that spikes don't hurt safe in a spike pit. A mob that falls hands its fall on to whoever rides it,
 * extra damage included. Such a rider takes the fall as if there were no spikes.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "propagateFallToPassengers", at = @At("HEAD"), cancellable = true)
    private void simple_spikes$spareProtectedRiders(double fallDistance, float damageModifier, DamageSource damageSource, CallbackInfo ci) {
        if (!damageSource.is(ModDamageTypes.SPIKE_FALL)) {
            return;
        }
        Entity self = (Entity) (Object) this;
        for (Entity passenger : self.getPassengers()) {
            if (SpikeTargets.shouldHurt(passenger)) {
                passenger.causeFallDamage(fallDistance, damageModifier, damageSource);
            } else {
                passenger.causeFallDamage(fallDistance, 1.0F, self.damageSources().fall());
            }
        }
        ci.cancel();
    }
}
