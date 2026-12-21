package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.concurrent.CompletableFuture;

public class SpikeRecipeProvider extends FabricRecipeProvider {
    public SpikeRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                for (SpikeType type : SpikeType.values()) {
                    // A switch expression, so a new spike without a recipe doesn't compile.
                    ShapedRecipeBuilder recipe = switch (type) {
                        case OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, PALE_OAK, MANGROVE, CHERRY, CRIMSON, WARPED,
                             COBBLESTONE, STONE -> points(type, type.getBaseBlock());
                        case COPPER -> pointsOnBlock(type, Items.COPPER_INGOT, type.getBaseBlock());
                        case IRON -> pointsOnBlock(type, Items.IRON_INGOT, type.getBaseBlock());
                        case GOLD -> pointsOnBlock(type, Items.GOLD_INGOT, type.getBaseBlock());
                        case SLIME -> pointsOnBlock(type, Items.SLIME_BALL, Blocks.IRON_BLOCK);
                        case DIAMOND -> shaped(RecipeCategory.MISC, spikes(type))
                                .define('y', Items.DIAMOND)
                                .define('x', spikes(SpikeType.IRON))
                                .pattern(" y ")
                                .pattern("yxy")
                                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND));
                        case NETHERITE -> shaped(RecipeCategory.MISC, spikes(type), 3)
                                .define('y', Items.NETHERITE_INGOT)
                                .define('x', spikes(SpikeType.DIAMOND))
                                .pattern(" y ")
                                .pattern("xxx")
                                .unlockedBy(getHasName(Items.NETHERITE_INGOT), has(Items.NETHERITE_INGOT));
                    };
                    recipe.save(output);
                }
            }

            // Three points of planks or stone make 3 spikes.
            private ShapedRecipeBuilder points(SpikeType type, ItemLike material) {
                return shaped(RecipeCategory.MISC, spikes(type), 3)
                        .define('y', material)
                        .pattern(" y ")
                        .pattern("y y")
                        .unlockedBy(getHasName(material), has(material));
            }

            // Three points on a base block make 3 spikes.
            private ShapedRecipeBuilder pointsOnBlock(SpikeType type, ItemLike point, ItemLike base) {
                return shaped(RecipeCategory.MISC, spikes(type), 3)
                        .define('y', point)
                        .define('x', base)
                        .pattern(" y ")
                        .pattern("yxy")
                        .unlockedBy(getHasName(point), has(point));
            }
        };
    }

    private static ItemLike spikes(SpikeType type) {
        return ModBlocks.get(type).asBlock();
    }

    @Override
    public String getName() {
        return "Spike recipes";
    }
}
