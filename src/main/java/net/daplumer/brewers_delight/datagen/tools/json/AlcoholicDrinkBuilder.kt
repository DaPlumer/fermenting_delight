package net.daplumer.brewers_delight.datagen.tools.json

import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeData
import net.daplumer.brewers_delight.alcohol.effects.AlcoholHalfEffect
import net.daplumer.brewers_delight.alcohol.ordering.AlcoholicDataOrderInfo
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.sound.SoundEvent
import net.minecraft.sound.SoundEvents
import net.minecraft.util.Identifier
import java.util.Optional.ofNullable

class AlcoholicDrinkBuilder private constructor(private val consumeData: AlcoholConsumeData, private val cup: AlcoholCup) {
    private var nutrition: Int? = null
    private var saturation: Float? = null
    private var modelId: Identifier? = null
    private var drinkSound: RegistryEntry<SoundEvent>? = null
    private var goesBefore: Identifier? = null;
    private var goesAfter: Identifier? = null;
    fun unordered() = goesAfter?.let {false}?:goesBefore?.let { false }?:true
    fun goesBefore(id:Identifier): AlcoholicDrinkBuilder { // left of id
        goesAfter?.let {goesAfter = null}
        goesBefore = id
        return this
    }
    fun goesAfter(id:Identifier): AlcoholicDrinkBuilder { // right of id
        goesBefore?.let {goesBefore = null}
        goesAfter = id
        return this
    }
    fun afterCocktail(id:Identifier) = goesAfter(AlcoholicDrinkDataProvider.virgin(id))
    fun nutrition(nutrition: Int): AlcoholicDrinkBuilder {
        this.nutrition = nutrition
        return this
    }

    fun saturation(saturation: Float): AlcoholicDrinkBuilder {
        this.saturation = saturation
        return this
    }

    fun drinkSound(drinkSound: RegistryEntry<SoundEvent>?): AlcoholicDrinkBuilder {
        this.drinkSound = drinkSound
        return this
    }

    fun food(nutrition: Int?, saturation: Float?): AlcoholicDrinkBuilder {
        this.nutrition = nutrition
        this.saturation = saturation
        return this
    }

    fun modelId(identifier: Identifier?): AlcoholicDrinkBuilder {
        this.modelId = identifier
        return this
    }

    fun build(id: Identifier): AlcoholicDrinkData {
        return AlcoholicDrinkData(
            id,modelId?:id, consumeData,
            nutrition?:0,
            saturation?:0f,
            drinkSound?:SoundEvents.ENTITY_GENERIC_DRINK,
            AlcoholicDataOrderInfo(ofNullable(goesBefore.takeUnless { it == id }), ofNullable(goesAfter.takeUnless { it == id })),
            cup
        )
    }

    fun virginVersion(): AlcoholicDrinkBuilder {
        return AlcoholicDrinkBuilder(AlcoholConsumeData.DEFAULT, cup).food(nutrition, saturation).drinkSound(drinkSound)
            .modelId(modelId)
    }


    companion object {
        @JvmStatic
		fun virgin(cup: AlcoholCup): AlcoholicDrinkBuilder {
            return of(AlcoholConsumeData.DEFAULT, cup)
        }

        @JvmStatic
		fun of(consumeData: AlcoholConsumeData, cup: AlcoholCup): AlcoholicDrinkBuilder {
            return AlcoholicDrinkBuilder(consumeData, cup)
        }

        @JvmStatic
		fun of(
            duration: Int,
            cup: AlcoholCup,
            instanceEffect: AlcoholHalfEffect?,
            hangoverEffect: AlcoholHalfEffect?,
        ): AlcoholicDrinkBuilder {
            return AlcoholicDrinkBuilder(AlcoholConsumeData(duration, instanceEffect, hangoverEffect), cup)
        }
    }
}