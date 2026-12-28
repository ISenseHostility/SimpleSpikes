package tech.jarno.simple_spikes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.TransformBlockDispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeBlock;

/**
 * Lets dispensers wax copper spikes with honeycomb, as they do copper blocks.
 */
@Mixin(TransformBlockDispenseBehavior.class)
public abstract class TransformBlockDispenseBehaviorMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private void simple_spikes$waxSpike(BlockSource source, ItemStack dispensed, CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir) {
        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        if (dispensed.is(Items.HONEYCOMB) && SpikeBlock.wax(source.level(), pos, source.level().getBlockState(pos), null)) {
            dispensed.shrink(1);
            cir.setReturnValue(DispenseBehavior.DispenseResult.success(dispensed));
        }
    }
}
