package net.daplumer.fermenters_delight.alcohol.serialization;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryElementCodec;
import net.minecraft.registry.entry.RegistryEntry;

public class AlcoholDynamicRegistry {
    private AlcoholDynamicRegistry(){}
    public static Codec<AlcoholicDrinkData> ENTRY_CODEC;
    public static Codec<ItemStack> ITEM_STACK_CODEC;
    public static final RegistryKey<Registry<AlcoholicDrinkData>> REGISTRY_KEY = RegistryKey.ofRegistry(AlcoholicDrinkDataSerialization.IDENTIFIER);
    public static void register(Registerable<AlcoholicDrinkData> registerable, AlcoholicDrinkData data){
        registerable.register(RegistryKey.of(REGISTRY_KEY, data.id()), data);
    }
    public static void initialize(){
        ENTRY_CODEC = RegistryElementCodec.of(AlcoholDynamicRegistry.REGISTRY_KEY,AlcoholicDrinkData.CODEC.codec()).xmap(RegistryEntry::value, RegistryEntry::of);
        ENTRY_CODEC = Codec.withAlternative(ENTRY_CODEC, AlcoholicDrinkData.CODEC.codec());
        ITEM_STACK_CODEC  =
                ENTRY_CODEC.flatComapMap(
                        AlcoholicDrink::ofData,
                        stack -> stack.contains(FermentersDelightComponentTypes.CONSUME_DATA)? DataResult.success(stack.get(FermentersDelightComponentTypes.CONSUME_DATA)):DataResult.error(()->"alcoholicDrinkConsumeDataExpected")
                );


    }

}
