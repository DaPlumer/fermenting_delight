package net.daplumer.brewers_delight.initializers;

import com.mojang.serialization.Codec;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholDynamicRegistry;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.serialization.AlcoholicDrinkDataSerialization;
import net.daplumer.brewers_delight.recipe.custom.CocktailRecipe;
import net.daplumer.brewers_delight.cocktail_shaker.CocktailShakerInventory;
import net.minecraft.component.ComponentType;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

public interface BrewersDelightComponentTypes {
	ComponentType<Integer> HELD_DRINKS = registerInteger("held_drinks",1,5);
	ComponentType<AlcoholicDrinkData> CONSUME_DATA = register("alcohol_consume_data", AlcoholicDrinkDataSerialization.CODEC, AlcoholicDrinkDataSerialization.PACKET_CODEC);
	ComponentType<CocktailRecipe> HELD_RECIPE = register("held_cocktail_recipe", CocktailRecipe.CODEC.codec(), CocktailRecipe.PACKET_CODEC);
	ComponentType<CocktailShakerInventory> INVENTORY = register("cocktail_shaker_inventory", CocktailShakerInventory.CODEC,CocktailShakerInventory.PACKET_CODEC);
	ComponentType<AlcoholCup> CUP = register("alcohol_cup",AlcoholCup.CODEC,AlcoholCup.PACKET_CODEC);


	static <T> ComponentType<T> register(String id, ComponentType<T> componentType){
		return Registry.register(Registries.DATA_COMPONENT_TYPE, Identifier.of(BrewersDelight.MOD_ID, id), componentType);
	}
	static <T> ComponentType<T> register(String id, Codec<T> codec, PacketCodec<? super RegistryByteBuf, T> packetCodec){
		return register(id, ComponentType.<T>builder().codec(codec).packetCodec(packetCodec).cache().build());
	}
	static ComponentType<Integer> registerInteger(String id, int minInclusive, int maxInclusive){
		return register(id, Codecs.rangedInt(minInclusive,maxInclusive),PacketCodecs.INTEGER);
	}

	static void init(){}
}
