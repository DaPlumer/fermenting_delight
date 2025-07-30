package net.daplumer.brewing.datagen.json

import net.daplumer.brewing.alcohol.AlcoholEffect
import net.daplumer.brewing.alcohol.AlcoholicDrinkData
import net.daplumer.brewing.alcohol.DrinkComponents
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.sound.SoundEvent
import net.minecraft.sound.SoundEvents
import net.minecraft.util.Identifier

class AlcoholicDrinkPairBuilder(val ID:Identifier, val effect:AlcoholEffect) {
    private var nourishment:Int? = null
    private var saturation:Float? = null
    private var drinkSound: RegistryEntry<SoundEvent>? = null
    private var hasVirginDrink:Boolean? = null
    fun nourishment(nourishment:Int):AlcoholicDrinkPairBuilder{
        this.nourishment = nourishment
        return this
    }
    fun saturation(saturation:Float):AlcoholicDrinkPairBuilder{
        this.saturation = saturation
        return this
    }
    fun food(nourishment: Int, saturation: Float):AlcoholicDrinkPairBuilder{
        this.nourishment = nourishment
        this.saturation = saturation
        return this
    }
    fun drinkSound(drinkSound:RegistryEntry<SoundEvent>):AlcoholicDrinkPairBuilder{
        this.drinkSound = drinkSound
        return this
    }
    fun hasVirginDrink(bl:Boolean):AlcoholicDrinkPairBuilder{
        this.hasVirginDrink = bl
        return this
    }
    fun toAlcoholData()= AlcoholicDrinkData(DrinkComponents(
        nourishment?:0,
        saturation?:0F,
        effect,
        drinkSound?: SoundEvents.ENTITY_GENERIC_DRINK),
        hasVirginDrink?:true,
        ID
    )
}