package tech.jarno.simple_spikes.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;
import tech.jarno.simple_spikes.damagesource.ModDamageTypes;

/**
 * What a spike is made of: how hard it hits and how it is mined. Every {@link SpikeType} of the same material behaves
 * the same; the types only differ in the block they copy their sounds, map color and strength from.
 */
public enum SpikeMaterial {
    WOOD(1.0F, ModDamageTypes.SPIKE, Flags.NONE, BlockTags.MINEABLE_WITH_AXE, null),
    STONE(2.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL, BlockTags.MINEABLE_WITH_PICKAXE, null),
    COPPER(3.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL),
    IRON(3.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL),
    GOLD(3.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL | Flags.NEVER_KILLS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL),
    AMETHYST(3.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL | Flags.CHIMES, BlockTags.MINEABLE_WITH_PICKAXE, null),
    PRISMARINE(2.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL | Flags.STRONGER_WATERLOGGED, BlockTags.MINEABLE_WITH_PICKAXE, null),
    OBSIDIAN(3.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL | Flags.BLAST_PROOF, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_DIAMOND_TOOL),
    DIAMOND(6.0F, ModDamageTypes.SPIKE, Flags.REQUIRES_TOOL | Flags.NEVER_KILLS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_IRON_TOOL),
    NETHERITE(10.0F, ModDamageTypes.SPIKE_IGNORE_ARMOR, Flags.REQUIRES_TOOL | Flags.FIRE_RESISTANT | Flags.BLAST_PROOF, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_DIAMOND_TOOL),
    SLIME(3.0F, ModDamageTypes.SPIKE_SLIME, Flags.BOUNCY, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL);

    private static final class Flags {
        static final int NONE = 0;
        static final int REQUIRES_TOOL = 1;
        static final int NEVER_KILLS = 1 << 1;
        static final int BOUNCY = 1 << 2;
        static final int FIRE_RESISTANT = 1 << 3;
        static final int BLAST_PROOF = 1 << 4;
        static final int STRONGER_WATERLOGGED = 1 << 5;
        static final int CHIMES = 1 << 6;
    }

    private final float defaultDamage;
    private final ResourceKey<DamageType> damageType;
    private final int flags;
    private final TagKey<Block> mineableWith;
    private final @Nullable TagKey<Block> neededToolTier;

    SpikeMaterial(float defaultDamage, ResourceKey<DamageType> damageType, int flags, TagKey<Block> mineableWith, @Nullable TagKey<Block> neededToolTier) {
        this.defaultDamage = defaultDamage;
        this.damageType = damageType;
        this.flags = flags;
        this.mineableWith = mineableWith;
        this.neededToolTier = neededToolTier;
    }

    /** Damage per hit, in half hearts, as the config sets it. On a client this is the server's value. */
    public float getDamage() {
        return SimpleSpikesConfig.get().damage.of(this);
    }

    /** Damage per hit, in half hearts, before the config changes it. */
    public float getDefaultDamage() {
        return defaultDamage;
    }

    public ResourceKey<DamageType> getDamageType() {
        return damageType;
    }

    /** Whether the spike drops nothing unless mined with the right tool. */
    public boolean requiresTool() {
        return (flags & Flags.REQUIRES_TOOL) != 0;
    }

    /** Whether the spike's damage goes through armor. */
    public boolean ignoresArmor() {
        return damageType == ModDamageTypes.SPIKE_IGNORE_ARMOR;
    }

    /** Whether the spike stops hurting at half a heart, so the player gets the last hit. */
    public boolean neverKills() {
        return (flags & Flags.NEVER_KILLS) != 0;
    }

    /** Whether the spike bounces entities like a slime block. */
    public boolean isBouncy() {
        return (flags & Flags.BOUNCY) != 0;
    }

    /** Whether the spike's item survives fire and lava. */
    public boolean isFireResistant() {
        return (flags & Flags.FIRE_RESISTANT) != 0;
    }

    /**
     * Whether no explosion short of a command can break the spike. It comes from the block it copies: obsidian and
     * netherite blocks are this tough too.
     */
    public boolean isBlastProof() {
        return (flags & Flags.BLAST_PROOF) != 0;
    }

    /** Whether the spike hits twice as hard when it is waterlogged. */
    public boolean isStrongerWaterlogged() {
        return (flags & Flags.STRONGER_WATERLOGGED) != 0;
    }

    /** The light the spike gives off, from 0 to 15. Amethyst spikes glow like an amethyst cluster. */
    public int getLightLevel() {
        return (flags & Flags.CHIMES) != 0 ? 5 : 0;
    }

    /** The sound the spike makes when it hurts something, on top of the hurt sound, or null for none. */
    public @Nullable SoundEvent getHitSound() {
        return (flags & Flags.CHIMES) != 0 ? SoundEvents.AMETHYST_BLOCK_CHIME : null;
    }

    /** The {@code mineable/...} block tag of the tool that mines this spike fastest. */
    public TagKey<Block> getMineableWith() {
        return mineableWith;
    }

    /** The {@code needs_..._tool} block tag, or null if any tier of the tool will do. */
    public @Nullable TagKey<Block> getNeededToolTier() {
        return neededToolTier;
    }
}
