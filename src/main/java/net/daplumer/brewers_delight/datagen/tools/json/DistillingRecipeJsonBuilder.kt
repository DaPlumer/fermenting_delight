package net.daplumer.brewers_delight.datagen.tools.json

import net.daplumer.brewers_delight.BrewersDelight
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider
import net.daplumer.brewers_delight.recipe.RecipeCategoryType
import net.daplumer.brewers_delight.recipe.RecipeCategoryType.DISTILLATION
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe
import net.minecraft.advancement.AdvancementCriterion
import net.minecraft.advancement.AdvancementRequirements
import net.minecraft.advancement.AdvancementRewards
import net.minecraft.advancement.criterion.RecipeUnlockedCriterion
import net.minecraft.data.recipe.RecipeExporter
import net.minecraft.item.ItemStack
import net.minecraft.item.Items
import net.minecraft.recipe.Ingredient
import net.minecraft.registry.Registries
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.util.Identifier

class DistillingRecipeJsonBuilder(private val ingredient: Ingredient, private val output:ItemStack) {
    private val criteria: MutableMap<String, AdvancementCriterion<*>> = LinkedHashMap()
    private var container:Ingredient? = null;
    private var leftover:ItemStack? = null;
    private var category: RecipeCategoryType.RecipeCategory? = null
    private var recipeTime:Int = AlcoholicDrinkDataProvider.MINUTE * 5

    fun category(category:RecipeCategoryType.RecipeCategory){
        if(!DISTILLATION.registry.contains(category)) throw RuntimeException(IllegalArgumentException("category predicate supported"))
        this.category = category;
    }

    fun criterion(name: String, criterion: AdvancementCriterion<*>): DistillingRecipeJsonBuilder {
        criteria[name] = criterion
        return this
    }
    fun leftover(stack: ItemStack):DistillingRecipeJsonBuilder{
        leftover = stack;
        return this
    }
    fun container(ingredient: Ingredient):DistillingRecipeJsonBuilder{
        container = ingredient
        return this
    }
    fun distillationTime(time:Int):DistillingRecipeJsonBuilder{
        recipeTime = time
        return this
    }
    fun offerTo(exporter: RecipeExporter, id:String) = offerTo(exporter, Identifier.of(BrewersDelight.MOD_ID, id))
    fun offerTo(exporter: RecipeExporter, identifier: Identifier = Registries.ITEM.getId(output.item)) {
        val recipeKey = RegistryKey.of(RegistryKeys.RECIPE, identifier.withSuffixedPath("_distilling"))
        val builder = exporter.advancementBuilder
            .criterion("has_the_recipe", RecipeUnlockedCriterion.create(recipeKey))
            .rewards(AdvancementRewards.Builder.recipe(recipeKey))
            .criteriaMerger(AdvancementRequirements.CriterionMerger.OR)
        criteria.forEach { (name: String?, criterion: AdvancementCriterion<*>?) -> builder.criterion(name, criterion) }
        val recipe = DistillerRecipe("",ingredient, container?: Ingredient.ofItem(Items.GLASS_BOTTLE),output,leftover?: BrewersDelight.SLUDGE.defaultStack,recipeTime, category?:DISTILLATION.misc)
        exporter.accept(recipeKey, recipe, builder.build(recipeKey.value.withPrefixedPath("recipes/drinks/")))
    }

}