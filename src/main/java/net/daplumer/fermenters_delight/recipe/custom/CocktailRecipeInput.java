package net.daplumer.fermenters_delight.recipe.custom;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.input.RecipeInput;

import java.util.List;
import java.util.function.Predicate;

public record CocktailRecipeInput(List<ItemStack>toppings, List<ItemStack> drinks, RecipeFinder matcher) implements RecipeInput{
     @Override
     public ItemStack getStackInSlot(int slot) {
         return (slot < 2)?toppings.get(slot):drinks.get(slot-2);
     }

     @Override
     public int size() {
         return 8;
     }
     public List<ItemStack> getToppings(){
         return toppings.stream().filter(Predicate.not(ItemStack::isEmpty)).toList();
     }
     public List<ItemStack> getDrinks(){
         return drinks.stream().filter(Predicate.not(ItemStack::isEmpty)).toList();
     }
     public static CocktailRecipeInput of(List<ItemStack> stacks){
         RecipeFinder finder = new RecipeFinder();
         stacks.stream().filter(stack -> !stack.isEmpty()).forEach(stack -> finder.addInput(stack,1));
         if (stacks.getFirst().isIn(ConventionalItemTags.DRINKS)) return new CocktailRecipeInput(stacks.subList(0,0),stacks.subList(0,8), finder);
         if (stacks.get(1).isIn(ConventionalItemTags.DRINKS)) return new CocktailRecipeInput(stacks.subList(0,1),stacks.subList(1,8), finder);
         return new CocktailRecipeInput(stacks.subList(0,2),stacks.subList(2,8), finder);
     }
     public static CocktailRecipeInput of(List<ItemStack> toppings, List<ItemStack> drinks){
         RecipeFinder finder = new RecipeFinder();
         toppings.stream().filter(stack -> !stack.isEmpty()).forEach(stack -> finder.addInput(stack,1));
         drinks.stream().filter(stack -> !stack.isEmpty()).forEach(stack -> finder.addInput(stack,1));
         return new CocktailRecipeInput(toppings,drinks, finder);

     }
 }
