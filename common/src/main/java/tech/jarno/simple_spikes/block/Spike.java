package tech.jarno.simple_spikes.block;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

public interface Spike {
    // Entities stand on the base plate, sunk into the points.
    VoxelShape COLLISION_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 5.0D, 15.0D);
    // The outline covers the whole model, so the tips of the points can be targeted.
    VoxelShape OUTLINE_SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D);

    Type getType();

    default void hurt(Level level, Entity entity) {
        if (level.isClientSide() || !(entity instanceof LivingEntity victim)) {
            return;
        }

        float damage = getType().getDamage();
        if (!getType().isLethal()) {
            // Stop at half a heart. Armor shrinks the last hits, so stop once the mob is within 0.1 of it:
            // a hit that does next to nothing still flashes the mob red and plays the hurt sound.
            float headroom = victim.getHealth() - 1;
            if (headroom < 0.1F) {
                return;
            }
            damage = Math.min(damage, headroom);
        }

        Holder<DamageType> damageType = level.registryAccess()
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(getType().getDamageType());

        victim.hurtServer((ServerLevel) level, new DamageSource(damageType), damage);
    }

    enum Type {
        WOODEN(1, ModDamageTypes.SPIKE, true),
        STONE(2, ModDamageTypes.SPIKE, true),
        COPPER(3, ModDamageTypes.SPIKE, true),
        IRON(3, ModDamageTypes.SPIKE, true),
        GOLD(3, ModDamageTypes.SPIKE, false),
        DIAMOND(6, ModDamageTypes.SPIKE, false),
        NETHERITE(10, ModDamageTypes.SPIKE_IGNORE_ARMOR, true),
        SLIME(3, ModDamageTypes.SPIKE_SLIME, true);

        private final int damage;
        private final ResourceKey<DamageType> damageType;
        private final boolean lethal;

        Type(int damage, ResourceKey<DamageType> type, boolean lethal) {
            this.damage = damage;
            this.damageType = type;
            this.lethal = lethal;
        }

        public int getDamage() {
            return damage;
        }

        public ResourceKey<DamageType> getDamageType() {
            return damageType;
        }

        public boolean isLethal() {
            return lethal;
        }
    }
}
