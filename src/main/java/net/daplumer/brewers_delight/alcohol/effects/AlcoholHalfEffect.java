package net.daplumer.brewers_delight.alcohol.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.effects.custom.*;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public interface AlcoholHalfEffect {
    RegistryKey<Registry<Serializer<?>>> REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(BrewersDelight.MOD_ID, "alcohol_half_effects"));
    Registry<Serializer<?>> REGISTRY = new SimpleRegistry<>(REGISTRY_KEY, Lifecycle.stable());

    Codec<AlcoholHalfEffect> CODEC = REGISTRY.getCodec().dispatch(AlcoholHalfEffect::getSerializer, Serializer::mapCodec);
    PacketCodec<RegistryByteBuf, AlcoholHalfEffect> PACKET_CODEC = PacketCodecs.registryCodec(REGISTRY.getCodec()).dispatch(AlcoholHalfEffect::getSerializer, Serializer::packetCodec);

    record Serializer<T extends AlcoholHalfEffect>(MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){}

    Serializer<? extends AlcoholHalfEffect> getSerializer();

    /**
     *
     * @param context data for applying the alcoholEffect
     * @return if the effect was successfully applied
     */
    boolean applyEffect(AlcoholEffectContext context);
    List<Text> getTooltipText();
    static <T extends AlcoholHalfEffect> Serializer<T> register(Identifier id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
        return Registry.register(REGISTRY, id, new Serializer<>(mapCodec,packetCodec));
    }
    static <T extends AlcoholHalfEffect> Serializer<T> register(String id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
        return register(Identifier.of(BrewersDelight.MOD_ID, id),mapCodec,packetCodec);
    }
    static void initialize(){
        DefaultHangoverEffect.initialize();
        MultiEffect.initialize();
        NullEffect.initialize();
        StatusEffectEffect.initialize();
        StatusEffectEffect.initialize();
    }
    Serializer<NullEffect> NULL = register("null", NullEffect.CODEC, NullEffect.PACKET_CODEC);
    Serializer<MultiEffect> MULTIPLE = register("multiple", MultiEffect.CODEC, MultiEffect.PACKET_CODEC);
    Serializer<DefaultHangoverEffect> DEFAULT_HANGOVER = register("default_hangover", DefaultHangoverEffect.CODEC, DefaultHangoverEffect.PACKET_CODEC);
    Serializer<StatusEffectEffect> STATUS_EFFECT = register("status_effect", StatusEffectEffect.CODEC, StatusEffectEffect.PACKET_CODEC);
    Serializer<ShortTeleportEffect> SHORT_TELEPORT = register("short_teleport", ShortTeleportEffect.CODEC, ShortTeleportEffect.PACKET_CODEC);
    Serializer<PestilenceEffect> PESTILENCE = register("pestilence", PestilenceEffect.CODEC, PestilenceEffect.PACKET_CODEC);
    Serializer<NearbyPiglinAngerEffect> PIGLIN_ANGERING = register("piglin_angering", NearbyPiglinAngerEffect.CODEC, NearbyPiglinAngerEffect.PACKET_CODEC);
    Serializer<IgnitionEffect> IGNITION = register("ignition", IgnitionEffect.CODEC, IgnitionEffect.PACKET_CODEC);
    Serializer<PredicatedEffect> PREDICATED = register("predicated", PredicatedEffect.CODEC, PredicatedEffect.PACKET_CODEC);
    Serializer<RandomEffect> RANDOM = register("random", RandomEffect.CODEC, RandomEffect.PACKET_CODEC);

}
