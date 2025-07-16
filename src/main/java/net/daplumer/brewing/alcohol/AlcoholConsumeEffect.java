package net.daplumer.brewing.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.effects.Effects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public record AlcoholConsumeEffect(int level) implements ConsumeEffect {
    public static final int MAX_TIPSY_VALUE = 3;
    public static final int MINUTE = 1200;
    public static final MapCodec<AlcoholConsumeEffect> CODEC = Codec.INT.xmap(AlcoholConsumeEffect::new, AlcoholConsumeEffect::level).fieldOf("alcohol");
    public static final Type<AlcoholConsumeEffect> TYPE = Registry.register(Registries.CONSUME_EFFECT_TYPE,
            Identifier.of(Brewing.MOD_ID, "alcohol"),
            new Type<>(CODEC, PacketCodecs.registryCodec(CODEC.codec()))
    );
    @Override
    public Type<? extends ConsumeEffect> getType() {
        return TYPE;
    }

    @Override
    public boolean onConsume(World world, ItemStack stack, LivingEntity user) {
        if(world.isClient) return false;
        if(user.hasStatusEffect(StatusEffects.NAUSEA)){
            user.getStatusEffect(StatusEffects.NAUSEA).mapDuration(val -> val + 2* MINUTE *level);
            return true;
        }
        if(user.hasStatusEffect(Effects.TIPSY_EFFECT)){
            StatusEffectInstance instance = user.getStatusEffect(Effects.TIPSY_EFFECT);
            int amplifier = instance.getAmplifier();
            if((amplifier + level + 1) > MAX_TIPSY_VALUE){
                user.removeStatusEffect(Effects.TIPSY_EFFECT);
                user.addStatusEffect(new StatusEffectInstance(Effects.DRUNK_EFFECT, 5 * MINUTE, level + amplifier - MAX_TIPSY_VALUE));
                return true;
            }
            user.setStatusEffect(new StatusEffectInstance(Effects.TIPSY_EFFECT, instance.getDuration() + MINUTE * 2 * level,amplifier + level), user);
            return true;
        }
        if(user.hasStatusEffect(Effects.DRUNK_EFFECT)){
            StatusEffectInstance instance = user.getStatusEffect(Effects.DRUNK_EFFECT);
            user.setStatusEffect( new StatusEffectInstance(Effects.DRUNK_EFFECT, instance.getDuration() + MINUTE*level,instance.getAmplifier() + ((level+1)/2)),user);
            return true;
        }
        if(level <= MAX_TIPSY_VALUE){
            user.addStatusEffect(new StatusEffectInstance(Effects.TIPSY_EFFECT, 5*MINUTE, level - 1));
        } else {
            user.addStatusEffect(new StatusEffectInstance(Effects.DRUNK_EFFECT, 5*MINUTE, level - 1 - MAX_TIPSY_VALUE));
        }
        return true;
    }
    public static void initialize(){

    }
}
