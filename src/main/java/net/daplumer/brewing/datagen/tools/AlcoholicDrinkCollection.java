package net.daplumer.brewing.datagen.tools;

import com.mojang.datafixers.util.Either;
import net.daplumer.brewing.alcohol.AlcoholDynamicRegistry;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryOwner;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static net.daplumer.brewing.alcohol.AlcoholDynamicRegistry.REGISTRY_KEY;

/**
 * A collection to put registered alcoholic drinks for use in other recipe generators
 */
public record AlcoholicDrinkCollection(RegistryWrapper<AlcoholicDrinkData> registry, Map<Identifier, AlcoholicDrinkData> set) implements RegistryEntryOwner<AlcoholicDrinkData>{
	public RegistryEntry<AlcoholicDrinkData> getDrink(Identifier id){
		return registry.getOptional(RegistryKey.of(REGISTRY_KEY, id))
				.orElseGet(() -> set.get(id).toRegistryEntry(this));
	}
	void addEntries(Collection<AlcoholicDrinkData> data){
		set.putAll(data.stream().collect(Collectors.<AlcoholicDrinkData,Identifier,AlcoholicDrinkData>toMap(AlcoholicDrinkData::id, Function.identity())));
	}
}
