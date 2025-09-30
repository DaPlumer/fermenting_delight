package net.daplumer.fermenters_delight.recipe.clone;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.alcohol.serialization.StackData;
import net.daplumer.fermenters_delight.recipe.ModRecipeSerializers;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.IngredientPlacement;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LazyShapelessRecipe implements CraftingRecipe {
	final String group;
	final CraftingRecipeCategory category;
	final StackData result;
	final List<Ingredient> ingredients;
	@Nullable
	private IngredientPlacement ingredientPlacement;

	public LazyShapelessRecipe(String group, CraftingRecipeCategory category, StackData result, List<Ingredient> ingredients) {
		this.group = group;
		this.category = category;
		this.result = result;
		this.ingredients = ingredients;
	}

	@Override
	public RecipeSerializer<LazyShapelessRecipe> getSerializer() {
		return ModRecipeSerializers.LAZY_SHAPELESS;
	}

	@Override
	public String getGroup() {
		return this.group;
	}

	@Override
	public CraftingRecipeCategory getCategory() {
		return this.category;
	}

	@Override
	public IngredientPlacement getIngredientPlacement() {
		if (this.ingredientPlacement == null) {
			this.ingredientPlacement = IngredientPlacement.forShapeless(this.ingredients);
		}

		return this.ingredientPlacement;
	}

	public boolean matches(CraftingRecipeInput craftingRecipeInput, World world) {
		if (craftingRecipeInput.getStackCount() != this.ingredients.size()) {
			return false;
		} else {
			RecipeFinderClone clone = new RecipeFinderClone();
			craftingRecipeInput.getStacks().forEach(clone::addInputIfUsable);
			return clone.isCraftable(this, null);
		}
	}

	public ItemStack craft(CraftingRecipeInput craftingRecipeInput, RegistryWrapper.WrapperLookup wrapperLookup) {
		return this.result.asStack();
	}

	@Override
	public List<RecipeDisplay> getDisplays() {
		return List.of(
			new ShapelessCraftingRecipeDisplay(
				this.ingredients.stream().map(Ingredient::toDisplay).toList(),
				new SlotDisplay.StackSlotDisplay(this.result.asStack()),
				new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
			)
		);
	}
	public static final MapCodec<LazyShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(
		instance -> instance.group(
				Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group),
				CraftingRecipeCategory.CODEC.fieldOf("category").orElse(CraftingRecipeCategory.MISC).forGetter(recipe -> recipe.category),
				StackData.CODEC.forGetter(recipe -> recipe.result),
				Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients)
			)
			.apply(instance, LazyShapelessRecipe::new)
	);
	public static final PacketCodec<RegistryByteBuf, LazyShapelessRecipe> PACKET_CODEC = PacketCodec.tuple(
		PacketCodecs.STRING,
		recipe -> recipe.group,
		CraftingRecipeCategory.PACKET_CODEC,
		recipe -> recipe.category,
		StackData.PACKET_CODEC,
		recipe -> recipe.result,
		Ingredient.PACKET_CODEC.collect(PacketCodecs.toList()),
		recipe -> recipe.ingredients,
		LazyShapelessRecipe::new
	);
}
