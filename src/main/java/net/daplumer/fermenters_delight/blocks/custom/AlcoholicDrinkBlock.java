package net.daplumer.fermenters_delight.blocks.custom;

import com.mojang.serialization.MapCodec;
import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.fermenters_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.fermenters_delight.initializers.FermentersDelightComponentTypes;
import net.daplumer.fermenters_delight.mixin.BasicItemModelMixin;
import net.daplumer.fermenters_delight.mixin.ItemModelManagerAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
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
import java.util.function.UnaryOperator;

import static net.daplumer.fermenters_delight.utils.VoxelShapePropertyKt.createSouthShape;

@SuppressWarnings("DataFlowIssue")
public class AlcoholicDrinkBlock extends Block implements BlockEntityProvider {
	public static VoxelShape createFromImage(Identifier modelId){
		ItemModel model = ((ItemModelManagerAccessor) MinecraftClient.getInstance().getItemModelManager()).getModelGetter().apply(modelId);
		if(model instanceof BasicItemModelMixin basicModel){

			ArrayList<Vector3f> quadPositions = new ArrayList<>(basicModel.getQuads().size() - 2);
			basicModel.getQuads().stream().filter(quad -> (quad.face().getAxis() != Direction.Axis.Z)).forEach(quad -> BakedQuadFactory.calculatePosition(quad.vertexData(), quadPositions::add));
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
		return new AlcoholicDrinkBlockEntity(pos,state);
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		ItemStack stack = world.getBlockEntity(pos, FermentersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).orElseThrow().drinkData.toItem();
		stack.getItem().postProcessComponents(stack);
		return stack;
	}

	@Override
	public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.onPlaced(world, pos, state, placer, itemStack);
		BlockEntity entity = world.getBlockEntity(pos);
		if(entity instanceof AlcoholicDrinkBlockEntity alcoholDrink){
			alcoholDrink.drinkData = itemStack.getOrDefault(FermentersDelightComponentTypes.CONSUME_DATA, AlcoholicDrinkData.EMPTY);
			alcoholDrink.drinkId = alcoholDrink.drinkData.modelId();
			alcoholDrink.shape = createFromImage(alcoholDrink.drinkId);
			alcoholDrink.markDirty();
		}
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		VoxelShape NULL = super.getOutlineShape(state,world,pos,context);
		AlcoholicDrinkBlockEntity entity = world.getBlockEntity(pos, FermentersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).orElse(null);
		if(entity == null) return NULL;
		if(entity.drinkData == null) return NULL;
		if(entity.shape == null) entity.shape = createFromImage(entity.drinkData.modelId());
		return VoxelShapes.transform(entity.shape,DirectionTransformation.fromRotations(AxisRotation.R0,AxisRotation.values()[state.get(FACING).getHorizontalQuarterTurns()]));
	}

	@Override
	protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
		if(player.isSneaking() && player.getMainHandStack().isEmpty()){
			player.setStackInHand(Hand.MAIN_HAND, getPickStack(world, pos, world.getBlockState(pos), false));
			world.removeBlock(pos,false);
			return ActionResult.SUCCESS;
		}
		return super.onUse(state, world, pos, player, hit);
	}

	@Override
	protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if(stack.getCount() < stack.getMaxCount()){
			if (stack.isOf(FermentersDelight.ALCOHOL_DRINK)){
				if(stack.get(FermentersDelightComponentTypes.CONSUME_DATA).id().equals(world.getBlockEntity(pos, FermentersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).orElseThrow().drinkId)) {
					stack.increment(1);
					world.removeBlock(pos, false);
					return ActionResult.SUCCESS;
				}
			}
		}
		return super.onUseWithItem(stack, state, world, pos, player, hand, hit);
	}
}
