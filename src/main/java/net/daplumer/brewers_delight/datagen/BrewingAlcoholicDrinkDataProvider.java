package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.alcohol.effects.HangoverEffect;
import net.daplumer.brewers_delight.alcohol.effects.custom.*;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkBuilder;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class  BrewingAlcoholicDrinkDataProvider extends AlcoholicDrinkDataProvider {
	public BrewingAlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(dataOutput, registriesFuture, collection);
	}

	public static Identifier of(String id){
		return Identifier.of(BrewersDelight.MOD_ID, id);
	}

	public static final Identifier APPLE_CIDER = Identifier.of(FarmersDelight.MODID,"apple_cider");//registered
	public static final Identifier CHORUS_CIDER = of("chorus_cider");//registered
	public static final Identifier GOLDEN_CIDER = of("golden_cider");//registered
	public static final Identifier SCULK_CIDER = of("sculk_cider");

	public static final Identifier GLOW_BERRY_WINE = of("glow_berry_wine");//registered
	public static final Identifier SWEET_BERRY_WINE = of("sweet_berry_wine");
	public static final Identifier MELON_WINE = of("melon_wine");//registered
	public static final Identifier CHORUS_WINE = of("chorus_wine");//registered

	public static final Identifier RUM = of("rum");
	public static final Identifier VODKA = of("vodka");
	public static final Identifier BEER = of("beer");
	public static final Identifier SAKE = of("sake");
	public static final Identifier EAU_DIE_VIE = of("eau_die_vie");
	public static final Identifier MEAD = of("mead");

	public static final Identifier HELLISH_BREW = of("hellish_brew");
	public static final Identifier SIRENS_KISS = of("sirens_kiss");//registered
	public static final Identifier CAVE_BREW = of("cave_brew");//registered
	public static final Identifier SPIRIT_OF_THE_CORAL = of("coral_spirit");
	public static final Identifier GUILDED_GLASS = of("guilded_glass");

	public static final Identifier LAVAFLOW = of("lavaflow");
	public static final Identifier BREEZE_BLITZ = of("breeze_blitz");
	public static final Identifier GHASTLY_GRACE = of("ghastly_grace");
	public static final Identifier MACABRE_MIX_UP = of("macabre_mix_up");
	public static final Identifier CREEPY_COCKTAIL = of("creepy_cocktail");
	public static final Identifier OMINOUS_BREW = of("ominous_brew");
	public static final Identifier DIMENSIONAL_DRINK = of("dimensional_drink");
	public static final Identifier DRINK_WITH_DARKNESS = of("darkness_drink");//registered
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
		register(
				hard(APPLE_CIDER),
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						StatusEffectEffect.of(StatusEffects.HEALTH_BOOST),
						StatusEffectEffect.of(ModStatusEffects.FRAILNESS)
				).food(1,.5F).modelId(APPLE_CIDER).goesBefore(hard(GOLDEN_CIDER))
		);

		registerCider(
				CHORUS_CIDER,
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						ShortTeleportEffect.of(
								30D,
								25D,
								20D,
								15D,
								5F
						),
						DefaultHangoverEffect.of(1)
				).saturation(.75F));

		registerCider(GOLDEN_CIDER, 2,3F, StatusEffects.LUCK, StatusEffects.UNLUCK);
		registerCider(
				SCULK_CIDER,
				AlcoholicDrinkBuilder.of(
					MINUTE * 5,
					MultiEffect.of(
							StatusEffectEffect.of(StatusEffects.STRENGTH, 2),
							StatusEffectEffect.of(StatusEffects.RESISTANCE, 2),
							StatusEffectEffect.of(StatusEffects.ABSORPTION, 2)
					),
					StatusEffectEffect.of(StatusEffects.BLINDNESS)
				).food(0,.25F)
		);

		registerWine(GLOW_BERRY_WINE, StatusEffects.NIGHT_VISION, StatusEffects.GLOWING);
		registerWine(MELON_WINE, StatusEffects.SPEED, StatusEffects.SLOWNESS);
		registerWine(CHORUS_WINE, StatusEffects.SLOW_FALLING, StatusEffects.LEVITATION, 15	 * SECOND);
		registerWine(SWEET_BERRY_WINE, StatusEffects.ABSORPTION, ModStatusEffects.FRAILNESS);
		register(
				CAVE_BREW,
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						StatusEffectEffect.of(StatusEffects.HASTE, 0),
						StatusEffectEffect.of(StatusEffects.MINING_FATIGUE, 0)
				)
		);
		registerCockTail(
				DRINK_WITH_DARKNESS,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.HASTE, 2),
								StatusEffectEffect.of(StatusEffects.NIGHT_VISION)
						),
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.MINING_FATIGUE, 2),
								StatusEffectEffect.of(ModStatusEffects.VISION_BLUR)
						)
				)
		);

		register(
				SIRENS_KISS,
			AlcoholicDrinkBuilder.of(
					MINUTE * 3,
					StatusEffectEffect.of(StatusEffects.DOLPHINS_GRACE),
					StatusEffectEffect.of(ModStatusEffects.BUOYANT)
			).food(0,.25F)
		);

		register(
				EAU_DIE_VIE,
				AlcoholicDrinkBuilder.of(
						MINUTE * 3,
						StatusEffectEffect.of(StatusEffects.NIGHT_VISION),
						StatusEffectEffect.of(ModStatusEffects.VISION_BLUR)
				).food(1,.75F)
		);
		register(
				MEAD,
				AlcoholicDrinkBuilder.of(
						MINUTE * 4,
						StatusEffectEffect.of(ModStatusEffects.FERTILITY),
						PestilenceEffect.of(8F)
				)
		);
		registerCockTail(GUILDED_GLASS,
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						StatusEffectEffect.of(ModStatusEffects.GUILDED),
						NearbyPiglinAngerEffect.of(16)
				)
		);

		register(
				BEER,
				AlcoholicDrinkBuilder.of(
						MINUTE * 2 + SECOND * 30,
						StatusEffectEffect.of(StatusEffects.STRENGTH),
						StatusEffectEffect.of(StatusEffects.WEAKNESS)
				).food(1, .25F)
		);
		register(
				VODKA,
				AlcoholicDrinkBuilder.of(
						MINUTE * 2 + SECOND * 30,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						DefaultHangoverEffect.of(0)
				).goesAfter(BEER)
		);
		register(
				WHISKEY,
				AlcoholicDrinkBuilder.of(
						MINUTE * 2 + SECOND * 30,
						StatusEffectEffect.of(StatusEffects.REGENERATION),
						StatusEffectEffect.of(StatusEffects.WITHER)
				).goesBefore(WARPED_WHISKEY).nutrition(1)
		);
		register(
				WARPED_WHISKEY,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						StatusEffectEffect.of(StatusEffects.FIRE_RESISTANCE),
						IgnitionEffect.create()
				).nutrition(1).goesAfter(VODKA)
		);
		register(
				SAKE,
				AlcoholicDrinkBuilder.of(
						MINUTE,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						StatusEffectEffect.of(StatusEffects.INFESTED)
				).food(2, 3F).goesAfter(WARPED_WHISKEY)
		);
	}

	@Override
	protected void register(Identifier identifier, AlcoholicDrinkBuilder builder) {
		super.register(identifier, builder);
	}
}
