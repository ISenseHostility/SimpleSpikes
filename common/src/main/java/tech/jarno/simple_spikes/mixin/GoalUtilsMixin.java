package tech.jarno.simple_spikes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeAvoidance;

/**
 * Keeps pets and villagers from picking a spot on or beside spikes to wander to. In this version the path type of a
 * single position is worked out without the mob, so the mob's check here is where to step in.
 */
@Mixin(GoalUtils.class)
public abstract class GoalUtilsMixin {

    @Inject(method = "hasMalus(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/core/BlockPos;)Z", at = @At("RETURN"), cancellable = true)
    private static void simple_spikes$avoidSpikes(PathfinderMob mob, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !SpikeAvoidance.avoidsSpikes(mob)) {
            return;
        }
        BlockPathTypes type = WalkNodeEvaluator.getBlockPathTypeStatic(mob.level(), pos.mutable());
        BlockPathTypes adjusted = SpikeAvoidance.adjust(mob, mob.level(), pos.getX(), pos.getY(), pos.getZ(), type);
        if (adjusted != type && mob.getPathfindingMalus(adjusted) != 0.0F) {
            cir.setReturnValue(true);
        }
    }
}
