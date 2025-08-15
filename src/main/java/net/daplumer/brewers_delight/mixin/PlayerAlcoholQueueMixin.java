package net.daplumer.brewers_delight.mixin;

import com.mojang.serialization.Codec;
import net.daplumer.brewers_delight.alcohol.AlcoholDrinker;
import net.daplumer.brewers_delight.alcohol.effects.HangoverEffect;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.PriorityQueue;

@Mixin(PlayerEntity.class)
public abstract class PlayerAlcoholQueueMixin extends LivingEntity implements AlcoholDrinker {

    @Shadow public abstract void tick();

    protected PlayerAlcoholQueueMixin(EntityType<? extends LivingEntity> entityType, World world) {
        super(entityType, world);
    }

    @Unique
    public PriorityQueue<HangoverEffect> alcoholEffects = new PriorityQueue<>();

    @Inject(method = "writeCustomData", at = @At("TAIL"))
    void writeInjection(WriteView view, CallbackInfo ci){
        view.put("future_hangover_effects", Codec.list(HangoverEffect.CODEC),
                alcoholEffects.stream().toList()
        );
    }
    @Inject(method = "readCustomData", at = @At("TAIL"))
    void readInjection(ReadView view, CallbackInfo ci){
        alcoholEffects = new PriorityQueue<>(new HashSet<>(view.read("future_hangover_effects",
                        Codec.list(HangoverEffect.CODEC))
                .orElse(new ArrayList<>()))
        );
    }
    @Unique
    public void addAlcoholEffect(HangoverEffect effect){
        alcoholEffects.add(effect);
    }
    @Inject(method = "tick", at = @At("TAIL"))
    void tickInjection(CallbackInfo ci){
        alcoholEffects.forEach(HangoverEffect::tick);
        if(!alcoholEffects.isEmpty()){
            HangoverEffect effect = alcoholEffects.peek();
            if(effect.getActivationTime() <= 0) alcoholEffects.remove().applyEffect((PlayerEntity)(Object) this);
        }
    }
}
