package net.daplumer.brewers_delight.blocks.block_entities;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrink;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.blocks.custom.AlcoholicDrinkBlock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.state.property.Properties;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionfc;
@Environment(EnvType.CLIENT)
public class AlcoholicDrinkBlockEntityRenderer implements BlockEntityRenderer<AlcoholDrinkBlockEntity> {
	public AlcoholicDrinkBlockEntityRenderer(BlockEntityRendererFactory.Context context){}
	@Override
	public void render(AlcoholDrinkBlockEntity entity, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, Vec3d cameraPos) {
		Identifier data = entity.drinkId;
		if(data != null) {
			matrices.push();
			// Move the item
			matrices.translate(0.5, 1/8F, 0.5);
			Direction dir = entity.getCachedState().get(AlcoholicDrinkBlock.FACING);
			matrices.translate(dir.getOffsetX()/32F,0,dir.getOffsetZ()/32F);
			matrices.scale(2,2,2);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getCachedState().get(Properties.HORIZONTAL_FACING).getHorizontalQuarterTurns() * 90));
			// Rotate the item
			// Mandatory call after GL calls
			MinecraftClient.getInstance().getItemRenderer().renderItem(AlcoholicDrink.forDisplay(data), ItemDisplayContext.GROUND, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
			matrices.pop();
		}
	}
}
