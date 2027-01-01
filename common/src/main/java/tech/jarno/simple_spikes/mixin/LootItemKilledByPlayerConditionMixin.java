package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeKills;

/**
 * Lets mobs that spikes kill drop the loot they only drop for players, such as blaze rods, if the config says so.
 */
@Mixin(LootItemKilledByPlayerCondition.class)
public abstract class LootItemKilledByPlayerConditionMixin {

    @Inject(method = "test(Lnet/minecraft/world/level/storage/loot/LootContext;)Z", at = @At("RETURN"), cancellable = true)
    private void simple_spikes$countSpikeKills(LootContext context, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            DamageSource source = context.getOptionalParameter(LootContextParams.DAMAGE_SOURCE);
            if (source != null && SpikeKills.countsAsPlayerKill(source)) {
                cir.setReturnValue(true);
            }
        }
    }
}
