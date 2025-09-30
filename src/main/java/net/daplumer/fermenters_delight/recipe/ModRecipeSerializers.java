package net.daplumer.fermenters_delight.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.serialization.StackData;
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType.DISTILLATION;
import net.daplumer.fermenters_delight.recipe.RecipeCategoryType.FERMENTING;
import net.daplumer.fermenters_delight.recipe.clone.LazyCookingPotRecipe;
import net.daplumer.fermenters_delight.recipe.clone.LazyShapelessRecipe;
import net.daplumer.fermenters_delight.recipe.custom.CocktailRecipe;
import net.daplumer.fermenters_delight.recipe.custom.DistillerRecipe;
import net.daplumer.fermenters_delight.recipe.custom.FermentationRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

import java.util.Arrays;

public class ModRecipeSerializers {
    public static final MapCodec<FermentationRecipe> FERMENTATION_RECIPE_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.fieldOf("group").forGetter(FermentationRecipe::getGroup),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(FermentationRecipe::ingredient),
                    StackData.CODEC.fieldOf("result").forGetter(FermentationRecipe::getResult),
                    FERMENTING.INSTANCE.getCodec().optionalFieldOf("category", FERMENTING.INSTANCE.getMisc()).forGetter(FermentationRecipe::getCategory)
                    ).apply(instance, FermentationRecipe::new)
            );
    public static final PacketCodec<RegistryByteBuf, FermentationRecipe> FERMENTATION_RECIPE_PACKET_CODEC = PacketCodecs.codec(FERMENTATION_RECIPE_CODEC.codec()).cast();
    public static final MapCodec<DistillerRecipe> DISTILLATION_RECIPE_CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.STRING.fieldOf("group").forGetter(DistillerRecipe::getGroup),
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(DistillerRecipe::ingredient),
                    Identifier.CODEC.fieldOf("result").forGetter(DistillerRecipe::getResult),
                    Codecs.POSITIVE_INT.fieldOf("time").forGetter(DistillerRecipe::getTime),
                    DISTILLATION.INSTANCE.getCodec().optionalFieldOf("category", DISTILLATION.INSTANCE.getMisc()).forGetter(DistillerRecipe::getCategory)
                    ).apply(instance, DistillerRecipe::new)
            );


    public static final RecipeSerializer<CocktailRecipe> COCKTAIL = register("cocktails",CocktailRecipe.CODEC);
    public static final RecipeSerializer<FermentationRecipe> FERMENTATION = register("fermentation", FERMENTATION_RECIPE_CODEC);
    public static final RecipeSerializer<DistillerRecipe> DISTILLING = register("distilling", DISTILLATION_RECIPE_CODEC);
    public static final RecipeSerializer<LazyShapelessRecipe> LAZY_SHAPELESS = register("lazy_shapeless", LazyShapelessRecipe.CODEC);
    public static final RecipeSerializer<LazyCookingPotRecipe> LAZY_COOKING = register("lazy_cooking", LazyCookingPotRecipe.CODEC);

    public static  <T extends Recipe<?>> RecipeSerializer<T> register(String id, RecipeSerializer<T> serializer) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(FermentersDelight.MOD_ID, id), serializer);
    }
    public static <T extends Recipe<?>> RecipeSerializer<T> register(String id, MapCodec<T> codec) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(FermentersDelight.MOD_ID, id), new RecipeSerializer<T>() {
            @Override public MapCodec<T> codec() {return codec;}
            @Override public PacketCodec<RegistryByteBuf, T> packetCodec() {return null;}
        });
    }
    public static void initialize(){
    }
    @SafeVarargs
	public static Codec<ItemStack> merge(Codec<ItemStack>... codecs){
        return Arrays.stream(codecs).reduce(Codec::withAlternative).orElseThrow();
    }
}
