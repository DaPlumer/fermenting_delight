package net.daplumer.fermenters_delight.datagen;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.cups.AlcoholCup;
import net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate.DayTimePredicate;
import net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate.RandomChancePredicate;
import net.daplumer.fermenters_delight.alcohol.effects.custom.*;
import net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkCollection;
import net.daplumer.fermenters_delight.datagen.tools.AlcoholicDrinkDataProvider;
import net.daplumer.fermenters_delight.datagen.tools.Time;
import net.daplumer.fermenters_delight.datagen.tools.json.AlcoholicDrinkBuilder;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.FarmersDelight;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate.DayTimePredicate.TimeOfDay.EVENING;
import static net.daplumer.fermenters_delight.alcohol.effects.EffectPredicate.DayTimePredicate.TimeOfDay.MORNING;
import static net.daplumer.fermenters_delight.datagen.tools.Time.*;
import static net.daplumer.fermenters_delight.effects.ModStatusEffects.*;
import static net.minecraft.entity.effect.StatusEffects.*;

public class FermentingAlcoholicDrinkDataProvider extends AlcoholicDrinkDataProvider {

	public FermentingAlcoholicDrinkDataProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture, AlcoholicDrinkCollection collection) {
		super(dataOutput, registriesFuture, collection);
	}

	public static Identifier of(String id){
		return Identifier.of(FermentersDelight.MOD_ID, id);
	}

	public static final Identifier ALPINE_ALCOHOL = of("alpine_alcohol");
	public static final Identifier APPLE_CIDER = Identifier.of(FarmersDelight.MODID,"apple_cider");
	public static final Identifier BEER = of("beer");
	public static final Identifier BREEZE_BLITZ = of("breeze_blitz");
	public static final Identifier BUZZY_BLITZ = of("buzzy_blitz");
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
	public static final Identifier SAKE = of("sake");
	public static final Identifier EAU_DIE_VIE = of("eau_die_vie");
	public static final Identifier MEAD = of("mead");
	public static final Identifier SIRENS_KISS = of("sirens_kiss");
	public static final Identifier CAVE_BREW = of("cave_brew");
	public static final Identifier SPIRIT_OF_THE_CORAL = of("coral_spirit");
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
	public static final Identifier WARPED_WHISKEY = of("warped_whiskey");
	public static final Identifier SLIMEBALL_SLAM = of("slimeball_slam");
	public static final Identifier WHISKEY = of("whiskey");
	public static final Identifier LUMBERJACKS_LIQUOR = of("lumberjacks_liquor");
	public static final Identifier MUSHROOM_ALCOHOL = of("mushroom_alcohol");
	public static final Identifier WARDENS_WHISK = of("warden_alcohol");
	public static final Identifier SHULKER_SHAKE = of("shulker_shake");
	public static final Identifier GLOWING_GLASS = of("glowing_glass");
	public static final Identifier IMMORTAL_ELIXIR = of("immortal_elixir");
	public static final Identifier SQUID_INK_CIDER = of("squid_ink_cider");
	public static final Identifier PRISMARINE_PINT = of("prismarine_pint");
	public static final Identifier LONG_FALL_BOOST = of("long_fall_boost");
	public static final Identifier BARBARIANS_RAGE = of("barbarians_rage");
	public static final Identifier SPIDER_COCKTAIL = of("spider_cocktail");
	public static final Identifier TURTLE_COCKTAIL = of("turtle_cocktail");
	public static final Identifier DRAGON_COCKTAIL = of("dragon_cocktail");
	public static final Identifier SPICY_SHOT = of("spicy_shot");

	@Override
	public String getName() {
		return "FermentingAlcoholicDrinkDataProvider";
	}
	@Override
	public void registerDrinks() {
			addCarrotJuice();
		addEauDeVie();
			addHardAppleCider();
				addChorusCider();
				addGoldenCider();
				addSculkCider();
				addHellishCider();
				addSquidCider();

		addMelonWine();
			addChorusWine();
			addGlowBerryWine();
			addSweetBerryWine();

		addCaveBrew();
			addDarknessDrink();
				addPaleGardenPastime();
						addLushLiquor();
					addCreepyCocktail();
						addSlimeBallSlam();



		addSirensKiss();
			addCoralSpirit();
				addOceanOdyssey();
						addTurtleAlcohol();
					addPrismarinePint();


			addGhastlyGrace();
		addGuildedGlass();

		addVodka();
			addBeer();
				addRum();
					addMead();
						addBuzzyBlitz();

			addWhiskey();
				addWarpedWhiskey();

		addSake();

		addLongFallBoost();

				addWardensWhisk();
			addDimensionalDrink();
					addDraconicDash();
				addImmortalElixir();
		addShulkerShake();

			addLavaFlow();
		addBreezeBlitz();

			addOminousBrew();
		addMacabreMixUp();
				addSpindleyShotglass();
			addMushroomAlcohol();
				addPineAlcohol();
					addLumberJackLiquor();
						addBarbariansRage();
							addSpicyShot();

	}

	protected void addHardAppleCider(){

		register(
				hard(APPLE_CIDER),
				AlcoholicDrinkBuilder.of(
								Time.MINUTE * 5,
								AlcoholCup.CIDER_CUP,
								effect(HEALTH_BOOST),
								effect(FRAILNESS)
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
						effect(SLOWNESS, 2)
				).saturation(.75F));


	}
	protected void addGoldenCider(){
		registerCider(GOLDEN_CIDER, 2,3F, LUCK, UNLUCK);

	}
	protected void addSculkCider(){
		registerCider(
				SCULK_CIDER,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.CIDER_CUP,
						MultiEffect.of(
								effect(STRENGTH, 2),
								effect(RESISTANCE, 2),
								effect(ABSORPTION, 2)
						),
						effect(BLINDNESS)
				).food(0,.25F)
		);
	}
	private void addMelonWine() {
		registerWine(MELON_WINE, SPEED, SLOWNESS, AlcoholCup.CIDER_CUP);
	}
	private void addGlowBerryWine() {
		registerWineAndJuice(GLOW_BERRY_WINE, GLOW_BERRY_JUICE, NIGHT_VISION, GLOWING,AlcoholCup.MARTINI_GLASS);
	}
	private void addChorusWine() {
		registerWineAndJuice(CHORUS_WINE, CHORUS_JUICE, SLOW_FALLING, LEVITATION, 15 * Time.SECOND, AlcoholCup.MARTINI_GLASS);
	}
	private void addSweetBerryWine() {
		registerWineAndJuice(SWEET_BERRY_WINE, SWEET_BERRY_JUICE, ABSORPTION, FRAILNESS, AlcoholCup.WINE_GLASS);
	}
	private void addCaveBrew() {
		register(
				CAVE_BREW,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.BAUBLE_BOTTLE,
						effect(HASTE, 0),
						effect(MINING_FATIGUE, 0)
				).saturation(.25F)
		);
	}
	private void addDarknessDrink() {
		registerCockTail(
				DRINK_WITH_DARKNESS,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.BAUBLE_BOTTLE,
						MultiEffect.of(
								effect(HASTE, 2),
								effect(NIGHT_VISION)
						),
						MultiEffect.of(
								effect(MINING_FATIGUE, 2),
								effect(DARKNESS)
						)
				).goesAfter(CAVE_BREW)
		);
	}
	private void addSirensKiss() {
		register(
				SIRENS_KISS,
			AlcoholicDrinkBuilder.of(
					Time.MINUTE * 5,
					AlcoholCup.SHOT_GLASS,
					effect(DOLPHINS_GRACE),
					effect(BUOYANT)
			).food(0,.25F)
		);
	}
	private void addOceanOdyssey() {
		registerCockTail(
				OCEANIC_ODYSSEY,
				AlcoholicDrinkBuilder.of(
						8 * MINUTE,
						AlcoholCup.WINE_GLASS,
						effect(CONDUIT_POWER),
						MultiEffect.of(
								effect(UNLUCK),
								effect(WEAKNESS),
								effect(HEAVY)
						)
				).saturation(.4F).goesAfter(SPIRIT_OF_THE_CORAL)
		);
	}
	private void addEauDeVie() {
		register(
				EAU_DIE_VIE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 3,
						AlcoholCup.WINE_GLASS,
						effect(NIGHT_VISION),
						effect(DARKNESS)
				).food(1,.75F).goesAfter(SAKE)
		);
	}
	private void addMead() {
		register(
				MEAD,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 4,
						AlcoholCup.BAUBLE_BOTTLE,
						effect(FERTILITY),
						PestilenceEffect.of(8F)
				).food(2, 1.5F).goesAfter(RUM).drinkSound(SoundEvents.ITEM_HONEY_BOTTLE_DRINK)
		);
	}
	private void addGuildedGlass() {
		registerCockTail(GUILDED_GLASS,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 5,
						AlcoholCup.MARTINI_GLASS,
						effect(GUILDED),
						NearbyPiglinAngerEffect.of(16)
				)
		);
	}
	private void addBeer() {
		register(
				BEER,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.MUG,
						effect(STRENGTH),
						effect(WEAKNESS)
				).food(1, .25F).goesAfter(VODKA)
		);
	}
	private void addRum() {
		register(
				RUM,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.MUG,
						effect(SPEED),
						effect(SLOWNESS)
				).saturation(2.3F).goesAfter(BEER)
		);
	}
	private void addVodka() {
		register(
				VODKA,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.SHOT_GLASS,
						effect(RESISTANCE),
						effect(WEAKNESS)
				)
		);
	}
	private void addWhiskey() {
		register(
				WHISKEY,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 2 + Time.SECOND * 30,
						AlcoholCup.CUP,
						effect(REGENERATION),
						effect(WITHER)
				).goesAfter(VODKA).nutrition(1)
		);
	}
	private void addWarpedWhiskey() {
		register(
				WARPED_WHISKEY,
				AlcoholicDrinkBuilder.of(
						MINUTE * 10,
						AlcoholCup.CUP,
						effect(WARPED),
						IgnitionEffect.create()
				).nutrition(1).goesAfter(WHISKEY)
		);
	}
	private void addSake() {
		register(
				SAKE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE,
						AlcoholCup.LARGE_BOTTLE,
						effect(RESISTANCE),
						effect(INFESTED)
				).food(2, 3F)
		);
	}
	private void addShulkerShake() {
		registerCockTail(
				SHULKER_SHAKE,
				AlcoholicDrinkBuilder.of(
						Time.MINUTE * 3,
						AlcoholCup.MEDIUM_BOTTLE,
						effect(SLOW_FALLING),
						effect(HEAVY)
				).food(1, 1.375F)
		);
	}
	private void addHellishCider() {
		registerCider(
				HELLISH_CIDER,
				AlcoholicDrinkBuilder.of(
						MINUTE * 10,
						AlcoholCup.CIDER_CUP,
						effect(FIRE_RESISTANCE),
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
						effect(WATER_BREATHING),
						effect(BUOYANT)
				).saturation(.25F).goesAfter(SIRENS_KISS)
		);
	}
	private void addBuzzyBlitz() {
		registerCockTail(
				BUZZY_BLITZ,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MARTINI_GLASS,
						effect(FERTILITY),
						new PredicatedEffect(
								new RandomChancePredicate(.20F),
								new PestilenceEffect(32F)
						)
				).food(2, 3.5F).drinkSound(SoundEvents.ITEM_HONEY_BOTTLE_DRINK).goesAfter(MEAD)
		);
	}
	private void addLavaFlow() {
		registerCockTail(
				LAVAFLOW,
				AlcoholicDrinkBuilder.of(
						MINUTE * 4 + SECOND * 30,
						AlcoholCup.SHAKE_GLASS,
						effect(FLAMING),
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
						effect(SLOW_FALLING),
						effect(LEVITATION)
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
								effect(SLOWNESS),
								effect(WEAKNESS),
								effect(BLINDNESS),
								effect(BAD_OMEN),
								effect(UNLUCK),
								effect(FRAILNESS),
								effect(HEAVY),
								effect(CREEPER_VISION),
								effect(DARKNESS),
								effect(BUOYANT),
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
						effect(INVISIBILITY),
						effect(GLOWING)
				).goesBefore(GUILDED_GLASS)
		);
	}
	private void addMacabreMixUp() {
		registerCockTail(
				MACABRE_MIX_UP,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MARTINI_GLASS,
						effect(RESISTANCE),
						effect(GLOWING)
				)
		);
	}
	private void addSlimeBallSlam() {
		registerCockTail(
				SLIMEBALL_SLAM,
				AlcoholicDrinkBuilder.of(
						7 * SECOND,
						AlcoholCup.CUP,
						effect(JUMP_BOOST, 9),
						effect(STICKY)
				).saturation(.15F).goesAfter(virgin(CREEPY_COCKTAIL))
		);
	}
	private void addOminousBrew() {
		registerCockTail(
				OMINOUS_BREW,
				AlcoholicDrinkBuilder.of(
						1,
						AlcoholCup.SMALL_BOTTLE,
						effect(RAID_OMEN, 4),
						NullEffect.INSTANCE
				).food(1, 1.5F).goesBefore(MACABRE_MIX_UP)
		);
	}
	private void addCarrotJuice() {
		register(CARROT_JUICE, AlcoholicDrinkBuilder.virgin(AlcoholCup.WINE_GLASS).food(1,.75F).modelId(EAU_DIE_VIE).goesBefore(EAU_DIE_VIE));
	}
	private void addLushLiquor() {
		registerCockTail(
				LUSH_LIQUOR,
				AlcoholicDrinkBuilder.of(
						MINECRAFT_DAY,
						AlcoholCup.MEDIUM_BOTTLE,
						effect(NIGHT_VISION),
						effect(GLOWING)
				).food(2,1.63F).goesBefore(CREEPY_COCKTAIL)
		);
	}
	private void addPineAlcohol() {
		register(
				ALPINE_ALCOHOL,
				AlcoholicDrinkBuilder.of(
						MINUTE * 5,
						AlcoholCup.MUG,
						MultiEffect.of(
								effect(INVISIBILITY),
								effect(RESISTANCE),
								effect(HASTE)
						),
						effect(DARKNESS)
				).saturation(.1F).goesAfter(MUSHROOM_ALCOHOL)
		);
	}
	private void addMushroomAlcohol() {
		register(
				MUSHROOM_ALCOHOL,
				AlcoholicDrinkBuilder.of(
						30 * SECOND,
						AlcoholCup.BAUBLE_BOTTLE,
						MultiEffect.of(
								effect(QUICK_ATTACK, 4),
								effect(SPEED)
						),
						effect(NAUSEA)
				).food(1, 2.17F).afterCocktail(MACABRE_MIX_UP)
		);
	}
	private void addCreepyCocktail() {
		registerCockTail(
				CREEPY_COCKTAIL,
				AlcoholicDrinkBuilder.of(
						MINUTE,
						AlcoholCup.LARGE_BOTTLE,
								effect(RESISTANCE),
								effect(CREEPER_VISION)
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
						effect(RESISTANCE, 4),
						effect(STICKY)
				).nutrition(1).afterCocktail(DRINK_WITH_DARKNESS)
		);
	}
	private void addLumberJackLiquor(){
		registerCockTail(
				LUMBERJACKS_LIQUOR,
				AlcoholicDrinkBuilder.of(
						8 * MINUTE + 30 * SECOND,
						AlcoholCup.SMALL_BOTTLE,
						MultiEffect.of(
								effect(REACH, 1),
								effect(HASTE, 3)
						),
						MultiEffect.of(
							new PredicatedEffect(
									new DayTimePredicate(
											MORNING,
											EVENING
									),
									effect(MINING_FATIGUE, 2),
									effect(DARKNESS)
							),
							effect(SLOWNESS, 1)
						)
				).food(3, 4F)
						.goesAfter(ALPINE_ALCOHOL)
		);
	}
	private void addSquidCider(){
		registerCider(
			SQUID_INK_CIDER,
			AlcoholicDrinkBuilder.of(
				30 * SECOND,
				AlcoholCup.CIDER_CUP,
				MultiEffect.of(
					new AccelerateEffect(-5F),
					effect(INVISIBILITY),
					effect(SPEED, 2)
				),
				effect(BLINDNESS)
			).food(1,.3F)
		);
	}
	private void addLongFallBoost(){
		registerCockTail(
			LONG_FALL_BOOST,
			AlcoholicDrinkBuilder.of(
				MINUTE,
				AlcoholCup.SMALL_BOTTLE,
				effect(STRONG_KNEES),
				new PredicatedEffect(
					new RandomChancePredicate(0.3F),
					ShortTeleportEffect.of(3D, 5D, 7D, 9D, 20F)
				)
			).saturation(2F)
		);
	}
	private void addPrismarinePint(){
		registerCockTail(
			PRISMARINE_PINT,
			AlcoholicDrinkBuilder.of(
				MINUTE * 2 + 30 * SECOND,
				AlcoholCup.CUP,
				MultiEffect.of(
					effect(DOLPHINS_GRACE),
					effect(STRENGTH, 1)
				),
				effect(BUOYANT)
			).afterCocktail(OCEANIC_ODYSSEY)
		);
	}
	private void addImmortalElixir(){
		registerCockTail(
			IMMORTAL_ELIXIR,
			AlcoholicDrinkBuilder.of(
				MINECRAFT_DAY,
				AlcoholCup.SHAKE_GLASS,
				effect(IMMORTAL),
				DeathEffect.INSTANCE

			).afterCocktail(DIMENSIONAL_DRINK)
		);
	}
	private void addWardensWhisk(){
		registerCockTail(
			WARDENS_WHISK,
			AlcoholicDrinkBuilder.of(
				MINUTE * 17,
				AlcoholCup.BAUBLE_BOTTLE,
				effect(SILENT),
				effect(DARKNESS)

			).goesBefore(DIMENSIONAL_DRINK)
		);
	}
	private void addSpindleyShotglass(){
		registerCockTail(
			SPIDER_COCKTAIL,
			AlcoholicDrinkBuilder.of(
				MINUTE * 3,
				AlcoholCup.SHOT_GLASS,
				effect(CLIMBING),
				effect(16, WEAVING)
			).goesBefore(MUSHROOM_ALCOHOL)
		);
	}
	private void addTurtleAlcohol(){
		registerCockTail(
			TURTLE_COCKTAIL,
			AlcoholicDrinkBuilder.of(
				MINUTE,
				AlcoholCup.BAUBLE_BOTTLE,
				effect(RESISTANCE, 3),
				effect(SLOWNESS, 4)
			).goesBefore(PRISMARINE_PINT)
		);
	}
	private void addDraconicDash(){
		registerCockTail(
			DRAGON_COCKTAIL,
			AlcoholicDrinkBuilder.of(
				MINUTE * 10,
				AlcoholCup.SMALL_BOTTLE,
				new AccelerateEffect(64F),
				effect(STICKY)
			).goesBefore(IMMORTAL_ELIXIR)
		);
	}
	private void addSpicyShot(){
		registerCockTail(
			SPICY_SHOT,
			AlcoholicDrinkBuilder.of(
				SECOND * 5,
				AlcoholCup.SHOT_GLASS,
				MultiEffect.of(
					new InsomniaEffect(0),
					new IgnitionEffect()
				),
				NullEffect.INSTANCE
			).afterCocktail(BARBARIANS_RAGE)
		);
	}
	private void addBarbariansRage(){
		registerCockTail(
			BARBARIANS_RAGE,
			AlcoholicDrinkBuilder.of(
				MINUTE * 5,
				AlcoholCup.MUG,
				MultiEffect.of(
					effect(STRENGTH, 4),
					effect(RESISTANCE, 4),
					effect(ABSORPTION, 4),
					effect(QUICK_ATTACK, 4),
					effect(REACH, 4)
				),
				MultiEffect.of(
					effect(BLINDNESS),
					effect(DARKNESS),
					effect(SLOWNESS, 2),
					effect(WEAKNESS, 2),
					effect(FRAILNESS, 2),
					effect(POISON, 2)
				)
			).afterCocktail(LUMBERJACKS_LIQUOR)
		);

	}

	public static @NotNull StatusEffectEffect effect(RegistryEntry<StatusEffect> effect) {return StatusEffectEffect.of(effect);}
	public static @NotNull StatusEffectEffect effect(RegistryEntry<StatusEffect> effect, int amplifier) {return StatusEffectEffect.of(effect, amplifier);}

	public static @NotNull NearbyEntityStatusEffectEffect effect(double range, RegistryEntry<StatusEffect> effect) {return new NearbyEntityStatusEffectEffect(range, effect);}
	public static @NotNull NearbyEntityStatusEffectEffect effect(double range, RegistryEntry<StatusEffect> effect, EntityPredicate predicate) {return new NearbyEntityStatusEffectEffect(range, effect, predicate);}
	public static @NotNull NearbyEntityStatusEffectEffect effect(double range, RegistryEntry<StatusEffect> effect, int amplifier) {return new NearbyEntityStatusEffectEffect(range, effect, amplifier);}
	public static @NotNull NearbyEntityStatusEffectEffect effect(double range, RegistryEntry<StatusEffect> effect, int amplifier, EntityPredicate predicate) {return new NearbyEntityStatusEffectEffect(range, effect, amplifier, Optional.of(predicate));}


	@Override
	protected void register(Identifier identifier, AlcoholicDrinkBuilder builder) {
		super.register(identifier, builder);
	}
}
