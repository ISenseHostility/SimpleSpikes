package tech.jarno.simple_spikes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class DiamondSpikes extends AbstractSpike {

    public DiamondSpikes() {
        super(Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)
                .requiresCorrectToolForDrops()
        );
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity instanceof LivingEntity stepper && !level.isClientSide()) {
            Holder<DamageType> spikeDamageType = level.registryAccess()
                    .registryOrThrow(Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(getType().getDamageType());

            stepper.hurt(new DamageSource(spikeDamageType), Mth.clamp(getType().getDamage(), 0, stepper.getHealth() - 1));
        }
    }

    @Override
    public Type getType() {
        return Type.DIAMOND;
    }
}