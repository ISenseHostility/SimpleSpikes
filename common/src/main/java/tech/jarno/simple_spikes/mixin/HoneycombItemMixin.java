package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeBlock;

import java.util.Optional;

/**
 * Lets dispensers wax copper spikes with honeycomb, as they do copper blocks: they ask this method what to change a
 * block into.
 */
@Mixin(HoneycombItem.class)
public abstract class HoneycombItemMixin {

    @Inject(method = "getWaxed", at = @At("HEAD"), cancellable = true)
    private static void simple_spikes$waxSpike(BlockState state, CallbackInfoReturnable<Optional<BlockState>> cir) {
        Optional<BlockState> waxed = SpikeBlock.getWaxedState(state);
        if (waxed.isPresent()) {
            cir.setReturnValue(waxed);
        }
    }
}
