package net.daplumer.brewing.recipe.custom;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeFinder;
import net.minecraft.recipe.input.RecipeInput;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.include.com.google.common.base.Predicates;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

 public record CocktailRecipeInput(List<ItemStack>toppings, List<ItemStack> drinks, RecipeFinder matcher) implements RecipeInput{
     @Override
     public ItemStack getStackInSlot(int slot) {
         return (slot < 2)?toppings.get(slot):drinks.get(slot-2);
     }

     @Override
     public int size() {
         return 8;
     }
     public List<RegistryEntry<Item>> getToppings(){
         return toppings.stream().map(ItemStack::getItem).map(Registries.ITEM::getEntry).filter(item -> item.value() != Items.AIR).toList();
     }
     public List<RegistryEntry<Item>> getDrinks(){
         return drinks.stream().map(ItemStack::getItem).map(Registries.ITEM::getEntry).filter(item -> item.value() != Items.AIR).toList();
     }
     public static CocktailRecipeInput of(List<ItemStack> stacks){
         RecipeFinder finder = new RecipeFinder();
         stacks.stream().filter(stack -> !stack.isEmpty()).forEach(stack -> finder.addInput(stack,1));
         if (stacks.getFirst().isIn(ConventionalItemTags.DRINKS)) return new CocktailRecipeInput(stacks.subList(0,0),stacks.subList(0,8), finder);
         if (stacks.get(1).isIn(ConventionalItemTags.DRINKS)) return new CocktailRecipeInput(stacks.subList(0,1),stacks.subList(1,8), finder);
         return new CocktailRecipeInput(stacks.subList(0,2),stacks.subList(2,8), finder);
     }
 }
