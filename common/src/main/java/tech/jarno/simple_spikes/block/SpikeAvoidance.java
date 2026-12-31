package tech.jarno.simple_spikes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.tag.ModTags;

/**
 * Makes pets and villagers walk around spikes, if the config says so, and the mobs in the
 * {@link ModTags#AVOIDS_SPIKES} tag. To them a spike is like a sweet berry bush:
 * {@link BlockPathTypes#DAMAGE_OTHER} on it, so they never path onto it, and {@link BlockPathTypes#DANGER_OTHER}
 * beside it, so they keep clear of it when there's room.
 *
 * <p>Other mobs, hostile ones included, path exactly as before. That's why this works per mob, from the mixins in
 * {@code tech.jarno.simple_spikes.mixin}, rather than through the {@code pathfinding} block tags, which apply to every mob.
 */
public final class SpikeAvoidance {

    private SpikeAvoidance() {
    }

    /** Whether this mob paths around spikes. The mob is null when no path is being worked out. */
    public static boolean avoidsSpikes(Mob mob) {
        if (mob == null) {
            return false;
        }
        // The type checks go first: they are cheap, and this runs for every block a mob's pathfinding looks at.
        boolean petOrVillager = SpikeTargets.isPet(mob) || SpikeTargets.isVillager(mob);
        if (!(petOrVillager && SimpleSpikesConfig.get().pathfinding.petsAndVillagersAvoidSpikes) && !mob.getType().is(ModTags.AVOIDS_SPIKES)) {
            return false;
        }
        // Spikes that can't hurt a mob are nothing to walk around.
        return SpikeTargets.canHurt(mob);
    }

    /**
     * Changes the path type Minecraft worked out for a block position, if the mob avoids spikes.
     *
     * @param type the path type Minecraft gave the position
     */
    public static BlockPathTypes adjust(Mob mob, BlockGetter level, int x, int y, int z, BlockPathTypes type) {
        if (!avoidsSpikes(mob)) {
            return type;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y, z);
        if (isHarmfulSpike(level, pos)) {
            return BlockPathTypes.DAMAGE_OTHER;
        }

        // Only firm ground gets the margin, as with cactus and berry bushes. A spike at the same height, or one
        // sunk into the floor, counts.
        if (type == BlockPathTypes.WALKABLE) {
            for (int dy = -1; dy <= 0; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if ((dx != 0 || dz != 0) && isHarmfulSpike(level, pos.set(x + dx, y + dy, z + dz))) {
                            return BlockPathTypes.DANGER_OTHER;
                        }
                    }
                }
            }
        }
        return type;
    }

    // Spikes the config sets to no damage are nothing to walk around.
    private static boolean isHarmfulSpike(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof SpikeBlock spike && spike.getDamage(state) > 0;
    }
}
