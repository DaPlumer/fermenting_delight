package net.daplumer.brewing.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.mashes.MashData;
import net.daplumer.brewing.recipe.custom.CocktailRecipe;
import net.daplumer.brewing.recipe.custom.DistillerRecipe;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.Arrays;

public class ModRecipeSerializers {
    public static final Codec<ItemStack> ITEM_STACK_CODEC = merge(
            AlcoholDynamicRegistry.ITEM_STACK_CODEC,
            ItemStack.CODEC
    );
    public static class SingleStackRecipeSerializer<T extends SingleStackRecipe> implements RecipeSerializer<T> {
        private final MapCodec<T> codec;
        private final PacketCodec<RegistryByteBuf, T> packetCodec;

        protected SingleStackRecipeSerializer(SingleStackRecipe.RecipeFactory<T> recipeFactory) {
            this.codec = RecordCodecBuilder.mapCodec(
                    instance -> instance.group(
                                    Codec.STRING.optionalFieldOf("group", "").forGetter(SingleStackRecipe::getGroup),
                                    Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleStackRecipe::ingredient),
                                    ITEM_STACK_CODEC.fieldOf("result").forGetter(recipe -> recipe.craft(null,null))
                            )
                            .apply(instance, recipeFactory::create)
            );
            this.packetCodec = PacketCodec.tuple(
                    PacketCodecs.STRING,
                    SingleStackRecipe::getGroup,
                    Ingredient.PACKET_CODEC,
                    SingleStackRecipe::ingredient,
                    ItemStack.PACKET_CODEC,
                    recipe -> recipe.craft(null,null),
                    recipeFactory::create
            );
        }

        @Override
        public MapCodec<T> codec() {
            return this.codec;
        }

        @Override
        public PacketCodec<RegistryByteBuf, T> packetCodec() {
            return this.packetCodec;
        }
    }
    public static final RecipeSerializer<CocktailRecipe> COCKTAIL = register("cocktails", new CocktailRecipe.Serializer());
    public static final RecipeSerializer<FermentationRecipe> FERMENTATION = register("fermentation", new SingleStackRecipeSerializer<>(FermentationRecipe::new));
    public static final RecipeSerializer<DistillerRecipe> DISTILLING = register("distilling", new SingleStackRecipeSerializer<>(DistillerRecipe::new));

    public static  <T extends Recipe<?>> RecipeSerializer<T> register(String id, RecipeSerializer<T> serializer) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(Brewing.MOD_ID, id), serializer);
    }
    public static <T extends Recipe<?>> RecipeSerializer<T> register(String id, MapCodec<T> codec) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(Brewing.MOD_ID, id), new RecipeSerializer<T>() {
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
