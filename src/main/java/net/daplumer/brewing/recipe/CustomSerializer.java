package net.daplumer.brewing.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.recipe.custom.CocktailRecipe;
import net.daplumer.brewing.recipe.custom.FermentationRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SingleStackRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class CustomSerializer {
    public static class SingleStackRecipeSerializer<T extends SingleStackRecipe> implements RecipeSerializer<T> {
        private final MapCodec<T> codec;
        private final PacketCodec<RegistryByteBuf, T> packetCodec;

        protected SingleStackRecipeSerializer(SingleStackRecipe.RecipeFactory<T> recipeFactory) {
            this.codec = RecordCodecBuilder.mapCodec(
                    instance -> instance.group(
                                    Codec.STRING.optionalFieldOf("group", "").forGetter(SingleStackRecipe::getGroup),
                                    Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleStackRecipe::ingredient),
                                    ItemStack.VALIDATED_CODEC.fieldOf("result").forGetter(recipe -> recipe.craft(null,null))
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

    static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String id, S serializer) {
        return Registry.register(Registries.RECIPE_SERIALIZER, Identifier.of(Brewing.MOD_ID, id), serializer);
    }
    public static void initialize(){
    }
}
