package tech.jarno.simple_spikes.config;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.Range;
import net.blay09.mods.balm.platform.config.reflection.Synced;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.SpikeMaterial;

/**
 * The mod's settings, in {@code config/simple_spikes-common.toml}. Every value is synced: on a server, players see the
 * server's values in tooltips and the config screen, whatever their own file says.
 *
 * <p>Balm builds the file from the public fields. Each field of a nested class becomes a {@code [category]}, and each
 * field in it needs a name and a tooltip in the lang file.
 */
@Config(SimpleSpikes.MOD_ID)
public class SimpleSpikesConfig {

    private static final SimpleSpikesConfig DEFAULTS = new SimpleSpikesConfig();

    /** The active config, or the defaults if it hasn't loaded yet. */
    public static SimpleSpikesConfig get() {
        SimpleSpikesConfig config = Balm.config().getActiveConfig(SimpleSpikesConfig.class);
        return config != null ? config : DEFAULTS;
    }

    @Comment("How much each spike material hurts.")
    public Damage damage = new Damage();

    @Comment("Who spikes hurt.")
    public Targets targets = new Targets();

    @Comment("How mobs walk around spikes.")
    public Pathfinding pathfinding = new Pathfinding();

    public static class Damage {
        @Synced
        @Comment("Damage per hit from wooden and bamboo spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float wood = SpikeMaterial.WOOD.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from cobblestone, stone, deepslate and blackstone spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float stone = SpikeMaterial.STONE.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from new copper spikes. 2 is one heart. Aged ones hit softer, unless copperWeakensWithAge is off.")
        @Range(min = "0", max = "1000")
        public float copper = SpikeMaterial.COPPER.getDefaultDamage();

        @Synced
        @Comment("Whether copper spikes hit softer as they age: exposed ones deal five sixths of the copper damage, weathered ones two thirds and oxidized ones half. Waxing stops them aging.")
        public boolean copperWeakensWithAge = true;

        @Synced
        @Comment("Damage per hit from iron spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float iron = SpikeMaterial.IRON.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from gold spikes. 2 is one heart. They never kill, whatever this is set to.")
        @Range(min = "0", max = "1000")
        public float gold = SpikeMaterial.GOLD.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from amethyst spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float amethyst = SpikeMaterial.AMETHYST.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from prismarine spikes. 2 is one heart. Waterlogged ones deal twice this.")
        @Range(min = "0", max = "1000")
        public float prismarine = SpikeMaterial.PRISMARINE.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from obsidian spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float obsidian = SpikeMaterial.OBSIDIAN.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from diamond spikes. 2 is one heart. They never kill, whatever this is set to.")
        @Range(min = "0", max = "1000")
        public float diamond = SpikeMaterial.DIAMOND.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from netherite spikes. 2 is one heart. Armor doesn't reduce it.")
        @Range(min = "0", max = "1000")
        public float netherite = SpikeMaterial.NETHERITE.getDefaultDamage();

        @Synced
        @Comment("Damage per hit from slime spikes. 2 is one heart.")
        @Range(min = "0", max = "1000")
        public float slime = SpikeMaterial.SLIME.getDefaultDamage();

        @Synced
        @Comment("How many times the normal fall damage you take landing on spikes that point up. 2 doubles it, 1 adds nothing. Gold and diamond spikes never add any, and slime spikes still take fall damage away.")
        @Range(min = "1", max = "100")
        public float fallDamageMultiplier = 2.0F;

        @Synced
        @Comment("Whether mobs killed by spikes, or by landing on them, drop XP, their player-only loot and sometimes the equipment they wear, as if a player killed them. Gold and diamond spikes still never kill.")
        public boolean killsCountAsPlayerKills = false;

        public float of(SpikeMaterial material) {
            return switch (material) {
                case WOOD -> wood;
                case STONE -> stone;
                case COPPER -> copper;
                case IRON -> iron;
                case GOLD -> gold;
                case AMETHYST -> amethyst;
                case PRISMARINE -> prismarine;
                case OBSIDIAN -> obsidian;
                case DIAMOND -> diamond;
                case NETHERITE -> netherite;
                case SLIME -> slime;
            };
        }
    }

    public static class Targets {
        @Synced
        @Comment("Whether spikes hurt players.")
        public boolean hurtPlayers = true;

        @Synced
        @Comment("Whether sneaking keeps you from getting hurt, as it does on magma blocks.")
        public boolean sneakingProtects = false;

        @Synced
        @Comment("Whether spikes hurt tamed animals, such as wolves, cats, parrots and horses.")
        public boolean hurtPets = true;

        @Synced
        @Comment("Whether spikes hurt villagers, wandering traders and villager-like mobs from other mods, such as MineColonies citizens.")
        public boolean hurtVillagers = true;
    }

    public static class Pathfinding {
        @Synced
        @Comment("Whether pets and villagers walk around spikes instead of over them. Only applies to the ones spikes can hurt. Other mobs, hostile mobs included, are not affected. MineColonies citizens walk around spikes whatever this is set to.")
        public boolean petsAndVillagersAvoidSpikes = true;
    }
}
