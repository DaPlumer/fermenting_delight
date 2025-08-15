package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;

import java.util.List;

public record StatusEffectEffect(RegistryEntry<StatusEffect> effect, int amplifier) implements AlcoholHalfEffect {
    public static StatusEffectEffect of(RegistryEntry<StatusEffect> effect){
        return new StatusEffectEffect(effect, 0);
    }
    public static StatusEffectEffect of(RegistryEntry<StatusEffect> effect, int amplifier){
        return new StatusEffectEffect(effect, amplifier);
    }
    public static final MapCodec<StatusEffectEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StatusEffect.ENTRY_CODEC.fieldOf("effect").forGetter(StatusEffectEffect::effect),
            Codecs.rangedInt(0,255).optionalFieldOf("amplifier", 0).forGetter(StatusEffectEffect::amplifier)
    ).apply(instance, StatusEffectEffect::new));
    public static final PacketCodec<RegistryByteBuf, StatusEffectEffect> PACKET_CODEC = PacketCodec.tuple(
            StatusEffect.ENTRY_PACKET_CODEC, StatusEffectEffect::effect,
            PacketCodecs.VAR_INT, StatusEffectEffect::amplifier,
            StatusEffectEffect::new
    );

    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return STATUS_EFFECT;
    }

    @Override
    public boolean applyEffect(AlcoholEffectContext context) {
        return context.user().addStatusEffect(new StatusEffectInstance(effect,context.duration(),amplifier));
    }

    @Override
    public List<Text> getTooltipText() {
        MutableText text = Text.translatable(effect.getKey().get().getValue().toTranslationKey("effect")).withColor(effect.value().getColor());
        if (amplifier != 0) text.append(" ").append(Text.translatable("enchantment.level." + (amplifier + 1)));
        return List.of(
                text
        );
    }

    public static void initialize(){}
}
