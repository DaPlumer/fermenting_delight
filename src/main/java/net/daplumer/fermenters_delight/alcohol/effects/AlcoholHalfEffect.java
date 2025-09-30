package net.daplumer.fermenters_delight.alcohol.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.alcohol.effects.custom.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.SimpleRegistry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringHelper;

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static net.daplumer.fermenters_delight.FermentersDelight.id;

public interface AlcoholHalfEffect {
    RegistryKey<Registry<Serializer<?>>> REGISTRY_KEY = RegistryKey.ofRegistry(id("alcohol_half_effects"));
    Registry<Serializer<?>> REGISTRY = new SimpleRegistry<>(REGISTRY_KEY, Lifecycle.stable());

    Codec<AlcoholHalfEffect> CODEC = REGISTRY.getCodec().dispatch(AlcoholHalfEffect::getSerializer, Serializer::mapCodec);
    PacketCodec<RegistryByteBuf, AlcoholHalfEffect> PACKET_CODEC = PacketCodecs.registryCodec(REGISTRY.getCodec()).dispatch(AlcoholHalfEffect::getSerializer, Serializer::packetCodec);

    record Serializer<T extends AlcoholHalfEffect>(MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){}

    Serializer<? extends AlcoholHalfEffect> getSerializer();
    default List<MutableText> getIndentedTexts(){return getTooltipText().stream().map(AlcoholHalfEffect::indented).toList();}
    static MutableText ofTicks(int ticks){
        return Text.literal(
                Pattern.compile("[1-9][0-9]?:?0*|0$", Pattern.MULTILINE|Pattern.DOTALL).matcher(
                StringHelper.formatTicks(
                        ticks,
                        MinecraftClient.getInstance().world == null?20: MinecraftClient.getInstance().world.getTickManager().getTickRate()
                )).results().map(MatchResult::group).collect(Collectors.joining())
        );
    }

    /**
     *
     * @param context data for applying the alcoholEffect
     * @return if the effect was successfully applied
     */
    boolean applyEffect(AlcoholEffectContext context);
    List<MutableText> getTooltipText();
    static <T extends AlcoholHalfEffect> Serializer<T> register(Identifier id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
        return Registry.register(REGISTRY, id, new Serializer<>(mapCodec,packetCodec));
    }
    static <T extends AlcoholHalfEffect> Serializer<T> register(String id, MapCodec<T> mapCodec, PacketCodec<RegistryByteBuf, T> packetCodec){
        return register(id(id),mapCodec,packetCodec);
    }
    static void initialize(){AlcoholEffectPredicate.initialize();}

    static MutableText leveled(int level){return Text.translatable("enchantment.level." + (level + 1));}
    static MutableText translatable(String key, Object... args){return Text.translatable("alcohol_effect." + key, args);}
    static MutableText indented(Text text){return Text.literal("    ").append(text);}

    Serializer<NullEffect> NULL_EFFECT = register("null_effect", NullEffect.CODEC, NullEffect.PACKET_CODEC);
    Serializer<MultiEffect> MULTIPLE = register("multiple", MultiEffect.CODEC, MultiEffect.PACKET_CODEC);
    Serializer<StatusEffectEffect> STATUS_EFFECT = register("status_effect", StatusEffectEffect.CODEC, StatusEffectEffect.PACKET_CODEC);
    Serializer<ShortTeleportEffect> SHORT_TELEPORT = register("short_teleport", ShortTeleportEffect.CODEC, ShortTeleportEffect.PACKET_CODEC);
    Serializer<PestilenceEffect> PESTILENCE = register("pestilence", PestilenceEffect.CODEC, PestilenceEffect.PACKET_CODEC);
    Serializer<NearbyPiglinAngerEffect> PIGLIN_ANGERING = register("piglin_angering", NearbyPiglinAngerEffect.CODEC, NearbyPiglinAngerEffect.PACKET_CODEC);
    Serializer<IgnitionEffect> IGNITION = register("ignition", IgnitionEffect.CODEC, IgnitionEffect.PACKET_CODEC);
    Serializer<PredicatedEffect> PREDICATED = register("predicated", PredicatedEffect.CODEC, PredicatedEffect.PACKET_CODEC);
    Serializer<RandomEffect> RANDOM = register("random", RandomEffect.CODEC, RandomEffect.PACKET_CODEC);
    Serializer<AccelerateEffect> ACCELERATE = register("accelerate", AccelerateEffect.CODEC, AccelerateEffect.PACKET_CODEC);
    Serializer<DeathEffect> DEATH = register("death", DeathEffect.CODEC, DeathEffect.PACKET_CODEC);
    Serializer<GameCrashEffect> CRASH = register("crash", GameCrashEffect.CODEC, GameCrashEffect.PACKET_CODEC);
    Serializer<NearbyEntityStatusEffectEffect> NEARBY_STATUS_EFFECT = register("nearby", NearbyEntityStatusEffectEffect.CODEC, NearbyEntityStatusEffectEffect.PACKET_CODEC);
    Serializer<InsomniaEffect> INSOMNIA = register("insomnia", InsomniaEffect.CODEC, InsomniaEffect.PACKET_CODEC);
    Serializer<TrollEffect> TROLL = registerInstance("troll",TrollEffect.INSTANCE);

    static <T extends AlcoholHalfEffect> Serializer<T> registerInstance(String name, T instance){
        return register(name, MapCodec.unit(instance), PacketCodec.unit(instance));
    }
}
