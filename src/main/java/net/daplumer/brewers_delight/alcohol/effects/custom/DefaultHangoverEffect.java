package net.daplumer.brewers_delight.alcohol.effects.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholEffectContext;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.text.Text;
import net.minecraft.util.dynamic.Codecs;

import java.util.List;

public record DefaultHangoverEffect(int level) implements AlcoholHalfEffect {
    public static DefaultHangoverEffect of(int level){
        return new DefaultHangoverEffect(level);
    }
    public static final MapCodec<DefaultHangoverEffect> CODEC = Codecs.NON_NEGATIVE_INT.xmap(DefaultHangoverEffect::new, DefaultHangoverEffect::level).fieldOf("level");
    public static final PacketCodec<RegistryByteBuf, DefaultHangoverEffect> PACKET_CODEC = PacketCodecs.INTEGER.xmap(DefaultHangoverEffect::new,DefaultHangoverEffect::level).cast();

    @Override
    public Serializer<? extends AlcoholHalfEffect> getSerializer() {
        return DEFAULT_HANGOVER;
    }

    @Override
    public boolean applyEffect(AlcoholEffectContext context) {
        return
                context.user().addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, context.duration(), level))||
                context.user().addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, context.duration(), level))  ||
                context.user().addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, context.duration(), level));
    }

    @Override
    public List<Text> getTooltipText() {
        return List.of(
                Text.translatable("Standard Hangover ").append(Text.translatable("enchantment.level." + (level + 1)))
        );
    }


    public static void initialize(){}
}
