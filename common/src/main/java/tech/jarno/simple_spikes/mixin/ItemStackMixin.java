package tech.jarno.simple_spikes.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tech.jarno.simple_spikes.block.SpikeBlock;

/**
 * Lets honeycomb and axes work on copper spikes, as they do on copper blocks. This is where a player uses an item on a
 * block, sneaking or not.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void simple_spikes$useOnSpike(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        SpikeBlock.useItem((ItemStack) (Object) this, context).ifPresent(cir::setReturnValue);
    }
}
