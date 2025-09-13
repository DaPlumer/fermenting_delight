package net.daplumer.brewers_delight.alcohol.cups;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.minecraft.block.Block;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.display.SlotDisplay;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.math.AxisRotation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.DirectionTransformation;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

import java.util.stream.Stream;

public enum AlcoholCup implements StringIdentifiable {
	SHOT_GLASS(5,11,6),
	CUP(5, 11, 7),
	BAUBLE_BOTTLE(4, 13, 10),
	CIDER_CUP(3, 16, 11),
	SHAKE_GLASS(4, 12,9),
	MARTINI_GLASS(4,13 , 10),
	WINE_GLASS(4, 13, 13),
	SMALL_BOTTLE(5, 11, 14),
	MEDIUM_BOTTLE(4, 12, 16),
	LARGE_BOTTLE(3, 13, 16),
	MUG(4, 15, 10);
	private final int minX;
	private final int maxX;
	private final int height;

	public static final Codec<AlcoholCup> CODEC = Codec.stringResolver(Enum::toString, str -> {
		try{
			return valueOf(str.toUpperCase());
		} catch (IllegalArgumentException e) {
			return AlcoholCup.BAUBLE_BOTTLE;
		}
	}
	);
	public static final PacketCodec<ByteBuf, AlcoholCup> PACKET_CODEC = PacketCodecs.indexed(val -> values()[val],Enum::ordinal);

	AlcoholCup(int minX, int maxX, int height) {
		this.minX = minX;
		this.maxX = maxX;
		this.height = height;
	}
	public VoxelShape getOutlineShape(Direction direction){
		return VoxelShapes.transform(Block.createCuboidShape(minX, 0, 8, maxX, height, 9), DirectionTransformation.fromRotations(AxisRotation.R0, AxisRotation.values()[direction.getHorizontalQuarterTurns()]));
	}

	@Override public String asString() {return this.toString();}

	@Override
	public String toString() {return super.toString().toLowerCase();}
	public Ingredient asIngredient(){return new CupItemIngredient(this).toVanilla();}
	public Identifier getModelId(){return Identifier.of(BrewersDelight.MOD_ID, toString());}
	public static void init(){

		CustomIngredientSerializer.register(CupItemIngredient.SERIALIZER);
	}
	public ItemStack asItem(){
		ItemStack stack = BrewersDelight.getCupItem().getDefaultStack();
		stack.set(BrewersDelightComponentTypes.CUP, this);
		stack.set(DataComponentTypes.ITEM_MODEL, getModelId());
		stack.set(DataComponentTypes.ITEM_NAME, Text.translatable(getModelId().toTranslationKey("item")));
		return stack;
	}
	private record CupItemIngredient(AlcoholCup cup) implements CustomIngredient{
		static MapCodec<CupItemIngredient> CODEC = AlcoholCup.CODEC.fieldOf("cup").xmap(CupItemIngredient::new, CupItemIngredient::cup);
		static PacketCodec<RegistryByteBuf, CupItemIngredient> PACKET_CODEC = AlcoholCup.PACKET_CODEC.xmap(CupItemIngredient::new,CupItemIngredient::cup).cast();
		static CustomIngredientSerializer<CupItemIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
			@Override
			public Identifier getIdentifier() {
				return Identifier.of(BrewersDelight.MOD_ID, "cup_ingredient");
			}

			@Override
			public MapCodec<CupItemIngredient> getCodec() {
				return CODEC;
			}

			@Override
			public PacketCodec<RegistryByteBuf, CupItemIngredient> getPacketCodec() {
				return PACKET_CODEC;
			}
		};
		/**
		 * Checks if a stack matches this ingredient.
		 * The stack <strong>must not</strong> be modified in any way.
		 *
		 * @param stack the stack to test
		 * @return {@code true} if the stack matches this ingredient, {@code false} otherwise
		 */
		@Override
		public boolean test(ItemStack stack) {
			if(!stack.isOf(BrewersDelight.getCupItem())) return false;
			if(!stack.contains(BrewersDelightComponentTypes.CUP)) return false;
			return stack.get(BrewersDelightComponentTypes.CUP) == cup;
		}
		@Override
		public Stream<RegistryEntry<Item>> getMatchingItems() {
			return Stream.of(Registries.ITEM.getEntry(BrewersDelight.getCupItem()));
		}

		/**
		 * Returns whether this ingredient always requires {@linkplain #test direct stack testing}.
		 *
		 * @return {@code false} if this ingredient ignores NBT data when matching stacks, {@code true} otherwise
		 * @see FabricIngredient#requiresTesting()
		 */
		@Override
		public boolean requiresTesting() {
			return true;
		}

		/**
		 * {@return the serializer for this ingredient}
		 *
		 * <p>The serializer must have been registered using {@link CustomIngredientSerializer#register}.
		 */
		@Override
		public CustomIngredientSerializer<?> getSerializer() {
			return SERIALIZER;
		}

		@Override
		public SlotDisplay toDisplay() {
			return new SlotDisplay.StackSlotDisplay(cup.asItem());
		}
	}
}
