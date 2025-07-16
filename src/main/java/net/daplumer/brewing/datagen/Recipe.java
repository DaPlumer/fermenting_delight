package net.daplumer.brewing.datagen;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.Distiller;
import net.daplumer.brewing.items.FermentedMash;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancement.criterion.InventoryChangedCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Items;
import net.minecraft.predicate.component.ComponentsPredicate;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;

import java.util.concurrent.CompletableFuture;

public class Recipe extends FabricRecipeProvider {
    public Recipe(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    /**
     * Implement this method and then use the range of methods in {@link RecipeGenerator} or from one of the recipe json factories such as {@link ShapedRecipeJsonBuilder} or {@link ShapelessRecipeJsonBuilder}.
     *
     * @param registryLookup
     * @param exporter
     */
    @Override
    protected RecipeGenerator getRecipeGenerator(RegistryWrapper.WrapperLookup registryLookup, RecipeExporter exporter) {
        return new RecipeGenerator(registryLookup,exporter) {
            @Override
            public void generate() {
                createShaped(RecipeCategory.MISC, Brewing.DISTILLER)
                        .criterion("get_fermented_mash", InventoryChangedCriterion.Conditions.items(Brewing.KEG))
                        .pattern("IN ")
                        .pattern("P  ")
                        .pattern("C B")
                        .input('I', Items.IRON_INGOT)
                        .input('N', Items.IRON_NUGGET)
                        .input('P', Items.GLASS_PANE)
                        .input('C', Items.COPPER_BLOCK)
                        .input('B', Items.BUCKET)
                        .offerTo(exporter);
                createShaped(RecipeCategory.MISC, Brewing.KEG)
                        .criterion("get_barrel", InventoryChangedCriterion.Conditions.items(Items.BARREL, Brewing.BREWING_POT, Brewing.DISTILLER))
                        .pattern("B")
                        .pattern("I")
                        .input('I', Items.IRON_BARS)
                        .input('B', Items.BARREL)
                        .offerTo(exporter);
                createShaped(RecipeCategory.MISC, Brewing.BREWING_POT)
                        .criterion("get", InventoryChangedCriterion.Conditions.items(Brewing.DISTILLER, Brewing.KEG, Items.CAULDRON))
                        .pattern("ICI")
                        .pattern(" I ")
                        .input('I', Items.IRON_INGOT)
                        .input('C', Items.CHAIN)
                        .offerTo(exporter);
            }
        };
    }

    @Override
    public String getName() {
        return "BrewingRecipies";
    }
}
