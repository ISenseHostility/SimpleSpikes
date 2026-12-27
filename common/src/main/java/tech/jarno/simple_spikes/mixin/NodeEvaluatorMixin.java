package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeAvoidance;

/**
 * Lets pets and villagers see spikes while they work out a path. Walking mobs use {@link WalkNodeEvaluator}, and
 * parrots use {@link FlyNodeEvaluator}, which has its own copy of the method.
 */
@Mixin({WalkNodeEvaluator.class, FlyNodeEvaluator.class})
public abstract class NodeEvaluatorMixin extends NodeEvaluator {

    @Inject(method = "getPathType(Lnet/minecraft/world/level/pathfinder/PathfindingContext;III)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At("RETURN"), cancellable = true)
    private void simple_spikes$avoidSpikes(PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<PathType> cir) {
        // mob is only set while a path is being worked out.
        PathType type = cir.getReturnValue();
        PathType adjusted = SpikeAvoidance.adjust(this.mob, context.level(), x, y, z, type);
        if (adjusted != type) {
            cir.setReturnValue(adjusted);
        }
    }
}
