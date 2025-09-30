package net.daplumer.fermenters_delight.blocks.block_entities;

import net.daplumer.fermenters_delight.alcohol.AlcoholicDrink;
import net.daplumer.fermenters_delight.blocks.custom.AlcoholicDrinkBlock;
import net.daplumer.fermenters_delight.mixin.BasicItemModelMixin;
import net.daplumer.fermenters_delight.mixin.ItemModelManagerAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BakedQuadFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.List;

@Environment(EnvType.CLIENT)
public class AlcoholicDrinkBlockEntityRenderer implements BlockEntityRenderer<AlcoholicDrinkBlockEntity> {

	public AlcoholicDrinkBlockEntityRenderer(BlockEntityRendererFactory.Context ignoredContext){}
	@Override
	public void render(AlcoholicDrinkBlockEntity entity, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, Vec3d cameraPos) {
		Identifier data = entity.drinkId;
		if(data != null) {
			matrices.push();
			matrices.translate(0.5, 1/8F, 0.5);
			Direction dir = entity.getCachedState().get(AlcoholicDrinkBlock.FACING);
			matrices.translate(dir.getOffsetX()/32F,0,dir.getOffsetZ()/32F);
			Direction facing = entity.getCachedState().get(Properties.HORIZONTAL_FACING);
			if (((ItemModelManagerAccessor)MinecraftClient.getInstance().getItemModelManager()).getModelGetter().apply(data) instanceof BasicItemModelMixin getter)
			{
				List<BakedQuad> quads = getter.getQuads();
			quads = quads.stream().filter(quad -> quad.face() == Direction.DOWN).toList();
			final float[] minY = {Float.MAX_VALUE};

			quads.forEach(quad -> BakedQuadFactory.calculatePosition(quad.vertexData(),val -> minY[0] = Math.min(minY[0],val.y )));
			matrices.translate(0, 0.375 - minY[0],0);
			}
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(facing.getHorizontalQuarterTurns() * 90 - ((facing.getAxis() == Direction.Axis.X)?180:0)));

			MinecraftClient.getInstance().getItemRenderer().renderItem(AlcoholicDrink.forDisplay(data), ItemDisplayContext.NONE, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
			matrices.pop();
		}
	}
}
