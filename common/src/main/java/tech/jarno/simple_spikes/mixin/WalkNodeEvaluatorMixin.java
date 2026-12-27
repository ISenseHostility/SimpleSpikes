package tech.jarno.simple_spikes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeAvoidance;

/**
 * Lets pets and villagers see spikes outside of pathfinding: when a pet teleports to its owner, and when a mob picks a
 * spot to wander to. Both ask this method about a single position.
 */
@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    @Inject(method = "getPathTypeStatic(Lnet/minecraft/world/entity/Mob;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At("RETURN"), cancellable = true)
    private static void simple_spikes$avoidSpikes(Mob mob, BlockPos pos, CallbackInfoReturnable<PathType> cir) {
        PathType type = cir.getReturnValue();
        PathType adjusted = SpikeAvoidance.adjust(mob, mob.level(), pos.getX(), pos.getY(), pos.getZ(), type);
        if (adjusted != type) {
            cir.setReturnValue(adjusted);
        }
    }
}
