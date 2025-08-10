package net.daplumer.brewing.datagen.tools

import net.daplumer.brewing.alcohol.AlcoholicDrinkData
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect
import net.minecraft.registry.entry.RegistryEntry
import net.minecraft.sound.SoundEvent
import net.minecraft.sound.SoundEvents
import net.minecraft.util.Identifier

class AlcoholicDrinkBuilder private constructor(private val consumeData: AlcoholConsumeData) {
    private var nutrition: Int? = null
    private var saturation: Float? = null
    private var modelId: Identifier? = null
    private var drinkSound: RegistryEntry<SoundEvent>? = null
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

    fun build(id: Identifier?): AlcoholicDrinkData {
        return AlcoholicDrinkData(
            id,modelId?:id, consumeData,
            nutrition?:0,
            saturation?:0f,
            drinkSound?:SoundEvents.ENTITY_GENERIC_DRINK
        )
    }

    fun virginVersion(): AlcoholicDrinkBuilder {
        return AlcoholicDrinkBuilder(AlcoholConsumeData.DEFAULT).food(nutrition, saturation).drinkSound(drinkSound)
            .modelId(modelId)
    }


    companion object {
        @JvmStatic
		fun virgin(): AlcoholicDrinkBuilder {
            return of(AlcoholConsumeData.DEFAULT)
        }

        @JvmStatic
		fun of(consumeData: AlcoholConsumeData): AlcoholicDrinkBuilder {
            return AlcoholicDrinkBuilder(consumeData)
        }

        @JvmStatic
		fun of(
            duration: Int,
            instanceEffect: AlcoholHalfEffect?,
            hangoverEffect: AlcoholHalfEffect?
        ): AlcoholicDrinkBuilder {
            return AlcoholicDrinkBuilder(AlcoholConsumeData(duration, instanceEffect, hangoverEffect))
        }
    }
}