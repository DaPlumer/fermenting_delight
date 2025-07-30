package net.daplumer.brewing.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.mixin.ExampleMixin;
import net.daplumer.brewing.recipe.CustomRecipeTypes;
import net.daplumer.brewing.recipe.CustomSerializer;
import net.daplumer.brewing.recipe.RecipeCategories;
import net.daplumer.brewing.recipe.display.CocktailRecipeDisplay;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.*;
import net.minecraft.recipe.book.RecipeBookCategories;
import net.minecraft.recipe.book.RecipeBookCategory;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.ShapedCraftingRecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.AbstractCraftingScreenHandler;
import net.minecraft.screen.AbstractRecipeScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public final class CocktailRecipe implements Recipe<CocktailRecipeInput> {
    private final Item result;
    private final List<Ingredient> toppings;
    private final List<Ingredient> drinks;
    @Nullable
    private IngredientPlacement ingredientPlacement;

    public CocktailRecipe(
            Item result,
            List<Ingredient> toppings,
            List<Ingredient> drinks
    ) {
        this.result = result;
        this.toppings = new ArrayList<>(toppings);
        this.drinks = new ArrayList<>(drinks);
        this.toppings.sort(Comparator.comparingInt(Ingredient::hashCode));
        this.drinks.sort(Comparator.comparingInt(Ingredient::hashCode));
    }

    @Override
    public boolean matches(CocktailRecipeInput input, World world) {
        return  (matchesToppings(input) && matchesDrinks(input));
    }
    public boolean matchesToppings(CocktailRecipeInput input){
        List<RegistryEntry<Item>> inputToppings = input.getToppings();
        int size = inputToppings.size();
        if(size != toppings.size()) return false;
        return switch (inputToppings.size()){
            case 0 -> true;
            case 1 -> toppings.getFirst().acceptsItem(inputToppings.getFirst());
            case 2 -> (toppings.getFirst().acceptsItem(inputToppings.getFirst()) && toppings.get(1).acceptsItem(inputToppings.get(1)))
                    ||(toppings.getFirst().acceptsItem(inputToppings.get(1)) && toppings.get(1).acceptsItem(inputToppings.getFirst()));
            default -> false;
        };
    }
    public boolean matchesDrinks(CocktailRecipeInput input){
        List<RegistryEntry<Item>> inputDrinks = input.getDrinks();
        int size = inputDrinks.size();
        if(size != drinks.size()) return false;
        RecipeMatcher<RegistryEntry<Item>> recipeMatcher = new RecipeMatcher<>();
        inputDrinks.forEach(item -> recipeMatcher.add(item,1));
        return recipeMatcher.match(drinks.stream().map(ingredient -> (RecipeMatcher.RawIngredient<RegistryEntry<Item>>) ingredient).toList(),1, null);
    }

    /**
     * Crafts this recipe.
     *
     * <p>This method does not perform side effects on the {@code inventory}.
     *
     * <p>This method should return a new item stack on each call.
     *
     * @param input
     * @param registries
     * @return the resulting item stack
     */
    @Override
    public ItemStack craft(CocktailRecipeInput input, RegistryWrapper.WrapperLookup registries) {
        return result.getDefaultStack();
    }

    /**
     * {@return the serializer associated with this recipe}
     */
    @Override
    public RecipeSerializer<? extends Recipe<CocktailRecipeInput>> getSerializer() {
        return CustomSerializer.COCKTAIL;
    }

    /**
     * {@return the type of this recipe}
     *
     * <p>The {@code type} in the recipe JSON format is the {@linkplain
     * #getSerializer() serializer} instead.
     */
    @Override
    public RecipeType<? extends Recipe<CocktailRecipeInput>> getType() {
        return CustomRecipeTypes.COCKTAIL_STIRRING;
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
        return RecipeCategories.COCKTAILS;
    }

    public Item result() {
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

        return ExampleMixin.constructor(allIngredients, placeableSpots);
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

    public static class Serializer implements RecipeSerializer<CocktailRecipe> {
        public static final MapCodec<CocktailRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Registries.ITEM.getCodec().fieldOf("result").forGetter(CocktailRecipe::result),
                Codec.list(Ingredient.CODEC, 0, 2).fieldOf("toppings").forGetter(CocktailRecipe::toppings),
                Codec.list(Ingredient.CODEC, 1, 6).fieldOf("drinks").forGetter(CocktailRecipe::drinks)
                ).apply(instance, CocktailRecipe::new)

        );

        @Override
        public MapCodec<CocktailRecipe> codec() {
            return CODEC;
        }
        @Override
        public PacketCodec<RegistryByteBuf, CocktailRecipe> packetCodec() {
            throw new UnsupportedOperationException("packet codec was needed");
        }
    }

    @Override
    public List<RecipeDisplay> getDisplays() {

        return List.of(
                new CocktailRecipeDisplay(
                        toppings.stream().map(Ingredient::toDisplay).toList(),
                        drinks.stream().map(Ingredient::toDisplay).toList(),
                        new SlotDisplay.StackSlotDisplay(result.getDefaultStack()),
                        new SlotDisplay.ItemSlotDisplay(Brewing.COCKTAIL_SHAKER.asItem())
                )
        );
    }

}
