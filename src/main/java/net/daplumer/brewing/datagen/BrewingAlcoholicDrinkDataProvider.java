package net.daplumer.brewing.datagen;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.alcohol.AlcoholicDrinkData;
import net.daplumer.brewing.alcohol.effects.AlcoholConsumeData;
import net.daplumer.brewing.alcohol.effects.custom.DefaultHangoverEffect;
import net.daplumer.brewing.alcohol.effects.custom.ShortTeleportEffect;
import net.daplumer.brewing.alcohol.effects.custom.StatusEffectEffect;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkBuilder;
import net.daplumer.brewing.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.brewing.effects.Effects;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class  BrewingAlcoholicDrinkDataProvider extends AlcoholicDrinkDataProvider {
	public static final Map<Identifier, AlcoholicDrinkData> MAP = new HashMap<>();
	public BrewingAlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
		super(dataOutput, registriesFuture);
	}
	public static final int SECOND = 20;
	public static final int MINUTE = SECOND * 60;

	public static Identifier of(String id){
		return Identifier.of(Brewing.MOD_ID, id);
	}
	public static final Identifier HARD_APPLE_CIDER = of("hard_apple_cider");
	public static final Identifier HARD_CHORUS_CIDER = of("hard_chorus_cider");
	public static final Identifier HARD_GOLDEN_CIDER = of("hard_golden_cider");
	public static final Identifier HARD_SCULK_CIDER = of("hard_sculk_cider");

	public static final Identifier APPLE_CIDER = of("apple_cider");
	public static final Identifier CHORUS_CIDER = of("chorus_cider");
	public static final Identifier GOLDEN_CIDER = of("golden_cider");
	public static final Identifier SCULK_CIDER = of("sculk_cider");

	public static final Identifier GLOWBERRY_WINE = of("glowberry_wine");
	public static final Identifier SWEET_BERRY_WINE = of("sweet_berry_wine");
	public static final Identifier MELON_WINE = of("melon_wine");
	public static final Identifier CHORUS_WINE = of("chorus_wine");

	public static final Identifier RUM = of("rum");
	public static final Identifier VODKA = of("vodka");
	public static final Identifier BEER = of("beer");
	public static final Identifier SAKE = of("sake");
	public static final Identifier EAU_DIE_VIE = of("eau_die_vie");
	public static final Identifier MEAD = of("mead");

	public static final Identifier HELLISH_BREW = of("hellish_brew");
	public static final Identifier SIRENS_KISS = of("sirens_kiss");
	public static final Identifier CAVE_BREW = of("cave_brew");
	public static final Identifier SPIRIT_OF_THE_CORAL = of("coral_spirit");

	public static final Identifier LAVAFLOW = of("lavaflow");
	public static final Identifier BREEZE_BLITZ = of("breeze_blitz");
	public static final Identifier GHASTLY_GRACE = of("ghastly_grace");
	public static final Identifier MACABRE_MIX_UP = of("macabre_mix_up");
	public static final Identifier CREEPY_COCKTAIL = of("creepy_cocktail");
	public static final Identifier OMINOUS_BREW = of("ominous_brew");
	public static final Identifier DIMENSIONAL_DRINK = of("dimensional_drink");
	public static final Identifier DRINK_WITH_DARKNESS = of("darkness_drink");
	public static final Identifier OCEANIC_ODYSSEY = of("oceanic_odyssey");
	public static final Identifier SHULKER_SHAKE = of("shulker_shake");
	public static final Identifier BUZZY_BLITZ = of("buzzy_blitz");

	public static final Identifier WARPED_WHISKEY = of("warped_whiskey");
	public static final Identifier WHISKEY = of("whiskey");


	@Override
	public String getName() {
		return "BrewingAlcoholicDrinkDataProvider";
	}

	@Override
	public void registerDrinks() {
		register(HARD_APPLE_CIDER,
				AlcoholicDrinkBuilder.of(
						SECOND * 15,
						StatusEffectEffect.of(StatusEffects.SATURATION),
						StatusEffectEffect.of(StatusEffects.HUNGER)
				).food(1,.5F).modelId(APPLE_CIDER)
		);

		register(
				HARD_CHORUS_CIDER,
				AlcoholicDrinkBuilder.of(
						SECOND * 15,
						ShortTeleportEffect.of(
								30D,
								25D,
								20D,
								15D,
								5F
						),
						DefaultHangoverEffect.of(1)
				).saturation(.75F).modelId(CHORUS_CIDER));

		register(
				HARD_GOLDEN_CIDER,
				AlcoholicDrinkBuilder.of(
						MINUTE * 7,
						StatusEffectEffect.of(StatusEffects.LUCK),
						StatusEffectEffect.of(StatusEffects.UNLUCK)
				).food(2,3F).modelId(GOLDEN_CIDER)
		);

		registerVirgin(APPLE_CIDER,1,.5F);
		registerVirgin(CHORUS_CIDER,0,.75F);
		registerVirgin(GOLDEN_CIDER, 2, 3F);

		registerWine(GLOWBERRY_WINE, StatusEffects.NIGHT_VISION, StatusEffects.GLOWING);
		registerWine(MELON_WINE, StatusEffects.SPEED, StatusEffects.SLOWNESS);
		registerWine(CHORUS_WINE, StatusEffects.SLOW_FALLING, StatusEffects.LEVITATION);

	}


	protected void registerWine(Identifier id, RegistryEntry<StatusEffect> instanceEffect, RegistryEntry<StatusEffect> hangoverEffect){
		register(
				id,
				AlcoholicDrinkBuilder.of(
						new AlcoholConsumeData(
								5 * MINUTE,
								StatusEffectEffect.of(instanceEffect),
								StatusEffectEffect.of(hangoverEffect)
						)
				).saturation(.5F)
		);
	}

	@Override
	protected void register(Identifier identifier, AlcoholicDrinkBuilder builder) {
		super.register(identifier, builder);
		MAP.put(identifier, builder.build(identifier));
	}
}
