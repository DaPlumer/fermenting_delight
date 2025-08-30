package net.daplumer.brewers_delight.blocks.placeable_drinks;

import com.mojang.serialization.MapCodec;
import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.mixin.ItemModelGetter;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.AxisRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.DirectionTransformation;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static net.daplumer.brewers_delight.utils.VoxelShapePropertyKt.createSouthShape;

public abstract class PlaceableDrinkBlock extends Block implements BlockEntityProvider {
	public static final Identifier EMPTY_MODEL_ID = Identifier.of(BrewersDelight.MOD_ID, "empty_drink_model");
	public static final EnumProperty<Direction> FACING = Properties.HORIZONTAL_FACING;
	private static final List<PlaceableDrinkBlock> BLOCKS = new ArrayList<>();// used as a callback when reloading data

	private final HashMap<Identifier, VoxelShape> modelToShapeMap = new HashMap<>();
	private final HashMap<Identifier, Double> modelToYOffsetMap = new HashMap<>();


	public static VoxelShape createShapeFromModelId(Identifier modelId) {
	try{
		BrewersDelight.LOGGER.info("Generating model outline for " + modelId);
		ItemModel model = ((ItemModelGetter) MinecraftClient.getInstance().getItemModelManager()).getModelGetter().apply(modelId);
		if (model instanceof ModelQuadGetter basicModel) {

			ArrayList<Vector3f> quadPositions = new ArrayList<>(basicModel.getQuads().size() - 2);
			basicModel.getQuads().stream().filter(quad -> (quad.face().getAxis() != Direction.Axis.Z)).forEach(quad -> BakedQuadFactory.calculatePosition(quad.vertexData(), quadPositions::add));
			Vector3f max = quadPositions.parallelStream().map(val -> new Vector3f(val.x, val.y, val.z)).reduce(Vector3f::max).orElseThrow();
			Vector3f min = quadPositions.parallelStream().map(val -> new Vector3f(val.x, val.y, val.z)).reduce(Vector3f::min).orElseThrow();
			return createSouthShape(min.x, max.x, min.y, max.y);
		}
		BrewersDelight.LOGGER.warning("A modelQuadGetter for the class " + model.getClass() + " has not been registered yet, returning a full cube instead");
		return Block.createCubeShape(16);
	} catch (Exception e) {
		return Block.createCubeShape(16);
	}
	}

	public static double createYOffset(Identifier modelId){
		BrewersDelight.LOGGER.info("finding Y offset for the model " + modelId);
		ItemModel model = ((ItemModelGetter)MinecraftClient.getInstance().getItemModelManager()).getModelGetter().apply(modelId);
		if (model instanceof ModelQuadGetter getter) {
			List<BakedQuad> quads = getter.getQuads();
			quads = quads.stream().filter(quad -> quad.face() == Direction.DOWN).toList();
			final float[] minY = {Float.MAX_VALUE};
			quads.forEach(quad -> BakedQuadFactory.calculatePosition(quad.vertexData(),val -> minY[0] = Math.min(minY[0],val.y )));
			return (0.375 - minY[0]);
		}
		BrewersDelight.LOGGER.warning("A modelQuadGetter for the model " + model.getClass() + " has not been registered yet for, returning y offset of 0.375");
		return 0.375;
	}


	public PlaceableDrinkBlock(Settings settings) {
		super(settings);
	}


	@Override
	public @Nullable PlaceableDrinkBlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return null; //TODO
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		return asItemStack(world, pos, state);
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		super.appendProperties(builder);
		builder.add(FACING);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		Direction facing = state.get(FACING);
		Identifier modelId = getModelId((PlaceableDrinkBlockEntity) world.getBlockEntity(pos), state, world);
		VoxelShape southFacingShape;
		if(modelToShapeMap.containsKey(modelId)) southFacingShape = modelToShapeMap.get(modelId);
		else {
			southFacingShape = createShapeFromModelId(modelId);
			modelToShapeMap.put(modelId, southFacingShape);
		}
		return VoxelShapes.transform(southFacingShape, DirectionTransformation.fromRotations(AxisRotation.R0, AxisRotation.values()[facing.getHorizontalQuarterTurns()]));
	}

	public abstract BlockState encodeItemInBlockState(World world, BlockState state, ItemStack stack);
	public abstract Identifier getModelId(PlaceableDrinkBlockEntity entity, BlockState state, BlockView world);
	public abstract ItemStack asItemStack(WorldView world, BlockPos pos, BlockState state);
	@Override protected abstract MapCodec<? extends PlaceableDrinkBlock> getCodec();

	@Override
	public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
		return super.getPlacementState(ctx).with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
	}
	public double getModelYOffset(Identifier modelId){
		if(modelToYOffsetMap.containsKey(modelId)) return modelToYOffsetMap.get(modelId);
		else return createYOffset(modelId);
	}

	@Override
	protected BlockState rotate(BlockState state, BlockRotation rotation) {
		return state.with(FACING, rotation.rotate(state.get(FACING)));
	}
	public static void resetData(){
		BLOCKS.forEach(block -> {
			block.modelToShapeMap.clear();
			block.modelToYOffsetMap.clear();
		});
	}


	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if(player.isSneaking()){
			if (player.getMainHandStack().isEmpty()) {
				player.setStackInHand(Hand.MAIN_HAND, getPickStack(world, pos, world.getBlockState(pos), false));
				world.removeBlock(pos,false);
				return ActionResult.SUCCESS;
			}
		}
		return super.onUse(state, world, pos, player, hit);
	}

	@Override
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (stack.isOf(asItem()) && stack.getCount() < stack.getMaxCount()){
			stack.increment(1);
			world.removeBlock(pos,false);
			return ActionResult.SUCCESS;
		}
		return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
	}
}
