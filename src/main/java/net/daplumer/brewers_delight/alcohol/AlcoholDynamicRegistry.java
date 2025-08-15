package net.daplumer.brewers_delight.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.daplumer.brewers_delight.BrewersDelight;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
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
        DynamicRegistries.registerSynced(REGISTRY_KEY, AlcoholicDrinkData.CODEC.codec(), DynamicRegistries.SyncOption.SKIP_WHEN_EMPTY);
        ENTRY_CODEC = RegistryElementCodec.of(AlcoholDynamicRegistry.REGISTRY_KEY,AlcoholicDrinkData.CODEC.codec()).xmap(RegistryEntry::value, RegistryEntry::of);
        ITEM_STACK_CODEC  =
                ENTRY_CODEC.flatComapMap(
                        AlcoholicDrink::ofData,
                        stack -> stack.contains(AlcoholicDrink.CONSUME_DATA)? DataResult.success(stack.get(AlcoholicDrink.CONSUME_DATA)):DataResult.error(()->"alcoholicDrinkConsumeDataExpected")
                );


    }

}
