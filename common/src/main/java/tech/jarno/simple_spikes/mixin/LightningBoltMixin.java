package tech.jarno.simple_spikes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeBlock;

import java.util.Optional;

/**
 * Lets lightning clean copper spikes, as it does copper blocks. Vanilla already picks them, as they are weathering
 * copper, but it only knows the younger versions of its own blocks.
 */
@Mixin(LightningBolt.class)
public abstract class LightningBoltMixin {

    // The block the lightning strikes becomes like new.
    @ModifyArg(method = "clearCopperOnLightningStrike", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"), index = 1)
    private static BlockState simple_spikes$cleanStruckSpike(BlockState state) {
        return SpikeBlock.getStruckState(state);
    }

    // Some copper around it loses one age each. This method picks one, changes it if it is vanilla's and returns where.
    @Inject(method = "randomStepCleaningCopper", at = @At("RETURN"))
    private static void simple_spikes$cleanNearbySpike(Level level, BlockPos from, CallbackInfoReturnable<Optional<BlockPos>> cir) {
        cir.getReturnValue().ifPresent(pos -> {
            BlockState state = level.getBlockState(pos);
            BlockState cleaned = SpikeBlock.getStruckNearbyState(state);
            if (cleaned != state) {
                level.setBlockAndUpdate(pos, cleaned);
            }
        });
    }
}
