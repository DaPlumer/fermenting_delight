package net.daplumer.brewing.datagen.tools;

import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.AlcoholHalfEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public class AlcoholicDrinkBuilder{
	public static AlcoholicDrinkBuilder virgin(){
		return AlcoholicDrinkBuilder.of(AlcoholConsumeData.DEFAULT);
	}
	private final AlcoholConsumeData consumeData;
	private Integer nutrition = null;
	private Float saturation = null;
	private Identifier modelId = null;
	private RegistryEntry<SoundEvent> drinkSound = null;
	public AlcoholicDrinkBuilder nutrition(int nutrition){
		this.nutrition = nutrition;
		return this;
	}
	public AlcoholicDrinkBuilder saturation(float saturation){
		this.saturation = saturation;
		return this;
	}
	public AlcoholicDrinkBuilder drinkSound(RegistryEntry<SoundEvent> drinkSound){
		this.drinkSound = drinkSound;
		return this;
	}
	public AlcoholicDrinkBuilder food(int nutrition, float saturation){
		this.nutrition = nutrition;
		this.saturation = saturation;
		return this;
	}
	public AlcoholicDrinkBuilder modelId(Identifier identifier){
		this.modelId = identifier;
		return this;
	}
	public AlcoholicDrinkData build(Identifier id){
		return new AlcoholicDrinkData(
				id, consumeData,
				nutrition  == null?0:nutrition,
				saturation == null?0:saturation,
				drinkSound == null? SoundEvents.ENTITY_GENERIC_DRINK:drinkSound
		);
	}
	public static AlcoholicDrinkBuilder of(AlcoholConsumeData consumeData){
		return new AlcoholicDrinkBuilder(consumeData);
	}
	public static AlcoholicDrinkBuilder of(int duration, AlcoholHalfEffect instanceEffect, AlcoholHalfEffect hangoverEffect){
		return new AlcoholicDrinkBuilder(new AlcoholConsumeData(duration, instanceEffect, hangoverEffect));
	}
	public AlcoholicDrinkBuilder virginVersion(){
		return new AlcoholicDrinkBuilder(AlcoholConsumeData.DEFAULT).food(nutrition,saturation).drinkSound(drinkSound).modelId(modelId);
	}


	private AlcoholicDrinkBuilder(AlcoholConsumeData consumeData) {
		this.consumeData = consumeData;
	}
}