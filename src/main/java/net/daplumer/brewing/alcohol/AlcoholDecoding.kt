package net.daplumer.brewing.alcohol

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.component.type.ConsumableComponent
import net.minecraft.component.type.FoodComponent
import net.minecraft.item.Item
import net.minecraft.item.Item.Settings
import net.minecraft.item.Items
import net.minecraft.network.RegistryByteBuf
import net.minecraft.network.codec.PacketCodec
import net.minecraft.network.codec.PacketCodecs
import net.minecraft.registry.Registries
import net.minecraft.registry.Registry
import net.minecraft.registry.RegistryKey
import net.minecraft.registry.RegistryKeys
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.sound.SoundEvent
import net.minecraft.sound.SoundEvents
import net.minecraft.util.Identifier
import net.minecraft.util.dynamic.Codecs

data class DrinkComponents(
    val nourishment:Int,
    val saturation:Float,
    val effect: AlcoholEffect,
    val drinkSound:RegistryEntry<SoundEvent>
)
data class AlcoholicDrinkPair(val alcoholic:AlcoholicDrink, val virgin:AlcoholicDrink?)
data class AlcoholicDrinkData(
    val drinkComponents: DrinkComponents,
    val hasVirginDrink:Boolean,
    val ID:Identifier,

){
    fun register():AlcoholicDrinkPair{
        val virginID = ID.withPrefixedPath("virgin_")
        val settings = Settings()
        val virginSettings = Settings()
        settings.maxCount(1).useRemainder(Items.GLASS_BOTTLE).recipeRemainder(Items.GLASS_BOTTLE)
        settings.registryKey(RegistryKey.of(RegistryKeys.ITEM,ID))
        settings.food(FoodComponent(drinkComponents.nourishment,drinkComponents.saturation, true),
            ConsumableComponent.builder().sound(drinkComponents.drinkSound).consumeEffect(drinkComponents.effect).build())
        virginSettings.maxCount(1).useRemainder(Items.GLASS_BOTTLE).recipeRemainder(Items.GLASS_BOTTLE)
        virginSettings.registryKey(RegistryKey.of(RegistryKeys.ITEM,virginID))
        virginSettings.food(FoodComponent(drinkComponents.nourishment,drinkComponents.saturation,true),
            ConsumableComponent.builder().sound(drinkComponents.drinkSound).build())
        return AlcoholicDrinkPair(Registry.register(Registries.ITEM, ID, AlcoholicDrink(settings)),if(hasVirginDrink) Registry.register(Registries.ITEM,virginID,AlcoholicDrink(virginSettings)) else null);


    }
    fun getPair() = if (Registries.ITEM.containsId(ID)) AlcoholicDrinkPair(Registries.ITEM.get(ID) as AlcoholicDrink, Registries.ITEM.getOptionalValue(ID.withPrefixedPath("virgin_")).orElse(null) as AlcoholicDrink) else null
    fun getOrCreatePair() = getPair()?:register()
    fun disablePair():AlcoholicDrinkPair?{
        val pair:AlcoholicDrinkPair? = getPair()
        pair?.alcoholic?.disable()
        pair?.virgin?.disable()
        return pair
    }
    fun enableOrCreatePair():AlcoholicDrinkPair{
        val pair:AlcoholicDrinkPair = getOrCreatePair()
        pair.alcoholic.enable()
        pair.virgin?.enable()
        return pair
    }
}
val DrinkComponentsCodec:MapCodec<DrinkComponents> = RecordCodecBuilder.mapCodec { it.group(
    Codecs.POSITIVE_INT.optionalFieldOf("nourishment",0).forGetter(DrinkComponents::nourishment),
    Codecs.POSITIVE_FLOAT.optionalFieldOf("saturation", 0F).forGetter(DrinkComponents::saturation),
    AlcoholEffect.CODEC.fieldOf("effects").forGetter(DrinkComponents::effect),
    SoundEvent.ENTRY_CODEC.optionalFieldOf("drink_sound", SoundEvents.ENTITY_GENERIC_DRINK).forGetter(DrinkComponents::drinkSound)
).apply(it) {a,b,c,d -> DrinkComponents(a,b,c,d)  } }
val CocktailDataCodec:MapCodec<AlcoholicDrinkData> = RecordCodecBuilder.mapCodec { it.group(
    DrinkComponentsCodec.fieldOf("drink_data").forGetter(AlcoholicDrinkData::drinkComponents),
    Codec.BOOL.optionalFieldOf("include_virgin_drink",true).forGetter(AlcoholicDrinkData::hasVirginDrink),
    Identifier.CODEC.fieldOf("id").forGetter(AlcoholicDrinkData::ID)
).apply(it){ a, b, c -> AlcoholicDrinkData(a, b, c)} }.fieldOf("alcohol")
fun initialize(){}