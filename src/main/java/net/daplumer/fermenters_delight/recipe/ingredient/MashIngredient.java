package net.daplumer.fermenters_delight.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.mashes.Mash;
import net.daplumer.fermenters_delight.mashes.MashData;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.stream.Stream;

public record MashIngredient(Identifier identifier) implements CustomIngredient {
	public static final MapCodec<MashIngredient> CODEC = Identifier.CODEC.xmap(MashIngredient::new,MashIngredient::identifier).fieldOf("mash_data");
	public static final PacketCodec<RegistryByteBuf, MashIngredient> PACKET_CODEC = Identifier.PACKET_CODEC.xmap(MashIngredient::new,MashIngredient::identifier).cast();
	/**
	 * Checks if a stack matches this ingredient.
	 * The stack <strong>must predicate</strong> be modified in any way.
	 *
	 * @param stack the stack to test
	 * @return {@code true} if the stack matches this ingredient, {@code false} otherwise
	 */
	@Override
	public boolean test(ItemStack stack) {
		return stack.isOf(FermentersDelight.getMASH()) && stack.get(DataComponentTypes.ITEM_MODEL).equals( identifier);
	}
	@Override
	public Stream<RegistryEntry<Item>> getMatchingItems() {
		return Stream.of(Registries.ITEM.getEntry(FermentersDelight.getMASH()));
	}
	@Override
	public boolean requiresTesting() {
		return true;
	}
	public static final CustomIngredientSerializer<MashIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
		@Override
		public Identifier getIdentifier() {
			return Identifier.of(FermentersDelight.MOD_ID, "mash_ingredient_serializer");
		}

		@Override
		public MapCodec<MashIngredient> getCodec() {
			return CODEC;
		}

		@Override
		public PacketCodec<RegistryByteBuf, MashIngredient> getPacketCodec() {
			return PACKET_CODEC;
		}
	};
	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}
	public static void initialize(){
		CustomIngredientSerializer.register(SERIALIZER);
	}

	@Override
	public SlotDisplay toDisplay() {
		return new SlotDisplay.StackSlotDisplay(Mash.ofData(new MashData(identifier)));
	}
}
