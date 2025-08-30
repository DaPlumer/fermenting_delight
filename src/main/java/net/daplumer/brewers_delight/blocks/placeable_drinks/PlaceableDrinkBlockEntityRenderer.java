package net.daplumer.brewers_delight.blocks.placeable_drinks;

import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.blocks.custom.AlcoholicDrinkBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class PlaceableDrinkBlockEntityRenderer<T extends PlaceableDrinkBlockEntity> implements BlockEntityRenderer<T> {
	public PlaceableDrinkBlockEntityRenderer(BlockEntityRendererFactory.Context context) {}

	@Override
	public void render(PlaceableDrinkBlockEntity entity, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, Vec3d cameraPos) {
		Identifier modelId = entity.heldStack.get(DataComponentTypes.ITEM_MODEL);
		matrices.push();
		matrices.translate(0.5, 1/8F, 0.5);
		Direction dir = entity.getCachedState().get(AlcoholicDrinkBlock.FACING);
		matrices.translate(dir.getOffsetX()/32F,((PlaceableDrinkBlock)entity.getCachedState().getBlock()).getModelYOffset(modelId),dir.getOffsetZ()/32F);
		Direction facing = entity.getCachedState().get(Properties.HORIZONTAL_FACING);

		matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(facing.getHorizontalQuarterTurns() * 90 - ((facing.getAxis() == Direction.Axis.X)?180:0)));

		ItemStack stack = Items.DIRT.getDefaultStack().copy();



		MinecraftClient.getInstance().getItemRenderer().renderItem(entity.heldStack, ItemDisplayContext.NONE, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
		matrices.pop();
	}
}
