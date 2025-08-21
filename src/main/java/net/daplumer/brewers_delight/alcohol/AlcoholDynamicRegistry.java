package net.daplumer.brewers_delight.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.ModDataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryElementCodec;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class AlcoholDynamicRegistry {
    private AlcoholDynamicRegistry(){}
    public static Codec<AlcoholicDrinkData> ENTRY_CODEC;
    public static Codec<ItemStack> ITEM_STACK_CODEC;
    public static final RegistryKey<Registry<AlcoholicDrinkData>> REGISTRY_KEY = RegistryKey.ofRegistry(Identifier.of(BrewersDelight.MOD_ID, "alcohols"));
    public static void register(Registerable<AlcoholicDrinkData> registerable, AlcoholicDrinkData data){
        registerable.register(RegistryKey.of(REGISTRY_KEY, data.id()), data);
    }
    public static void initialize(){
        ENTRY_CODEC = RegistryElementCodec.of(AlcoholDynamicRegistry.REGISTRY_KEY,AlcoholicDrinkData.CODEC.codec()).xmap(RegistryEntry::value, RegistryEntry::of);
        ENTRY_CODEC = Codec.withAlternative(ENTRY_CODEC, AlcoholicDrinkData.CODEC.codec());
        ITEM_STACK_CODEC  =
                ENTRY_CODEC.flatComapMap(
                        AlcoholicDrink::ofData,
                        stack -> stack.contains(ModDataComponentTypes.CONSUME_DATA)? DataResult.success(stack.get(ModDataComponentTypes.CONSUME_DATA)):DataResult.error(()->"alcoholicDrinkConsumeDataExpected")
                );


    }

}
