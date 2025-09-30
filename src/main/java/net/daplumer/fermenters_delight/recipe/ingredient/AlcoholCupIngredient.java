package net.daplumer.fermenters_delight.recipe.ingredient;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.initializers.FermentersDelightItems;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.stream.Stream;

public record AlcoholCupIngredient(AlcoholCup cup) implements CustomIngredient {
	@Override
	public boolean test(ItemStack stack) {
		if(stack.isOf(FermentersDelightItems.ALCOHOL_CUP)){
			return cup.getModelId().equals(stack.get(FermentersDelightComponentTypes.CUP).getModelId());
		}
		return false;
	}

	@Override
	public Stream<RegistryEntry<Item>> getMatchingItems() {
		return Stream.of(FermentersDelightItems.ALCOHOL_CUP.getRegistryEntry());
	}

	@Override
	public boolean requiresTesting() {
		return true;
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return SERIALIZER;
	}
	public static void initialize(){
		CustomIngredientSerializer.register(SERIALIZER);
	}
	public static final CustomIngredientSerializer<AlcoholCupIngredient> SERIALIZER = new CustomIngredientSerializer<AlcoholCupIngredient>() {
		@Override
		public Identifier getIdentifier() {
			return FermentersDelight.id("alcohol_cup_ingredient");
		}

		@Override
		public MapCodec<AlcoholCupIngredient> getCodec() {
			return AlcoholCup.CODEC.xmap(AlcoholCupIngredient::new,AlcoholCupIngredient::cup).fieldOf("cup");
		}

		@Override
		public PacketCodec<RegistryByteBuf, AlcoholCupIngredient> getPacketCodec() {
			return AlcoholCup.PACKET_CODEC.xmap(AlcoholCupIngredient::new,AlcoholCupIngredient::cup).cast();
		}
	};
}
