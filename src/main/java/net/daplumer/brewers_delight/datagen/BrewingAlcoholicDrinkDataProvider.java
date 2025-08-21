package net.daplumer.brewers_delight.datagen;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.effects.EffectPredicate.RandomChancePredicate;
import net.daplumer.brewers_delight.alcohol.effects.custom.*;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkBuilder;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.brewers_delight.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.brewers_delight.datagen.tools.Time;
import net.daplumer.brewers_delight.effects.ModStatusEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.concurrent.CompletableFuture;

import static net.daplumer.brewers_delight.datagen.tools.Time.*;

public class BrewingAlcoholicDrinkDataProvider extends AlcoholicDrinkDataProvider {
	public BrewingAlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(dataOutput, registriesFuture, collection);
	}

	public static Identifier of(String id){
		return Identifier.of(BrewersDelight.MOD_ID, id);
	}

	public static final Identifier APPLE_CIDER = Identifier.of(FarmersDelight.MODID,"apple_cider");
	public static final Identifier CHORUS_CIDER = of("chorus_cider");
	public static final Identifier GOLDEN_CIDER = of("golden_cider");
	public static final Identifier SCULK_CIDER = of("sculk_cider");

	public static final Identifier GLOW_BERRY_WINE = of("glow_berry_wine");
	public static final Identifier SWEET_BERRY_WINE = of("sweet_berry_wine");
	public static final Identifier MELON_WINE = of("melon_wine");
	public static final Identifier CHORUS_WINE = of("chorus_wine");
	public static final Identifier HELLISH_CIDER = of("hellish_brew_cider");

	public static final Identifier GLOW_BERRY_JUICE = of("glow_berry_juice");
	public static final Identifier SWEET_BERRY_JUICE = of("sweet_berry_juice");
	public static final Identifier CHORUS_JUICE = of("chorus_juice");
	public static final Identifier CARROT_JUICE = of("carrot_juice");

	public static final Identifier RUM = of("rum");
	public static final Identifier VODKA = of("vodka");
	public static final Identifier BEER = of("beer");
	public static final Identifier SAKE = of("sake");
	public static final Identifier EAU_DIE_VIE = of("eau_die_vie");
	public static final Identifier MEAD = of("mead");

	public static final Identifier SIRENS_KISS = of("sirens_kiss");
	public static final Identifier CAVE_BREW = of("cave_brew");
	public static final Identifier SPIRIT_OF_THE_CORAL = of("coral_spirit");

	public static final Identifier BREEZE_BLITZ = of("breeze_blitz");
	public static final Identifier BUZZY_BLITZ = of("buzzy_blitz");
	public static final Identifier CREEPY_COCKTAIL = of("creepy_cocktail");
	public static final Identifier DIMENSIONAL_DRINK = of("dimensional_drink");
	public static final Identifier DRINK_WITH_DARKNESS = of("darkness_drink");
	public static final Identifier GHASTLY_GRACE = of("ghastly_grace");
	public static final Identifier GUILDED_GLASS = of("guilded_glass");
	public static final Identifier LAVAFLOW = of("lavaflow");
	public static final Identifier MACABRE_MIX_UP = of("macabre_mix_up");
	public static final Identifier OMINOUS_BREW = of("ominous_brew");
	public static final Identifier OCEANIC_ODYSSEY = of("oceanic_odyssey");
	public static final Identifier PALE_GARDEN_PASTIME = of("pale_garden_pastime");
	public static final Identifier LUSH_LIQUOR = of("lush_liquor");
	public static final Identifier SHULKER_SHAKE = of("shulker_shake");
	public static final Identifier SLIMEBALL_SLAM = of("slimeball_slam");

	public static final Identifier WARPED_WHISKEY = of("warped_whiskey");
	public static final Identifier WHISKEY = of("whiskey");

	public static final Identifier ALPINE_ALCOHOL = of("alpine_alcohol");
	public static final Identifier MUSHROOM_ALCOHOL = of("mushroom_alcohol");


	@Override
	public String getName() {
		return "BrewingAlcoholicDrinkDataProvider";
	}
	protected void addHardAppleCider(){

		register(
				hard(APPLE_CIDER),
				AlcoholicDrinkBuilder.of(
								Time.MINUTE * 5,
								AlcoholCup.CIDER_CUP,
								StatusEffectEffect.of(StatusEffects.HEALTH_BOOST),
								StatusEffectEffect.of(ModStatusEffects.FRAILNESS)
						).food(1,.5F).modelId(APPLE_CIDER)
						.goesAfter(EAU_DIE_VIE)
		);
	}
	protected void addChorusCider(){
		registerCider(
				CHORUS_CIDER,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.CIDER_CUP,
						ShortTeleportEffect.of(
								30D,
								25D,
								20D,
								15D,
								5F
						),
						DefaultHangoverEffect.of(1)
				).saturation(.75F));


	}
	protected void addGoldenCider(){
		registerCider(GOLDEN_CIDER, 2,3F, StatusEffects.LUCK, StatusEffects.UNLUCK);

	}
	protected void addSculkCider(){
		registerCider(
				SCULK_CIDER,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.CIDER_CUP,
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.STRENGTH, 2),
								StatusEffectEffect.of(StatusEffects.RESISTANCE, 2),
								StatusEffectEffect.of(StatusEffects.ABSORPTION, 2)
						),
						StatusEffectEffect.of(StatusEffects.BLINDNESS)
				).food(0,.25F)
		);

	}
	@Override
	public void registerDrinks() {
		addHardAppleCider();
		addChorusCider();
		addGoldenCider();
		addSculkCider();
		addHellishCider();

		registerWine(MELON_WINE, StatusEffects.SPEED, StatusEffects.SLOWNESS, AlcoholCup.CIDER_CUP);
		registerWineAndJuice(GLOW_BERRY_WINE, GLOW_BERRY_JUICE, StatusEffects.NIGHT_VISION, StatusEffects.GLOWING,AlcoholCup.MARTINI_GLASS);
		registerWineAndJuice(CHORUS_WINE, CHORUS_JUICE, StatusEffects.SLOW_FALLING, StatusEffects.LEVITATION, 15 * Time.SECOND, AlcoholCup.MARTINI_GLASS);
		registerWineAndJuice(SWEET_BERRY_WINE, SWEET_BERRY_JUICE, StatusEffects.ABSORPTION, ModStatusEffects.FRAILNESS, AlcoholCup.WINE_GLASS);
		register(
				CAVE_BREW,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.BAUBLE_BOTTLE,
						StatusEffectEffect.of(StatusEffects.HASTE, 0),
						StatusEffectEffect.of(StatusEffects.MINING_FATIGUE, 0)
				).saturation(.25F).goesBefore(DRINK_WITH_DARKNESS)
		);
		registerCockTail(
				DRINK_WITH_DARKNESS,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.BAUBLE_BOTTLE,
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.HASTE, 2),
								StatusEffectEffect.of(StatusEffects.NIGHT_VISION)
						),
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.MINING_FATIGUE, 2),
								StatusEffectEffect.of(StatusEffects.DARKNESS)
						)
				)
		);

		register(
				SIRENS_KISS,
			AlcoholicDrinkBuilder.of(
					Time.MINUTE * 3,
					AlcoholCup.SHOT_GLASS,
					StatusEffectEffect.of(StatusEffects.DOLPHINS_GRACE),
					StatusEffectEffect.of(ModStatusEffects.BUOYANT)
			).food(0,.25F).goesBefore(OCEANIC_ODYSSEY)
		);
		registerCockTail(
				OCEANIC_ODYSSEY,
				AlcoholicDrinkBuilder.of(
						8 * MINUTE,
						AlcoholCup.WINE_GLASS,
						StatusEffectEffect.of(StatusEffects.CONDUIT_POWER),
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.UNLUCK),
								StatusEffectEffect.of(StatusEffects.WEAKNESS),
								StatusEffectEffect.of(ModStatusEffects.HEAVY)
						)
				).saturation(.4F).goesBefore(SPIRIT_OF_THE_CORAL)
		);

		register(
				EAU_DIE_VIE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 3,
						AlcoholCup.WINE_GLASS,
						StatusEffectEffect.of(StatusEffects.NIGHT_VISION),
						StatusEffectEffect.of(StatusEffects.DARKNESS)
				).food(1,.75F).goesAfter(SAKE)
		);
		register(
				MEAD,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 4,
						AlcoholCup.BAUBLE_BOTTLE,
						StatusEffectEffect.of(ModStatusEffects.FERTILITY),
						PestilenceEffect.of(8F)
				).food(2, 1.5F).goesAfter(WARPED_WHISKEY).drinkSound(SoundEvents.ITEM_HONEY_BOTTLE_DRINK)
		);
		registerCockTail(GUILDED_GLASS,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.MARTINI_GLASS,
						StatusEffectEffect.of(ModStatusEffects.GUILDED),
						NearbyPiglinAngerEffect.of(16)
				)
		);

		register(
				BEER,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.MUG,
						StatusEffectEffect.of(StatusEffects.STRENGTH),
						StatusEffectEffect.of(StatusEffects.WEAKNESS)
				).food(1, .25F)
		);
		register(
				RUM,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.MUG,
						StatusEffectEffect.of(StatusEffects.SPEED),
						StatusEffectEffect.of(StatusEffects.SLOWNESS)
				).saturation(2.3F).goesAfter(BEER)
		);
		register(
				VODKA,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.SHOT_GLASS,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						DefaultHangoverEffect.of(0)
				).goesAfter(RUM)
		);
		register(
				WHISKEY,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.CUP,
						StatusEffectEffect.of(StatusEffects.REGENERATION),
						StatusEffectEffect.of(StatusEffects.WITHER)
				).goesBefore(WARPED_WHISKEY).nutrition(1)
		);
		register(
				WARPED_WHISKEY,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.CUP,
						StatusEffectEffect.of(StatusEffects.FIRE_RESISTANCE),
						IgnitionEffect.create()
				).nutrition(1).goesAfter(VODKA)
		);
		register(
				SAKE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE,
						AlcoholCup.LARGE_BOTTLE,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						StatusEffectEffect.of(StatusEffects.INFESTED)
				).food(2, 3F).goesAfter(MEAD)
		);
		registerCockTail(
				SHULKER_SHAKE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 3,
						AlcoholCup.MEDIUM_BOTTLE,
						StatusEffectEffect.of(StatusEffects.SLOW_FALLING),
						StatusEffectEffect.of(ModStatusEffects.HEAVY)
				).food(1, 1.375F).goesAfter(hard(CHORUS_CIDER))
		);
		addCoralSpirit();
		addBuzzyBlitz();
		addLavaFlow();
		addBreezeBlitz();
		addPaleGardenPastime();
		addCreepyCocktail();
		addDimensionalDrink();
		addGhastlyGrace();
		addMacabreMixUp();
		addSlimeBallSlam();
		addOminousBrew();
		addEauDeVie();
		addLushLiquor();
		addPineAlcohol();
		addMushroomAlcohol();
	}

	private void addHellishCider() {
		registerCider(
				HELLISH_CIDER,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY * 2,
						AlcoholCup.CIDER_CUP,
						StatusEffectEffect.of(ModStatusEffects.FLAMING),
						IgnitionEffect.INSTANCE
				).food(1, .5F)
		);
	}

	private void addCoralSpirit() {
		register(
				SPIRIT_OF_THE_CORAL,
				AlcoholicDrinkBuilder.of(
						MINUTE * 3,
						AlcoholCup.WINE_GLASS,
						StatusEffectEffect.of(StatusEffects.WATER_BREATHING),
						StatusEffectEffect.of(ModStatusEffects.BUOYANT)
				).saturation(.25F)
		);
	}

	private void addBuzzyBlitz() {
		registerCockTail(
				BUZZY_BLITZ,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MARTINI_GLASS,
						StatusEffectEffect.of(ModStatusEffects.FERTILITY),
						new PredicatedEffect(
								new RandomChancePredicate(.20F),
								new PestilenceEffect(32F)
						)
				).food(2, 3.5F).drinkSound(SoundEvents.ITEM_HONEY_BOTTLE_DRINK).goesBefore(MEAD)
		);
	}

	private void addLavaFlow() {
		registerCockTail(
				LAVAFLOW,
				AlcoholicDrinkBuilder.of(
						MINUTE * 4 + SECOND * 30,
						AlcoholCup.SHAKE_GLASS,
						StatusEffectEffect.of(ModStatusEffects.FLAMING),
						IgnitionEffect.INSTANCE
				).food(1, 1.2F).goesBefore(BREEZE_BLITZ)
		);
	}

	private void addBreezeBlitz() {
		registerCockTail(
				BREEZE_BLITZ,
				AlcoholicDrinkBuilder.of(
						SECOND * 10,
						AlcoholCup.SHAKE_GLASS,
						StatusEffectEffect.of(StatusEffects.SLOW_FALLING),
						StatusEffectEffect.of(StatusEffects.LEVITATION)
				).saturation(.25F)
		);
	}

	private void addDimensionalDrink() {
		registerCockTail(
				DIMENSIONAL_DRINK,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MUG,
						ShortTeleportEffect.of(
								50D,
								45D,
								30D,
								25D,
								5
						),
						RandomEffect.of(
								PestilenceEffect.of(8F),
								StatusEffectEffect.of(StatusEffects.SLOWNESS),
								StatusEffectEffect.of(StatusEffects.WEAKNESS),
								StatusEffectEffect.of(StatusEffects.BLINDNESS),
								StatusEffectEffect.of(StatusEffects.BAD_OMEN),
								StatusEffectEffect.of(StatusEffects.UNLUCK),
								StatusEffectEffect.of(ModStatusEffects.FRAILNESS),
								StatusEffectEffect.of(ModStatusEffects.HEAVY),
								StatusEffectEffect.of(ModStatusEffects.CREEPER_VISION),
								StatusEffectEffect.of(StatusEffects.DARKNESS),
								StatusEffectEffect.of(ModStatusEffects.BUOYANT),
								NearbyPiglinAngerEffect.of(32),
								IgnitionEffect.INSTANCE
						)
				).food(5, 7F).drinkSound(Registries.SOUND_EVENT.getEntry(SoundEvents.BLOCK_PORTAL_AMBIENT)).goesBefore(SHULKER_SHAKE)
		);
	}
	private void addGhastlyGrace() {
		registerCockTail(
				GHASTLY_GRACE,
				AlcoholicDrinkBuilder.of(
						MINUTE * 7,
						AlcoholCup.SHOT_GLASS,
						StatusEffectEffect.of(StatusEffects.INVISIBILITY),
						StatusEffectEffect.of(StatusEffects.GLOWING)
				).goesBefore(GUILDED_GLASS)
		);
	}
	private void addMacabreMixUp() {
		registerCockTail(
				MACABRE_MIX_UP,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MARTINI_GLASS,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						StatusEffectEffect.of(StatusEffects.GLOWING)
				)
		);
	}
	private void addSlimeBallSlam() {
		registerCockTail(
				SLIMEBALL_SLAM,
				AlcoholicDrinkBuilder.of(
						7 * SECOND,
						AlcoholCup.CUP,
						StatusEffectEffect.of(StatusEffects.JUMP_BOOST, 9),
						StatusEffectEffect.of(ModStatusEffects.STICKY)
				).saturation(.15F).goesAfter(virgin(CREEPY_COCKTAIL))
		);
	}
	private void addOminousBrew() {
		registerCockTail(
				OMINOUS_BREW,
				AlcoholicDrinkBuilder.of(
						1,
						AlcoholCup.SMALL_BOTTLE,
						StatusEffectEffect.of(StatusEffects.RAID_OMEN, 4),
						NullEffect.INSTANCE
				).food(1, 1.5F).goesAfter(virgin(SLIMEBALL_SLAM))
		);
	}
	private void addEauDeVie() {
		register(CARROT_JUICE, AlcoholicDrinkBuilder.virgin(AlcoholCup.WINE_GLASS).food(1,.75F).modelId(EAU_DIE_VIE).goesBefore(EAU_DIE_VIE));
	}
	private void addLushLiquor() {
		registerCockTail(
				LUSH_LIQUOR,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MEDIUM_BOTTLE,
						StatusEffectEffect.of(StatusEffects.NIGHT_VISION),
						StatusEffectEffect.of(StatusEffects.GLOWING)
				).food(2,1.63F).goesAfter(virgin(DRINK_WITH_DARKNESS))
		);
	}
	private void addPineAlcohol() {
		register(
				ALPINE_ALCOHOL,
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						AlcoholCup.MUG,
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.INVISIBILITY),
								StatusEffectEffect.of(StatusEffects.RESISTANCE),
								StatusEffectEffect.of(StatusEffects.HASTE)
						),
						StatusEffectEffect.of(StatusEffects.DARKNESS)
				).saturation(.1F)
		);
	}
	private void addMushroomAlcohol() {
		register(
				MUSHROOM_ALCOHOL,
				AlcoholicDrinkBuilder.of(
						30 * SECOND,
						AlcoholCup.BAUBLE_BOTTLE,
						MultiEffect.of(
								StatusEffectEffect.of(StatusEffects.HASTE, 9),
								StatusEffectEffect.of(StatusEffects.SPEED)
						),
						StatusEffectEffect.of(StatusEffects.NAUSEA)
				).food(1, 2.17F).goesBefore(ALPINE_ALCOHOL)
		);
	}
	private void addCreepyCocktail() {
		registerCockTail(
				CREEPY_COCKTAIL,
				AlcoholicDrinkBuilder.of(
						MINUTE,
						AlcoholCup.LARGE_BOTTLE,
						StatusEffectEffect.of(StatusEffects.RESISTANCE),
						StatusEffectEffect.of(ModStatusEffects.CREEPER_VISION)
				)
						.food(1, 1.25F)
						.drinkSound(Registries.SOUND_EVENT.getEntry(SoundEvents.ENTITY_PARROT_IMITATE_CREEPER))
						.goesAfter(virgin(PALE_GARDEN_PASTIME))
		);
	}
	private void addPaleGardenPastime(){
		registerCockTail(
				PALE_GARDEN_PASTIME,
				AlcoholicDrinkBuilder.of(
						30 * SECOND,
						AlcoholCup.MEDIUM_BOTTLE,
						StatusEffectEffect.of(StatusEffects.RESISTANCE, 4),
						StatusEffectEffect.of(ModStatusEffects.STICKY)
				).nutrition(1)
		);
	}

	@Override
	protected void register(Identifier identifier, AlcoholicDrinkBuilder builder) {
		super.register(identifier, builder);
	}
}
