package net.daplumer.brewing.recipe.display;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.CiderPress;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.display.RecipeDisplay;
import net.minecraft.recipe.display.SlotDisplay;

import java.util.ArrayList;
import java.util.List;

public record CiderPressRecipeDisplay(List<SlotDisplay> pressIngredients, SlotDisplay result, SlotDisplay ghostItem, SlotDisplay containerHolder) implements RecipeDisplay {
	public static final SlotDisplay CRAFTING_STATION = new SlotDisplay.ItemSlotDisplay(Brewing.CIDER_PRESS.asItem());
	public static final MapCodec<CiderPressRecipeDisplay> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			SlotDisplay.CODEC.listOf(1,6).fieldOf("ingredients").forGetter(CiderPressRecipeDisplay::pressIngredients),
			SlotDisplay.CODEC.fieldOf("result").forGetter(CiderPressRecipeDisplay::result),
			SlotDisplay.CODEC.fieldOf("ghostItem").forGetter(CiderPressRecipeDisplay::result),
			SlotDisplay.CODEC.fieldOf("containerHolder").forGetter(CiderPressRecipeDisplay::containerHolder)
	).apply(instance, CiderPressRecipeDisplay::new));
	public static final PacketCodec<RegistryByteBuf, CiderPressRecipeDisplay> PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.<RegistryByteBuf, SlotDisplay>toList(6).apply(SlotDisplay.PACKET_CODEC.cast()), CiderPressRecipeDisplay::pressIngredients,
			SlotDisplay.PACKET_CODEC, CiderPressRecipeDisplay::result,
			SlotDisplay.PACKET_CODEC, CiderPressRecipeDisplay::ghostItem,
			SlotDisplay.PACKET_CODEC, CiderPressRecipeDisplay::containerHolder,
			CiderPressRecipeDisplay::new

	);
	public List<SlotDisplay> getInputs(){
		List<SlotDisplay> list = new ArrayList<>(pressIngredients);
		list.add(containerHolder);
		return list;
	}
	@Override
	public SlotDisplay craftingStation() {
		return CRAFTING_STATION;
	}
	public static final RecipeDisplay.Serializer<CiderPressRecipeDisplay> SERIALIZER = new Serializer<>(CODEC, PACKET_CODEC);

	@Override
	public Serializer<? extends RecipeDisplay> serializer() {
		return SERIALIZER;
	}
}
