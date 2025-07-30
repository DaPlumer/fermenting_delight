package net.daplumer.brewing.datagen;

import com.mojang.serialization.JsonOps;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.blocks.Keg;
import net.daplumer.brewing.datagen.json.CocktailRecipeJsonBuilder;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.advancement.criterion.ImpossibleCriterion;
import net.minecraft.data.recipe.RecipeExporter;
import net.minecraft.data.recipe.RecipeGenerator;
import net.minecraft.data.recipe.ShapedRecipeJsonBuilder;
import net.minecraft.data.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;

import java.io.FileWriter;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class CocktailRecipeGeneration extends FabricRecipeProvider {
    public CocktailRecipeGeneration(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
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
        return new RecipeGenerator(registryLookup, exporter) {
            @Override
            public void generate() {
                new CocktailRecipeJsonBuilder(Items.DIRT)
                        .criterion("get", Criteria.IMPOSSIBLE.create(new ImpossibleCriterion.Conditions()))
                        .toppings(Items.OAK_LOG)
                        .drinks(Items.HONEY_BOTTLE)
                        .offerTo(exporter);
            }
        };
    }

    @Override
    public String getName() {
        return "CocktailRecipes";
    }
    public static Ingredient ofAlcohol(RegistryKey<AlcoholicDrinkData> drink, boolean alcoholic){
        return Ingredient.
    }
}
