package net.daplumer.brewers_delight.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.daplumer.brewers_delight.mixin.IngredientPlacementInvoker;
import net.daplumer.brewers_delight.recipe.ModRecipeSerializers;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.RecipeCategoryType.RecipeCategory;
import net.daplumer.brewers_delight.recipe.display.CocktailRecipeDisplay;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static net.daplumer.brewers_delight.recipe.RecipeCategoryType.COCKTAIL_SHAKING.INSTANCE;

public final class CocktailRecipe implements Recipe<CocktailRecipeInput> {
    private final Identifier result;
    private final List<Ingredient> toppings;
    private final List<Ingredient> drinks;
    private final RecipeCategory category;
    @Nullable
    private IngredientPlacement ingredientPlacement;

    public CocktailRecipe(
            Identifier result,
            List<Ingredient> toppings,
            List<Ingredient> drinks, RecipeCategory category
	) {
        this.result = result;
        this.toppings = new ArrayList<>(toppings);
        this.drinks = new ArrayList<>(drinks);
		this.category = category;
		this.toppings.sort(Comparator.comparingInt(Ingredient::hashCode));
        this.drinks.sort(Comparator.comparingInt(Ingredient::hashCode));
    }

    @Override
    public boolean matches(CocktailRecipeInput input, World world) {
        return  (matchesToppings(input) && matchesDrinks(input));
    }
    public boolean matchesToppings(CocktailRecipeInput input){
        List<ItemStack> inputToppings = input.getToppings();
        int size = inputToppings.size();
        if(size != toppings.size()) return false;
        return switch (inputToppings.size()){
            case 0 -> true;
            case 1 -> toppings.getFirst().test(inputToppings.getFirst());
            case 2 -> (toppings.getFirst().test(inputToppings.getFirst()) && toppings.get(1).test(inputToppings.get(1)))
                    ||(toppings.getFirst().test(inputToppings.get(1)) && toppings.get(1).test(inputToppings.getFirst()));
            default -> false;
        };
    }
    public boolean matchesDrinks(CocktailRecipeInput input){
        List<ItemStack> inputDrinks = input.getDrinks();
        int size = inputDrinks.size();
        if(size != drinks.size()) return false;
        RecipeMatcher<ItemStack> recipeMatcher = new RecipeMatcher<>();
        inputDrinks.forEach(item -> recipeMatcher.add(item,1));
        return recipeMatcher.match(drinks.stream().map(ingredient -> (RecipeMatcher.RawIngredient<ItemStack>) ingredient::test).toList(),1, null);
    }

    /**
     * Crafts this recipe.
     *
     * <p>This method does predicate perform side effects on the {@code inventory}.
     *
     * <p>This method should return a new item stack on each call.
     *
     * @param input
     * @param registries
     * @return the resulting item stack
     */
    @Override
    public ItemStack craft(CocktailRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return AlcoholicDrinkDataSerialization.getData(result).toItem();
    }
    @Override
    public RecipeSerializer<? extends Recipe<CocktailRecipeInput>> getSerializer() {
        return ModRecipeSerializers.COCKTAIL;
    }

    /**
     * {@return the type of this recipe}
     *
     * <p>The {@code type} in the recipe JSON format is the {@linkplain
     * #getSerializer() serializer} instead.
     */
    @Override
    public RecipeType<? extends Recipe<CocktailRecipeInput>> getType() {
        return ModRecipeTypes.COCKTAIL_STIRRING;
    }

    @Override
    public IngredientPlacement getIngredientPlacement() {
        if(ingredientPlacement == null){
            this.ingredientPlacement = forShapeless();
        }
        return ingredientPlacement;
    }

    @Override
    public RecipeBookCategory getRecipeBookCategory() {
        return category.getCategory();
    }

    public Identifier result() {
        return result;
    }

    public List<Ingredient> toppings() {
        return toppings;
    }

    public List<Ingredient> drinks() {
        return drinks;
    }

    public IngredientPlacement forShapeless() {
        int toppingsSize = toppings.size();
        int drinksSize = drinks.size();
        IntList placeableSpots = new IntArrayList(2 + drinksSize);
        int currentIngredientId = 0;
        for (int toppingIndex = 0; toppingIndex < 2; toppingIndex++){
            if (toppingIndex >= toppingsSize) {placeableSpots.add(-1); continue;}
            placeableSpots.add(currentIngredientId);
            currentIngredientId++;
        }
        for (int drinkIndex = 0; drinkIndex < drinksSize; drinkIndex++){
            if(drinks.get(drinkIndex).isEmpty()) return IngredientPlacement.NONE;
            placeableSpots.add(currentIngredientId);
            currentIngredientId++;
        }
        List<Ingredient> allIngredients = new ArrayList<>(toppingsSize + drinksSize);
        allIngredients.addAll(toppings);
        allIngredients.addAll(drinks);

        return IngredientPlacementInvoker.constructor(allIngredients, placeableSpots);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (CocktailRecipe) obj;
        return Objects.equals(this.result, that.result) &&
                Objects.equals(this.toppings, that.toppings) &&
                Objects.equals(this.drinks, that.drinks);
    }
    public static final MapCodec<CocktailRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Identifier.CODEC.fieldOf("result").forGetter(CocktailRecipe::result),
                    Codec.list(Ingredient.CODEC, 0, 2).fieldOf("toppings").forGetter(CocktailRecipe::toppings),
                    Codec.list(Ingredient.CODEC, 1, 6).fieldOf("drinks").forGetter(CocktailRecipe::drinks),
                    INSTANCE.getCodec().optionalFieldOf("category", INSTANCE.getMisc()).forGetter(CocktailRecipe::getCategory)
            ).apply(instance, CocktailRecipe::new)

    );
    public static final PacketCodec<RegistryByteBuf, CocktailRecipe> PACKET_CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, CocktailRecipe::result,
            PacketCodecs.<RegistryByteBuf,Ingredient>toList(2).apply(Ingredient.PACKET_CODEC), CocktailRecipe::toppings,
            PacketCodecs.<RegistryByteBuf,Ingredient>toList(6).apply(Ingredient.PACKET_CODEC), CocktailRecipe::drinks,
            INSTANCE.getPacketCodec(), CocktailRecipe::getCategory,
            CocktailRecipe::new
    );


    public RecipeCategory getCategory(){
        return category;
    }

    @Override
    public List<RecipeDisplay> getDisplays() {

        return List.of(
                new CocktailRecipeDisplay(
                        toppings.stream().map(Ingredient::toDisplay).toList(),
                        drinks.stream().map(Ingredient::toDisplay).toList(),
                        new SlotDisplay.StackSlotDisplay(AlcoholicDrinkDataSerialization.getData(result).toItem()),
                        new SlotDisplay.ItemSlotDisplay(BrewersDelightBlocks.COCKTAIL_SHAKER.asItem())
                )
        );
    }

}
