package net.daplumer.brewing.datagen.tools;

import com.mojang.datafixers.util.Either;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryOwner;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.daplumer.brewing.alcohol.AlcoholDynamicRegistry.REGISTRY_KEY;

/**
 * A collection to put registered alcoholic drinks for use in other recipe generators
 */
public record AlcoholicDrinkCollection(RegistryWrapper<AlcoholicDrinkData> registry, Map<Identifier, AlcoholicDrinkData> set) implements RegistryEntryOwner<AlcoholicDrinkData>{
	public RegistryEntry<AlcoholicDrinkData> getDrinkEntry(Identifier id){
		return getDrink(id).toRegistryEntry(this);
	}
	public AlcoholicDrinkData getDrink(Identifier id){
		return registry.getOptional(RegistryKey.of(REGISTRY_KEY, id)).map(RegistryEntry::value)
				.orElseGet(() -> set.get(id));
	}
	void addEntries(Collection<AlcoholicDrinkData> data){
		set.putAll(data.stream().collect(Collectors.<AlcoholicDrinkData,Identifier,AlcoholicDrinkData>toMap(AlcoholicDrinkData::id, Function.identity())));
	}
	public AlcoholicDrinkCollection(FabricDataGenerator generator){
		this(generator.getRegistries().getNow(null).getOrThrow(REGISTRY_KEY), new HashMap<>());
	}
	public boolean contains(Identifier id){
		return registry.getOptional(RegistryKey.of(REGISTRY_KEY,id)).isPresent() || set.containsKey(id);
	}
}
