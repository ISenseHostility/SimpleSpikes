package tech.jarno.simple_spikes.block;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.config.SimpleSpikesConfig;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Every spike block in the mod. Registration, the creative tab and the generated data (models, loot tables, recipes,
 * tags and names) are all built from this list, so a new spike only needs a line here, its textures and a recipe.
 * <p>
 * The order is progression order (wood, stone, metals, gems, netherite, slime), which is also the creative tab order.
 * Copper spikes age like copper blocks, so there are eight: four ages, each also waxed.
 */
public enum SpikeType {
    OAK(SpikeMaterial.WOOD, () -> Blocks.OAK_PLANKS),
    SPRUCE(SpikeMaterial.WOOD, () -> Blocks.SPRUCE_PLANKS),
    BIRCH(SpikeMaterial.WOOD, () -> Blocks.BIRCH_PLANKS),
    JUNGLE(SpikeMaterial.WOOD, () -> Blocks.JUNGLE_PLANKS),
    ACACIA(SpikeMaterial.WOOD, () -> Blocks.ACACIA_PLANKS),
    DARK_OAK(SpikeMaterial.WOOD, () -> Blocks.DARK_OAK_PLANKS),
    PALE_OAK(SpikeMaterial.WOOD, () -> Blocks.PALE_OAK_PLANKS),
    MANGROVE(SpikeMaterial.WOOD, () -> Blocks.MANGROVE_PLANKS),
    CHERRY(SpikeMaterial.WOOD, () -> Blocks.CHERRY_PLANKS),
    BAMBOO(SpikeMaterial.WOOD, () -> Blocks.BAMBOO_PLANKS),
    CRIMSON(SpikeMaterial.WOOD, () -> Blocks.CRIMSON_PLANKS),
    WARPED(SpikeMaterial.WOOD, () -> Blocks.WARPED_PLANKS),
    COBBLESTONE(SpikeMaterial.STONE, () -> Blocks.COBBLESTONE),
    STONE(SpikeMaterial.STONE, () -> Blocks.STONE),
    DEEPSLATE(SpikeMaterial.STONE, () -> Blocks.COBBLED_DEEPSLATE),
    BLACKSTONE(SpikeMaterial.STONE, () -> Blocks.BLACKSTONE),
    COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.weathering().unaffected()),
    EXPOSED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.weathering().exposed()),
    WEATHERED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.weathering().weathered()),
    OXIDIZED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.weathering().oxidized()),
    WAXED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.waxed().unaffected()),
    WAXED_EXPOSED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.waxed().exposed()),
    WAXED_WEATHERED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.waxed().weathered()),
    WAXED_OXIDIZED_COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK.waxed().oxidized()),
    IRON(SpikeMaterial.IRON, () -> Blocks.IRON_BLOCK),
    GOLD(SpikeMaterial.GOLD, () -> Blocks.GOLD_BLOCK),
    AMETHYST(SpikeMaterial.AMETHYST, () -> Blocks.AMETHYST_BLOCK),
    PRISMARINE(SpikeMaterial.PRISMARINE, () -> Blocks.PRISMARINE),
    OBSIDIAN(SpikeMaterial.OBSIDIAN, () -> Blocks.OBSIDIAN),
    DIAMOND(SpikeMaterial.DIAMOND, () -> Blocks.DIAMOND_BLOCK),
    NETHERITE(SpikeMaterial.NETHERITE, () -> Blocks.NETHERITE_BLOCK),
    SLIME(SpikeMaterial.SLIME, () -> Blocks.SLIME_BLOCK);

    // Copper spikes from new to oxidized. Each age has a waxed twin at the same place in the second list.
    private static final List<SpikeType> COPPER_AGES = List.of(COPPER, EXPOSED_COPPER, WEATHERED_COPPER, OXIDIZED_COPPER);
    private static final List<SpikeType> WAXED_COPPER_AGES = List.of(WAXED_COPPER, WAXED_EXPOSED_COPPER, WAXED_WEATHERED_COPPER, WAXED_OXIDIZED_COPPER);

    private final SpikeMaterial material;
    private final Supplier<Block> baseBlock;
    private final String name;

    SpikeType(SpikeMaterial material, Supplier<Block> baseBlock) {
        this.material = material;
        this.baseBlock = baseBlock;
        this.name = name().toLowerCase(Locale.ROOT) + "_spikes";
    }

    /** The registry path, such as {@code oak_spikes}. */
    public String getName() {
        return name;
    }

    public Identifier getId() {
        return SimpleSpikes.id(name);
    }

    public SpikeMaterial getMaterial() {
        return material;
    }

    /** The vanilla block this spike copies its sounds, map color, strength and burning from. */
    public Block getBaseBlock() {
        return baseBlock.get();
    }

    public BlockBehaviour.Properties createProperties() {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(getBaseBlock());
        if (material.requiresTool()) {
            properties.requiresCorrectToolForDrops();
        }
        int light = material.getLightLevel();
        if (light > 0) {
            properties.lightLevel(state -> light);
        }
        return properties;
    }

    /**
     * Damage per hit, in half hearts, as the config sets it. Aged copper hits softer, a sixth of the new copper damage
     * less for each age, unless the config turns that off.
     */
    public float getDamage() {
        float damage = material.getDamage();
        if (SimpleSpikesConfig.get().damage.copperWeakensWithAge) {
            damage *= 1.0F - getCopperAge() / 6.0F;
        }
        return damage;
    }

    /** How far a copper spike has aged, from 0 (new) to 3 (oxidized), waxed or not. 0 for every other spike. */
    public int getCopperAge() {
        int age = COPPER_AGES.indexOf(this);
        return age >= 0 ? age : Math.max(0, WAXED_COPPER_AGES.indexOf(this));
    }

    /** Whether this is an unwaxed copper spike, which ages over time like a copper block. */
    public boolean isWeathering() {
        return COPPER_AGES.contains(this);
    }

    public boolean isWaxed() {
        return WAXED_COPPER_AGES.contains(this);
    }

    /** The copper spike this one ages into, if it isn't oxidized or waxed yet. */
    public Optional<SpikeType> getNextAge() {
        int age = COPPER_AGES.indexOf(this);
        return age >= 0 && age + 1 < COPPER_AGES.size() ? Optional.of(COPPER_AGES.get(age + 1)) : Optional.empty();
    }

    /** The copper spike an axe scrapes this one back to: one age younger. */
    public Optional<SpikeType> getPreviousAge() {
        int age = COPPER_AGES.indexOf(this);
        return age > 0 ? Optional.of(COPPER_AGES.get(age - 1)) : Optional.empty();
    }

    /** The copper spike lightning cleans this one back to when it strikes it: the new one, unless this one is waxed. */
    public Optional<SpikeType> getFirstAge() {
        return isWeathering() ? Optional.of(COPPER) : Optional.empty();
    }

    /** The waxed copper spike honeycomb turns this one into. */
    public Optional<SpikeType> getWaxed() {
        int age = COPPER_AGES.indexOf(this);
        return age >= 0 ? Optional.of(WAXED_COPPER_AGES.get(age)) : Optional.empty();
    }

    /** The copper spike an axe takes the wax off this one to. */
    public Optional<SpikeType> getUnwaxed() {
        int age = WAXED_COPPER_AGES.indexOf(this);
        return age >= 0 ? Optional.of(COPPER_AGES.get(age)) : Optional.empty();
    }

    /** The spike whose textures this one uses. Waxed copper looks the same as unwaxed, as in vanilla. */
    public SpikeType getTextureSource() {
        return getUnwaxed().orElse(this);
    }

    public Item.Properties createItemProperties(Item.Properties properties) {
        if (isFlammable()) {
            // Crafting makes 1 spike out of 1 plank, so it burns as long as one.
            properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        }
        return material.isFireResistant() ? properties.fireResistant() : properties;
    }

    /** Whether a stonecutter can cut this spike out of its base block. */
    public boolean isStonecuttable() {
        return material == SpikeMaterial.STONE || material == SpikeMaterial.PRISMARINE;
    }

    /** Whether fire spreads to this spike and burns it away, and furnaces take it as fuel, like the planks it is made of. */
    public boolean isFlammable() {
        // Like their planks, nether wood spikes don't burn.
        return material == SpikeMaterial.WOOD && this != CRIMSON && this != WARPED;
    }
}
