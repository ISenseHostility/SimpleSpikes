package tech.jarno.simple_spikes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The one block class behind every spike. What it does comes from its {@link SpikeType} and {@link SpikeMaterial}.
 */
public class SpikeBlock extends Block {
    // Entities stand on the base plate, sunk into the points.
    private static final VoxelShape COLLISION_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 5.0D, 15.0D);
    // The outline covers the whole model, so the tips of the points can be targeted.
    private static final VoxelShape OUTLINE_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D);

    private final SpikeType type;

    public SpikeBlock(SpikeType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    public SpikeType getType() {
        return type;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        hurt(level, entity);
        if (type.getMaterial().isBouncy()) {
            slowDown(entity);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        // Like a slime block: bouncy spikes take away fall damage.
        if (type.getMaterial().isBouncy() && !entity.isSuppressingBounce()) {
            entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
        } else {
            super.fallOn(level, state, pos, entity, fallDistance);
        }
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        // Like a slime block: bouncy spikes send whatever lands on them back up.
        if (type.getMaterial().isBouncy() && !entity.isSuppressingBounce()) {
            bounceUp(entity);
        } else {
            super.updateEntityAfterFallOn(level, entity);
        }
    }

    private static void bounceUp(Entity entity) {
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0.0) {
            double restitution = entity instanceof LivingEntity ? 1.0 : 0.8;
            entity.setDeltaMovement(movement.x, -movement.y * restitution, movement.z);
        }
    }

    // Like a slime block, walking over bouncy spikes slows you down unless you sneak.
    private static void slowDown(Entity entity) {
        double absDeltaY = Math.abs(entity.getDeltaMovement().y);
        if (absDeltaY < 0.1 && !entity.isSteppingCarefully()) {
            double scale = 0.4 + absDeltaY * 0.2;
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(scale, 1.0, scale));
        }
    }

    private void hurt(Level level, Entity entity) {
        if (level.isClientSide() || !(entity instanceof LivingEntity victim) || !SpikeTargets.shouldHurt(victim)) {
            return;
        }

        SpikeMaterial material = type.getMaterial();
        float damage = material.getDamage();
        if (material.neverKills()) {
            // Stop at half a heart. Armor shrinks the last hits, so stop once the mob is within 0.1 of it:
            // a hit that does next to nothing still flashes the mob red and plays the hurt sound.
            float headroom = victim.getHealth() - 1;
            if (headroom < 0.1F) {
                return;
            }
            damage = Math.min(damage, headroom);
        }

        Holder<DamageType> damageType = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(material.getDamageType());

        victim.hurt(new DamageSource(damageType), damage);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE_SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISION_SHAPE;
    }
}
