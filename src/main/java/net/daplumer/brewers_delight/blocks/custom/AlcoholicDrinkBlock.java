package net.daplumer.brewers_delight.blocks.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholDrinkBlockEntity;
import net.daplumer.brewers_delight.mixin.BasicItemModelQuadGetter;
import net.daplumer.brewers_delight.mixin.ItemModelGetter;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.model.BasicItemModel;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldEvents;
import net.minecraft.world.WorldView;
import net.minidev.json.reader.BeansWriter;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static net.daplumer.brewers_delight.utils.VoxelShapePropertyKt.createSouthShape;

public class AlcoholicDrinkBlock extends Block implements BlockEntityProvider {
	public static VoxelShape createFromImage(Identifier modelId){
		ItemRenderState state = new ItemRenderState();

		ItemModel model = ((ItemModelGetter) MinecraftClient.getInstance().getItemModelManager()).getModelGetter().apply(modelId);
		if(model instanceof BasicItemModelQuadGetter basicModel){

			ArrayList<Vector3f> quadPositions = new ArrayList<>(basicModel.quads().size() - 2);
			basicModel.quads().stream().filter(quad -> (quad.face().getAxis() != Direction.Axis.Z)).forEach(quad -> BakedQuadFactory.calculatePosition(quad.vertexData(), quadPositions::add));
			Vector3f max = quadPositions.parallelStream().map(of((val) -> val)).reduce(Vector3f::max).orElseThrow();
			Vector3f min = quadPositions.parallelStream().map(of((val) -> val)).reduce(Vector3f::min).orElseThrow();
			return createSouthShape(min.x,max.x,min.y,max.y);
		}
		return Block.createCubeShape(16);
	}

	public static UnaryOperator<Vector3f> of(UnaryOperator<Float> operator){
		return (vector) -> new Vector3f(operator.apply(vector.x), operator.apply(vector.y), operator.apply(vector.z));
	}
	public static final Property<Direction> FACING = Properties.HORIZONTAL_FACING;
	public static final MapCodec<AlcoholicDrinkBlock> CODEC = createCodec(AlcoholicDrinkBlock::new);
	public AlcoholicDrinkBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<? extends AlcoholicDrinkBlock> getCodec() {
		return CODEC;
	}

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return super.getPlacementState(ctx).with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(FACING);
	}
	@Override
	public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new AlcoholDrinkBlockEntity(pos,state);
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		return world.getBlockEntity(pos, BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).get().drinkData.toItem();
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		BlockEntity entity = world.getBlockEntity(pos);
		if(entity instanceof AlcoholDrinkBlockEntity alcoholDrink){
			alcoholDrink.drinkData = itemStack.getOrDefault(AlcoholicDrink.CONSUME_DATA, AlcoholicDrinkData.EMPTY);
			alcoholDrink.drinkId = alcoholDrink.drinkData.modelId();
			alcoholDrink.shape = createFromImage(alcoholDrink.drinkId);
			alcoholDrink.markDirty();
		}
	}

	@Override
	protected void spawnBreakParticles(World world, PlayerEntity player, BlockPos pos, BlockState state) {
		if(world instanceof ClientWorld){
			Identifier id = world.getBlockEntity(pos, BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).map(AlcoholDrinkBlockEntity::getId).orElse(null);
			if(id != null) {
				VoxelShape voxelShape = state.getOutlineShape(world, pos);
				voxelShape.forEachBox((minX, minY, minZ, maxX, maxY, maxZ) -> {
					double dx = Math.min(1.0, maxX - minX);
					double e = Math.min(1.0, maxY - minY);
					double f = Math.min(1.0, maxZ - minZ);
					int i = Math.max(2, MathHelper.ceil(dx / 0.25));
					int j = Math.max(2, MathHelper.ceil(e / 0.25));
					int k = Math.max(2, MathHelper.ceil(f / 0.25));

					for (int l = 0; l < i; l++) {
						for (int m = 0; m < j; m++) {
							for (int n = 0; n < k; n++) {
								double g = (l + 0.5) / i;
								double h = (m + 0.5) / j;
								double o = (n + 0.5) / k;
								double p = g * dx + minX;
								double q = h * e + minY;
								double r = o * f + minZ;
								world.addParticleClient(new ItemStackParticleEffect(ParticleTypes.ITEM, AlcoholicDrink.forDisplay(id)), pos.getX() + p, pos.getY() + q, pos.getZ() + r, g - 0.5, h - 0.5, o - 0.5);
							}
						}
					}
				});
			}
		}
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		VoxelShape NULL = super.getOutlineShape(state,world,pos,context);
		AlcoholDrinkBlockEntity entity = world.getBlockEntity(pos, BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).orElse(null);
		if(entity == null) return NULL;
		if(entity.drinkData == null) return NULL;
		if(entity.shape == null) entity.shape = createFromImage(entity.drinkData.modelId());
		return VoxelShapes.transform(entity.shape,DirectionTransformation.fromRotations(AxisRotation.R0,AxisRotation.fromDegrees(state.get(FACING).getHorizontalQuarterTurns() * 90)));
	}
}
