package net.daplumer.fermenters_delight.alcohol.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.effects.AlcoholConsumeData;
import net.daplumer.fermenters_delight.alcohol.effects.custom.Doom;
import net.daplumer.fermenters_delight.alcohol.effects.custom.NullEffect;
import net.daplumer.fermenters_delight.alcohol.effects.custom.TrollEffect;
import net.daplumer.fermenters_delight.alcohol.ordering.AlcoholicDataOrderInfo;
import net.daplumer.fermenters_delight.datagen.tools.json.AlcoholicDrinkBuilder;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourceReloadListenerKeys;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.metadata.ResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.logging.Level;

public interface AlcoholicDrinkDataSerialization {
	HashMap<Identifier, Integer> ID_TO_ORDINAL = new HashMap<>();
	HashMap<Identifier, DataWithoutId> MAP = new HashMap<>();
	List<AlcoholicDrinkData> HIDDEN_ALCOHOLS = List.of(
		AlcoholicDrinkBuilder.of(
			1,
			AlcoholCup.LARGE_BOTTLE,
			Doom.INSTANCE,
			NullEffect.INSTANCE
		).build(FermentersDelight.id("doom")),
		AlcoholicDrinkBuilder.of(
			1,
			AlcoholCup.WINE_GLASS,
			TrollEffect.INSTANCE,
			NullEffect.INSTANCE
		).build(FermentersDelight.id("femboy_juice"))

	);
	Codec<AlcoholicDrinkData> ENTRY_CODEC = Identifier.CODEC.comapFlatMap(
			id ->{
				try {
					return DataResult.success(AlcoholicDrinkDataSerialization.getData(id));
				} catch (Exception ignored){
					return DataResult.error(() -> "");
				}
			},
			AlcoholicDrinkData::id);
	PacketCodec<RegistryByteBuf, AlcoholicDrinkData> PACKET_CODEC = Identifier.PACKET_CODEC.xmap(AlcoholicDrinkDataSerialization::getData, AlcoholicDrinkData::id).cast();
	Codec<AlcoholicDrinkData> CODEC = Codec.withAlternative(ENTRY_CODEC,AlcoholicDrinkData.CODEC.codec());


	static AlcoholicDrinkData getData(Identifier id){
		if(AlcoholicDrinkData.EMPTY.id() == id) return AlcoholicDrinkData.EMPTY;
		return MAP.containsKey(id)? MAP.get(id).build(id):HIDDEN_ALCOHOLS.stream().filter(it -> it.id() == id).findAny().orElseThrow();
	}
	static void putData(AlcoholicDrinkData data){
		MAP.put(data.id(), AlcoholicDrinkDataSerialization.DataWithoutId.fromData(data));
	}



	Identifier IDENTIFIER = Identifier.of(FermentersDelight.MOD_ID, "alcohols");
	static void initialize(){
		ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(
				new SimpleSynchronousResourceReloadListener() {
					@Override
					public Identifier getFabricId() {
						return IDENTIFIER;
					}

					@Override
					public void reload(ResourceManager manager) {
						MAP.clear();
						putData(AlcoholicDrinkData.EMPTY);
						HIDDEN_ALCOHOLS.forEach(AlcoholicDrinkDataSerialization::putData);
						ID_TO_ORDINAL.clear();
						for(Identifier id:  manager.findResources(IDENTIFIER.getPath(), path -> path.toString().endsWith(".json")).keySet()){
							try{
								Resource resource = manager.getResource(id).orElseThrow();
								id = id.withPath(path -> path.substring(9, path.indexOf('.')));
								MAP.put(id, ResourceMetadata.create(resource.getInputStream()).decode(SERIALIZER).orElseThrow());
								ID_TO_ORDINAL.put(id, ID_TO_ORDINAL.size());
								resource.getInputStream().close();
							} catch(Exception e) {
								FermentersDelight.LOGGER.log(Level.SEVERE, "Error occurred while loading resource json " + id.toString(), e);
							}
						}

					}

					@Override
					public Collection<Identifier> getFabricDependencies() {
						return List.of(ResourceReloadListenerKeys.FUNCTIONS);
					}
				}
		);
	}
	ResourceMetadataSerializer<DataWithoutId> SERIALIZER = new ResourceMetadataSerializer<>("data", DataWithoutId.CODEC.codec());
	record DataWithoutId(Optional<Identifier> modelId, AlcoholConsumeData consumeEffect, int nutrition, float saturation, RegistryEntry<SoundEvent> drinkSound, AlcoholicDataOrderInfo order, AlcoholCup alcoholCup){
		public AlcoholicDrinkData build(Identifier id){
			return new AlcoholicDrinkData(
					id,
					modelId.orElse(id),
					consumeEffect,
					nutrition,
					saturation,
					drinkSound,
					order,
					alcoholCup
			);
		}
		public static DataWithoutId fromData(AlcoholicDrinkData data){
			return new DataWithoutId(
					Optional.of(data.modelId()).filter(Predicate.not(Predicate.isEqual(data.id()))),
					data.consumeEffect(),
					data.nutrition(),
					data.saturation(),
					data.drinkSound(),
					data.order(),
					data.alcoholCup()
			);
		}
		public static final MapCodec<DataWithoutId> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.optionalFieldOf("model_id").forGetter(DataWithoutId::modelId),
				AlcoholConsumeData.CODEC.codec().optionalFieldOf("consume_data", AlcoholConsumeData.DEFAULT).forGetter(DataWithoutId::consumeEffect),
				Codecs.NON_NEGATIVE_INT.optionalFieldOf("nutrition", 0).forGetter(DataWithoutId::nutrition),
				Codecs.NON_NEGATIVE_FLOAT.optionalFieldOf("saturation", 0F).forGetter(DataWithoutId::saturation),
				SoundEvent.CODEC.xmap(RegistryEntry::of, RegistryEntry::value).optionalFieldOf("drink_sound", SoundEvents.ENTITY_GENERIC_DRINK).forGetter(DataWithoutId::drinkSound),
				AlcoholicDataOrderInfo.CODEC.fieldOf("ordering").forGetter(DataWithoutId::order),
				AlcoholCup.CODEC.fieldOf("cup").forGetter(DataWithoutId::alcoholCup)
			).apply(instance, DataWithoutId::new)
		);
	}
}
