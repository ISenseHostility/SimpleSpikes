package tech.jarno.simple_spikes.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.simple_spikes.block.SpikeKills;

/**
 * Lets mobs that spikes kill drop XP and the equipment they wear, if the config says so. Minecraft only drops those if a
 * player hurt the mob shortly before it died, which this field counts down from.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected int lastHurtByPlayerMemoryTime;

    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"))
    private void simple_spikes$dropLikeAPlayerKill(ServerLevel level, DamageSource source, CallbackInfo ci) {
        if (this.lastHurtByPlayerMemoryTime <= 0 && SpikeKills.countsAsPlayerKill(source)) {
            this.lastHurtByPlayerMemoryTime = 1;
        }
    }
}
