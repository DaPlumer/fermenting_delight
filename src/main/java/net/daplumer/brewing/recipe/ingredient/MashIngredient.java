package net.daplumer.brewing.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.mashes.Mash;
import net.daplumer.brewing.mashes.MashData;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.stream.Stream;

public record MashIngredient(MashData mash) implements CustomIngredient {
	public static final MapCodec<MashIngredient> CODEC = MashData.getCODEC().xmap(MashIngredient::new,MashIngredient::mash).fieldOf("mash_data");
	public static final PacketCodec<RegistryByteBuf, MashIngredient> PACKET_CODEC = MashData.getPACKET_CODEC().xmap(MashIngredient::new,MashIngredient::mash);
	/**
	 * Checks if a stack matches this ingredient.
	 * The stack <strong>must not</strong> be modified in any way.
	 *
	 * @param stack the stack to test
	 * @return {@code true} if the stack matches this ingredient, {@code false} otherwise
	 */
	@Override
	public boolean test(ItemStack stack) {
		return Mash.getMashData(stack).id == mash.id;
	}
	@Override
	public Stream<RegistryEntry<Item>> getMatchingItems() {
		return Stream.of(Registries.ITEM.getEntry(Brewing.MASH));
	}
	@Override
	public boolean requiresTesting() {
		return true;
	}
	public static final CustomIngredientSerializer<MashIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
		@Override
		public Identifier getIdentifier() {
			return Identifier.of(Brewing.MOD_ID, "mash_ingredient_serializer");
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
}
