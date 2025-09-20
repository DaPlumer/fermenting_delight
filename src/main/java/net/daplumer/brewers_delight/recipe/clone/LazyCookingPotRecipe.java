package net.daplumer.brewers_delight.recipe.clone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.serialization.StackData;
import net.daplumer.brewers_delight.recipe.ModRecipeSerializers;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.registry.RegistryWrapper;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CookingPotBookCategory;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.refabricated.inventory.RecipeWrapper;

import java.util.List;

public class LazyCookingPotRecipe extends CookingPotRecipe {
	protected final StackData output;
	public LazyCookingPotRecipe(String group, @Nullable CookingPotBookCategory tab, List<Ingredient> inputItems, StackData output, ItemStack container, float experience, int cookTime) {
		super(group, tab, inputItems, null, container, experience, cookTime);
		this.output = output;
	}

	@Override
	public ItemStack result() {
		return output.asStack();
	}

	@Override
	public ItemStack assemble(RecipeWrapper inv, RegistryWrapper.WrapperLookup provider) {
		return output.asStack();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		LazyCookingPotRecipe that = (LazyCookingPotRecipe) o;

		if (Float.compare(that.getExperience(), getExperience()) != 0) return false;
		if (getCookTime() != that.getCookTime()) return false;
		if (!getGroup().equals(that.getGroup())) return false;
		if (getRecipeBookCategory() != that.getRecipeBookCategory()) return false;
		if (!input().equals(that.input())) return false;
		if (!output.equals(that.output)) return false;
		return container().equals(that.container());
	}
	public static final MapCodec<LazyCookingPotRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
		Codec.STRING.optionalFieldOf("group", "").forGetter(CookingPotRecipe::getGroup),
		CookingPotBookCategory.CODEC.optionalFieldOf("category", CookingPotBookCategory.MISC).forGetter(CookingPotRecipe::category),
		Ingredient.CODEC.listOf(1, 6).fieldOf("ingredients").forGetter(CookingPotRecipe::input),
		StackData.CODEC.forGetter(r -> r.output),
		ItemStack.VALIDATED_CODEC.optionalFieldOf("container", ItemStack.EMPTY).forGetter(CookingPotRecipe::containerOverride),
		Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CookingPotRecipe::getExperience),
		Codec.INT.optionalFieldOf("cookingtime", 200).forGetter(CookingPotRecipe::getCookTime)
	).apply(inst, LazyCookingPotRecipe::new));

	@Override
	public RecipeSerializer<? extends Recipe<RecipeWrapper>> getSerializer() {
		return ModRecipeSerializers.LAZY_COOKING;
	}

	@Override
	public int hashCode() {
		int result = getGroup().hashCode();
		result = 31 * result + (category() != null ? category().hashCode() : 0);
		result = 31 * result + input().hashCode();
		result = 31 * result + this.output.hashCode();
		result = 31 * result + container().hashCode();
		result = 31 * result + (getExperience() != 0.0f ? Float.floatToIntBits(getExperience()) : 0);
		result = 31 * result + getCookTime();
		return result;
	}
}
