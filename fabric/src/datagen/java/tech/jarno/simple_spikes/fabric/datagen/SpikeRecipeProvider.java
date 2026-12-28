package tech.jarno.simple_spikes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import tech.jarno.simple_spikes.SimpleSpikes;
import tech.jarno.simple_spikes.block.ModBlocks;
import tech.jarno.simple_spikes.block.SpikeType;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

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
                    Consumer<RecipeOutput> recipe = switch (type) {
                        case OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, PALE_OAK, MANGROVE, CHERRY, BAMBOO, CRIMSON, WARPED,
                             COBBLESTONE, STONE, DEEPSLATE, BLACKSTONE, PRISMARINE -> points(type, type.getBaseBlock())::save;
                        case COPPER -> pointsOnBlock(type, Items.COPPER_INGOT, type.getBaseBlock())::save;
                        // Like exposed copper blocks, aged copper spikes only come from aging.
                        case EXPOSED_COPPER, WEATHERED_COPPER, OXIDIZED_COPPER -> output -> { };
                        case WAXED_COPPER, WAXED_EXPOSED_COPPER, WAXED_WEATHERED_COPPER, WAXED_OXIDIZED_COPPER -> waxing(type);
                        case IRON -> pointsOnBlock(type, Items.IRON_INGOT, type.getBaseBlock())::save;
                        case GOLD -> pointsOnBlock(type, Items.GOLD_INGOT, type.getBaseBlock())::save;
                        case AMETHYST -> pointsOnBlock(type, Items.AMETHYST_SHARD, type.getBaseBlock())::save;
                        case SLIME -> pointsOnBlock(type, Items.SLIME_BALL, Blocks.IRON_BLOCK)::save;
                        case OBSIDIAN -> pointsOnIronSpikes(type, Items.OBSIDIAN)::save;
                        case DIAMOND -> pointsOnIronSpikes(type, Items.DIAMOND)::save;
                        case NETHERITE -> netheriteUpgrade(SpikeType.DIAMOND, type);
                    };
                    recipe.accept(output);
                    if (type.isStonecuttable()) {
                        stonecutting(type);
                    }
                }
            }

            // Like netherite tools and armor: a template, the diamond version and a netherite ingot in the smithing
            // table. The recipe is named like vanilla's, <result>_smithing.
            private Consumer<RecipeOutput> netheriteUpgrade(SpikeType base, SpikeType result) {
                ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE, SimpleSpikes.id(result.getName() + "_smithing"));
                SmithingTransformRecipeBuilder recipe = SmithingTransformRecipeBuilder.smithing(
                                Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                                Ingredient.of(spikes(base)),
                                tag(ItemTags.NETHERITE_TOOL_MATERIALS),
                                RecipeCategory.MISC,
                                spikes(result).asItem())
                        .unlocks("has_netherite_ingot", has(ItemTags.NETHERITE_TOOL_MATERIALS));
                return output -> recipe.save(output, id);
            }

            // Like waxed copper blocks: the spike and a honeycomb, named <result>_from_honeycomb.
            private Consumer<RecipeOutput> waxing(SpikeType waxed) {
                SpikeType unwaxed = waxed.getUnwaxed().orElseThrow();
                ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE, SimpleSpikes.id(waxed.getName() + "_from_honeycomb"));
                ShapelessRecipeBuilder recipe = shapeless(RecipeCategory.MISC, spikes(waxed))
                        .requires(spikes(unwaxed))
                        .requires(Items.HONEYCOMB)
                        .group("waxed_copper_spikes")
                        .unlockedBy(getHasName(spikes(unwaxed)), has(spikes(unwaxed)));
                return output -> recipe.save(output, id);
            }

            // Three points around a set of Iron Spikes make 1 better spike.
            private ShapedRecipeBuilder pointsOnIronSpikes(SpikeType type, ItemLike point) {
                return shaped(RecipeCategory.MISC, spikes(type))
                        .define('y', point)
                        .define('x', spikes(SpikeType.IRON))
                        .pattern(" y ")
                        .pattern("yxy")
                        .unlockedBy(getHasName(point), has(point));
            }

            // Three points of planks or stone make 3 spikes.
            private ShapedRecipeBuilder points(SpikeType type, ItemLike material) {
                return shaped(RecipeCategory.MISC, spikes(type), 3)
                        .define('y', material)
                        .pattern(" y ")
                        .pattern("y y")
                        .unlockedBy(getHasName(material), has(material));
            }

            // Like stone stairs, the stonecutter makes 1 spike out of 1 block, as crafting does. The recipe is named like
            // vanilla's, <result>_from_<block>_stonecutting.
            private void stonecutting(SpikeType type) {
                ItemLike material = type.getBaseBlock();
                String name = getConversionRecipeName(spikes(type), material) + "_stonecutting";
                SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), RecipeCategory.MISC, spikes(type), 1)
                        .unlockedBy(getHasName(material), has(material))
                        .save(output, ResourceKey.create(Registries.RECIPE, SimpleSpikes.id(name)));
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
