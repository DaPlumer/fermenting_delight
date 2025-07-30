package net.daplumer.brewing.mixin;

import com.mojang.serialization.Codec;
import net.daplumer.brewing.alcohol.AlcoholEffect;
import net.daplumer.brewing.alcohol.AlcoholEffect.TimedAlcoholEffect;
import net.daplumer.brewing.utils.AlcoholDrinker;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;

@Mixin(PlayerEntity.class)
public abstract class PlayerAlcoholQueueMixin extends LivingEntity implements AlcoholDrinker {

    protected PlayerAlcoholQueueMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Unique
    public PriorityQueue<TimedAlcoholEffect> alcoholEffects = new PriorityQueue<>();

    @Inject(method = "writeCustomData", at = @At("TAIL"))
    void writeInjection(WriteView view, CallbackInfo ci){
        view.put("future_hangover_effects", Codec.list(TimedAlcoholEffect.CODEC.codec()),
                alcoholEffects.stream()
                        .map(effect -> new TimedAlcoholEffect(
                                effect.effect(),
                                effect.activationTime() - getWorld().getTime()
                                )
                        ).toList()
        );
    }
    @Inject(method = "readCustomData", at = @At("TAIL"))
    void readInjection(ReadView view, CallbackInfo ci){
        alcoholEffects = new PriorityQueue<>(new HashSet<>(view.read("future_hangover_effects",
                        Codec.list(TimedAlcoholEffect.CODEC.codec()))
                .orElse(new ArrayList<>()))
        );
    }
    @Unique
    public void addAlcoholEffect(AlcoholEffect effect){
        alcoholEffects.add(new TimedAlcoholEffect(effect,effect.getDuration() + getWorld().getTime()));
    }
    @Inject(method = "tick", at = @At("TAIL"))
    void tickInjection(CallbackInfo ci){
        if(!alcoholEffects.isEmpty()){
            TimedAlcoholEffect effect = alcoholEffects.peek();
            if(effect.activationTime() <= getWorld().getTime()) alcoholEffects.remove().effect().applyHangoverEffect(getWorld(),effect.effect().getDuration(),this);
        }
    }
}
