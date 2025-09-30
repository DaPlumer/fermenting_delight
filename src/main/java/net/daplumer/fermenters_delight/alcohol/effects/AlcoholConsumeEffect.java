package net.daplumer.fermenters_delight.alcohol.effects;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholDrinker;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public enum AlcoholConsumeEffect implements ConsumeEffect {
    INSTANCE;
    public static final MapCodec<AlcoholConsumeEffect> CODEC = MapCodec.unit(INSTANCE);
    public static final PacketCodec<RegistryByteBuf, AlcoholConsumeEffect> PACKET_CODEC = PacketCodec.unit(INSTANCE);
    public static final Type<AlcoholConsumeEffect> TYPE = Registry.register(Registries.CONSUME_EFFECT_TYPE, Identifier.of(FermentersDelight.MOD_ID, "alcohol_consume_effect_type"), new Type<>(CODEC,PACKET_CODEC));

    @Override
    public Type<? extends ConsumeEffect> getType() {return TYPE;}

    @Override
    public boolean onConsume(World world, ItemStack stack, LivingEntity user) {

        if(user instanceof PlayerEntity player && stack.contains(FermentersDelightComponentTypes.CONSUME_DATA)){
            if(player instanceof AlcoholDrinker drinker){
                AlcoholicDrinkData data = stack.get(FermentersDelightComponentTypes.CONSUME_DATA);
                if (data == null) return false;
                if(data.consumeEffect().instanceEffect().applyEffect(AlcoholEffectContext.of(data.consumeEffect().duration(), player))){
                    if(data.consumeEffect().hasHangover()) drinker.addAlcoholEffect(data.consumeEffect().createHangoverEffect());
                    return true;
                }
            }
        }
        return false;
    }
    public static void initialize() {
    }

}
