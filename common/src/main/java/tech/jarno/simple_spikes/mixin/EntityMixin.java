package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeTargets;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

/**
 * Keeps riders that spikes don't hurt safe in a spike pit. A mob that falls hands its fall on to whoever rides it,
 * extra damage included. Such a rider takes the fall as if there were no spikes. Horses and llamas do this their own
 * way, see {@link AbstractHorseMixin}.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    // Right before the fall is handed on.
    @Inject(method = "causeFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isVehicle()Z"), cancellable = true)
    private void simple_spikes$spareProtectedRiders(float fallDistance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!source.is(ModDamageTypes.SPIKE_FALL)) {
            return;
        }
        Entity self = (Entity) (Object) this;
        for (Entity passenger : self.getPassengers()) {
            if (SpikeTargets.shouldHurt(passenger)) {
                passenger.causeFallDamage(fallDistance, multiplier, source);
            } else {
                passenger.causeFallDamage(fallDistance, 1.0F, self.damageSources().fall());
            }
        }
        cir.setReturnValue(false);
    }
}
