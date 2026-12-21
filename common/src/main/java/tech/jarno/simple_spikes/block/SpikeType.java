package tech.jarno.simple_spikes.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import tech.jarno.simple_spikes.SimpleSpikes;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Every spike block in the mod. Registration, the creative tab and the generated data (models, loot tables, recipes,
 * tags and names) are all built from this list, so a new spike only needs a line here, its textures and a recipe.
 * Pale Oak Spikes are missing on purpose: Pale Oak was added in Minecraft 1.21.4.
 * <p>
 * The order is progression order (wood, stone, metals, netherite, slime), which is also the creative tab order.
 */
public enum SpikeType {
    OAK(SpikeMaterial.WOOD, () -> Blocks.OAK_PLANKS),
    SPRUCE(SpikeMaterial.WOOD, () -> Blocks.SPRUCE_PLANKS),
    BIRCH(SpikeMaterial.WOOD, () -> Blocks.BIRCH_PLANKS),
    JUNGLE(SpikeMaterial.WOOD, () -> Blocks.JUNGLE_PLANKS),
    ACACIA(SpikeMaterial.WOOD, () -> Blocks.ACACIA_PLANKS),
    DARK_OAK(SpikeMaterial.WOOD, () -> Blocks.DARK_OAK_PLANKS),
    MANGROVE(SpikeMaterial.WOOD, () -> Blocks.MANGROVE_PLANKS),
    CHERRY(SpikeMaterial.WOOD, () -> Blocks.CHERRY_PLANKS),
    CRIMSON(SpikeMaterial.WOOD, () -> Blocks.CRIMSON_PLANKS),
    WARPED(SpikeMaterial.WOOD, () -> Blocks.WARPED_PLANKS),
    COBBLESTONE(SpikeMaterial.STONE, () -> Blocks.COBBLESTONE),
    STONE(SpikeMaterial.STONE, () -> Blocks.STONE),
    COPPER(SpikeMaterial.COPPER, () -> Blocks.COPPER_BLOCK),
    IRON(SpikeMaterial.IRON, () -> Blocks.IRON_BLOCK),
    GOLD(SpikeMaterial.GOLD, () -> Blocks.GOLD_BLOCK),
    DIAMOND(SpikeMaterial.DIAMOND, () -> Blocks.DIAMOND_BLOCK),
    NETHERITE(SpikeMaterial.NETHERITE, () -> Blocks.NETHERITE_BLOCK),
    SLIME(SpikeMaterial.SLIME, () -> Blocks.SLIME_BLOCK);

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

    public ResourceLocation getId() {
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
        return properties;
    }

    public Item.Properties createItemProperties(Item.Properties properties) {
        return material.isFireResistant() ? properties.fireResistant() : properties;
    }

    /** Whether fire spreads to this spike and burns it away, like the planks it is made of. */
    public boolean isFlammable() {
        // Like their planks, nether wood spikes don't burn.
        return material == SpikeMaterial.WOOD && this != CRIMSON && this != WARPED;
    }
}
