package net.daplumer.brewing.alcohol.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.alcohol.AlcoholEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public record MobEffect(int duration, Map<RegistryEntry<StatusEffect>, Integer> preHangoverEffects, Map<RegistryEntry<StatusEffect>, Integer> postHangoverEffects) implements AlcoholEffect {
    public static final MapCodec<MobEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codecs.POSITIVE_INT.fieldOf("duration").forGetter(MobEffect::duration),
            Codecs.strictUnboundedMap(StatusEffect.ENTRY_CODEC, Codecs.NON_NEGATIVE_INT).fieldOf("pre_hanover_effects").forGetter(MobEffect::preHangoverEffects),
            Codecs.strictUnboundedMap(StatusEffect.ENTRY_CODEC, Codecs.NON_NEGATIVE_INT).fieldOf("post_hanover_effects").forGetter(MobEffect::postHangoverEffects)
    ).apply(instance,MobEffect::new));
    public static final PacketCodec<RegistryByteBuf, MobEffect> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT,
            MobEffect::duration,
            PacketCodecs.map(HashMap::new, StatusEffect.ENTRY_PACKET_CODEC, PacketCodecs.VAR_INT),
            MobEffect::preHangoverEffects,
            PacketCodecs.map(HashMap::new, StatusEffect.ENTRY_PACKET_CODEC, PacketCodecs.VAR_INT),
            MobEffect::postHangoverEffects,
            MobEffect::new
    );
    public static final EffectType<MobEffect> MOB_EFFECT = EffectType.register("mob_effect", CODEC, PACKET_CODEC);




    @Override
    public Integer getDuration() {
        return duration;
    }

    @Override
    public boolean applyPreHangoverEffect(World world, Integer duration, LivingEntity user) {
        boolean anyEffectsSucceeded = false;
        for(Map.Entry<RegistryEntry<StatusEffect>, Integer> entry : preHangoverEffects.entrySet()){
            anyEffectsSucceeded |= user.addStatusEffect(new StatusEffectInstance(entry.getKey(), duration, entry.getValue(), true, false));
        }
        return anyEffectsSucceeded;
    }

    @Override
    public void applyHangoverEffect(World world, Integer duration, LivingEntity user) {
        for(Map.Entry<RegistryEntry<StatusEffect>, Integer> entry : postHangoverEffects.entrySet()){
            user.addStatusEffect(new StatusEffectInstance(entry.getKey(), duration, entry.getValue()));
        }
    }

    @Override
    public EffectType<? extends AlcoholEffect> type() {
        return MOB_EFFECT;
    }
    public static void initialize(){

    }
}
