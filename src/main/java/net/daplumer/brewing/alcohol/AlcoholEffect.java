package net.daplumer.brewing.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.effects.LocalTeleportEffect;
import net.daplumer.brewing.alcohol.effects.MobEffect;
import net.daplumer.brewing.effects.Effects;
import net.daplumer.brewing.utils.AlcoholDrinker;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.item.consume.UseAction;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.*;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;

public interface AlcoholEffect extends ConsumeEffect {
    static void initialize(){
        MobEffect.initialize();
    }
    Codec<AlcoholEffect> CODEC = EffectType.REGISTRY.getCodec().dispatch(AlcoholEffect::type, EffectType::codec);
    PacketCodec<RegistryByteBuf, AlcoholEffect> PACKET_CODEC = PacketCodecs.registryValue(EffectType.REGISTRY_KEY).dispatch(AlcoholEffect::type, EffectType::streamCodec);
    ConsumeEffect.Type<AlcoholEffect> TYPE = Registry.register(Registries.CONSUME_EFFECT_TYPE, Identifier.of(Brewing.MOD_ID, "alcohol_consume_effect"), new Type<>(CODEC.fieldOf("effect"), PACKET_CODEC));

    @Override
    default Type<? extends ConsumeEffect> getType(){
        return TYPE;
    }
    @Override
    default boolean onConsume(World world, ItemStack stack, LivingEntity user){
        if(applyPreHangoverEffect(world, getDuration(), user)){
            //
            if(user instanceof AlcoholDrinker drinker) drinker.addAlcoholEffect(this);
            return true;
        }
        return false;
    }
    Integer getDuration();
    boolean applyPreHangoverEffect(World world, Integer duration, LivingEntity user);
    default void applyHangoverEffect(World world, Integer duration, LivingEntity user){
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, duration, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, 1));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, 1));
    }


    EffectType<? extends AlcoholEffect> type();

    record EffectType<T extends AlcoholEffect>(MapCodec<T> codec, PacketCodec<RegistryByteBuf,T> streamCodec){
        public static final RegistryKey<Registry<EffectType<?>>> REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(Brewing.MOD_ID, "alcohol_effect_type"));
        public static final Registry<EffectType<?>> REGISTRY = new SimpleRegistry<>(REGISTRY_KEY, Lifecycle.stable());

        public static <T extends AlcoholEffect> EffectType<T> register(String id, MapCodec<T> codec, PacketCodec<RegistryByteBuf, T> packetCodec){
            return register(Brewing.MOD_ID, id, codec, packetCodec);
        }

        public static <T extends AlcoholEffect> EffectType<T> register(String namespace, String id, MapCodec<T> codec, PacketCodec<RegistryByteBuf, T> packetCodec){
            return Registry.register(REGISTRY,Identifier.of(namespace,id), new EffectType<>(codec,packetCodec));
        }



    }
    record TimedAlcoholEffect(AlcoholEffect effect, long activationTime) implements Comparable<TimedAlcoholEffect>{
        @Override
        public int compareTo(@NotNull AlcoholEffect.TimedAlcoholEffect o) {
            return Long.compare(activationTime, o.activationTime);
        }
        public static final MapCodec<TimedAlcoholEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                AlcoholEffect.CODEC.fieldOf("effect").forGetter(TimedAlcoholEffect::effect),
                Codec.LONG.fieldOf("activation_time").forGetter(TimedAlcoholEffect::activationTime)
                ).apply(instance,TimedAlcoholEffect::new)
        );
    }
    default Item.Settings createItemSettings(int nutrition, float saturation){
        Item.Settings settings = new Item.Settings().maxCount(1);
        settings.recipeRemainder(Items.GLASS_BOTTLE).useRemainder(Items.GLASS_BOTTLE);
        settings.food(new FoodComponent(nutrition,saturation,true), ConsumableComponent.builder().sound(SoundEvents.ENTITY_GENERIC_DRINK).useAction(UseAction.DRINK).consumeEffect(this).build());
        return settings;
    }
}
