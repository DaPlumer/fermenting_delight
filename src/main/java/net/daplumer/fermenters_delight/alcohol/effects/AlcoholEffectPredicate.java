package net.daplumer.fermenters_delight.alcohol.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.function.Predicate;

public interface AlcoholEffectPredicate extends Predicate<AlcoholEffectContext>{
	RegistryKey<Registry<AlcoholEffectPredicate.Serializer<?>>> REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(FermentersDelight.MOD_ID, "alcohol_effect_predicate"));
	Registry<AlcoholEffectPredicate.Serializer<?>> REGISTRY = new SimpleRegistry<>(REGISTRY_KEY, Lifecycle.stable());
	Codec<AlcoholEffectPredicate> CODEC = REGISTRY.getCodec().dispatch(AlcoholEffectPredicate::getSerializer, Serializer::codec);
	PacketCodec<RegistryByteBuf, AlcoholEffectPredicate> PACKET_CODEC = PacketCodecs.registryCodec(REGISTRY.getCodec()).dispatch(AlcoholEffectPredicate::getSerializer, AlcoholEffectPredicate.Serializer::packetCodec);

	AlcoholEffectPredicate.Serializer<?> getSerializer();

	record Serializer<T extends AlcoholEffectPredicate>(MapCodec<T> codec, PacketCodec<RegistryByteBuf, T> packetCodec){}
	static <T extends AlcoholEffectPredicate> AlcoholEffectPredicate.Serializer<T> register(Identifier id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
		return Registry.register(REGISTRY, id, new AlcoholEffectPredicate.Serializer<>(mapCodec,packetCodec));
	}
	static <T extends AlcoholEffectPredicate> AlcoholEffectPredicate.Serializer<T> register(String id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
		return register(Identifier.of(FermentersDelight.MOD_ID, id),mapCodec,packetCodec);
	}
	List<MutableText> getTooltipText();
	default List<MutableText> getIndentedTooltip(){
		return getTooltipText().stream().map(AlcoholHalfEffect::indented).toList();
	}
	static MutableText translatable(String key, Object... args){return Text.translatable("alcohol_effect.predicate." + key, args);}

	AlcoholEffectPredicate.Serializer<PredicateImplies> IMPLIES = register("implies", PredicateImplies.CODEC, PredicateImplies.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<NOTPredicate> NOT = register("not", NOTPredicate.CODEC, NOTPredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<XORPredicate> XOR = register("xor", XORPredicate.CODEC, XORPredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<ANDPredicate> AND = register("and", ANDPredicate.CODEC, ANDPredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<ORPredicate> OR = register("or", ORPredicate.CODEC, ORPredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<AnyTruePredicate> ANY = register("any_true", AnyTruePredicate.CODEC, AnyTruePredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<AllTruePredicate> ALL = register("all_true", AllTruePredicate.CODEC, AllTruePredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<RandomChancePredicate> RANDOM = register("random", RandomChancePredicate.CODEC, RandomChancePredicate.PACKET_CODEC);
	AlcoholEffectPredicate.Serializer<DayTimePredicate> TIME_OF_DAY = register("time_of_day", DayTimePredicate.CODEC, DayTimePredicate.PACKET_CODEC);
	static void initialize(){
	}
}
