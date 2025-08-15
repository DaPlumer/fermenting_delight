package net.daplumer.brewers_delight.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.recipe.RecipeCategoryType.DISTILLATION;
import net.daplumer.brewers_delight.recipe.RecipeCategoryType.FERMENTING;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe;
import net.daplumer.brewers_delight.recipe.custom.FermentationRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

import java.util.Arrays;

public class ModRecipeSerializers {
    public static final Codec<ItemStack> ITEM_STACK_CODEC = merge(
            ItemStack.CODEC
    );
    public static final MapCodec<FermentationRecipe> FERMENTATION_RECIPE_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.fieldOf("group").forGetter(FermentationRecipe::getGroup),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(FermentationRecipe::ingredient),
                    ITEM_STACK_CODEC.fieldOf("result").forGetter(FermentationRecipe::getResult),
                    FERMENTING.INSTANCE.getCodec().optionalFieldOf("category", FERMENTING.INSTANCE.getMisc()).forGetter(FermentationRecipe::getCategory)
                    ).apply(instance, FermentationRecipe::new)
            );
    public static final MapCodec<DistillerRecipe> DISTILLATION_RECIPE_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.fieldOf("group").forGetter(DistillerRecipe::getGroup),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(DistillerRecipe::ingredient),
                    Ingredient.CODEC.optionalFieldOf("container", Ingredient.ofItem(Items.GLASS_BOTTLE)).forGetter(DistillerRecipe::getContainer),
                    ITEM_STACK_CODEC.fieldOf("result").forGetter(DistillerRecipe::getResult),
                    ITEM_STACK_CODEC.optionalFieldOf("leftover", BrewersDelight.SLUDGE.getDefaultStack()).forGetter(DistillerRecipe::getLeftoverItem),
                    Codecs.POSITIVE_INT.fieldOf("time").forGetter(DistillerRecipe::getTime),
                    DISTILLATION.INSTANCE.getCodec().optionalFieldOf("category", DISTILLATION.INSTANCE.getMisc()).forGetter(DistillerRecipe::getCategory)
                    ).apply(instance, DistillerRecipe::new)
            );


    public static final RecipeSerializer<CocktailRecipe> COCKTAIL = register("cocktails",CocktailRecipe.CODEC);
    public static final RecipeSerializer<FermentationRecipe> FERMENTATION = register("fermentation", FERMENTATION_RECIPE_CODEC);
    public static final RecipeSerializer<DistillerRecipe> DISTILLING = register("distilling", DISTILLATION_RECIPE_CODEC);

    public static  <T extends Recipe<?>> RecipeSerializer<T> register(String id, RecipeSerializer<T> serializer) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(BrewersDelight.MOD_ID, id), serializer);
    }
    public static <T extends Recipe<?>> RecipeSerializer<T> register(String id, MapCodec<T> codec) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(BrewersDelight.MOD_ID, id), new RecipeSerializer<T>() {
            @Override public MapCodec<T> codec() {return codec;}
            @Override public PacketCodec<RegistryByteBuf, T> packetCodec() {return null;}
        });
    }
    public static void initialize(){
    }
    public static Codec<ItemStack> merge(Codec<ItemStack>... codecs){
        return Arrays.stream(codecs).reduce(Codec::withAlternative).orElseThrow();
    }
}
