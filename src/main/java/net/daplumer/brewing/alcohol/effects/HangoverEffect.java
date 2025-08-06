package net.daplumer.brewing.alcohol.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public class HangoverEffect implements Comparable<HangoverEffect>{
    private int timeUntilActivation;
    private final int duration;
    private final AlcoholHalfEffect effect;
    public int getActivationTime(){
        return timeUntilActivation;
    }
    public int getDuration(){
        return duration;
    }
    public AlcoholHalfEffect getEffect(){
        return effect;
    }
    public HangoverEffect tick(){
        timeUntilActivation --;
        return this;
    }


    public HangoverEffect(int duration, AlcoholHalfEffect effect) {
        this.timeUntilActivation = duration;
        this.duration = duration;
        this.effect = effect;
    }
    private HangoverEffect(int timeUntilActivation, int duration, AlcoholHalfEffect effect
    ){
        this.timeUntilActivation = timeUntilActivation;
        this.duration = duration;
        this.effect = effect;
    }
    public boolean applyEffect(LivingEntity user){
        return effect.applyEffect(duration, user);
    }
    public static final Codec<HangoverEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("activation_time").forGetter(HangoverEffect::getActivationTime),
            Codecs.POSITIVE_INT.fieldOf("duration").forGetter(HangoverEffect::getDuration),
            AlcoholHalfEffect.CODEC.fieldOf("effect").forGetter(HangoverEffect::getEffect)
    ).apply(instance, HangoverEffect::new));
    @Override
    public int compareTo(@NotNull HangoverEffect o) {
        return Integer.compare(timeUntilActivation, o.timeUntilActivation);
    }
}
