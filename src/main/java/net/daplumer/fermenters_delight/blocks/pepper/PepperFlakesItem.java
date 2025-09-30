package net.daplumer.fermenters_delight.blocks.pepper;

import net.daplumer.fermenters_delight.initializers.FermentersDelightBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Direction;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.utility.TextUtils;

public class PepperFlakesItem extends BlockItem {
	public PepperFlakesItem( Settings settings) {
		super(FermentersDelightBlocks.PEPPER_PLANT_END, settings);
	}

	@Override
	protected boolean canPlace(ItemPlacementContext context, BlockState state) {
		return super.canPlace(context, state) && context.getWorld().getBlockState(context.getBlockPos()).isOf(ModBlocks.ROPE.get());
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		ActionResult result = this.place(new ItemPlacementContext(context));
		if (result.equals(ActionResult.FAIL)) {
			PlayerEntity player = context.getPlayer();
			BlockState targetState = context.getWorld().getBlockState(context.getBlockPos());
			if (player != null && context.getSide().getAxis().equals(Direction.Axis.Y) && (targetState.isIn(BlockTags.DIRT) || targetState.getBlock() instanceof FarmlandBlock)) {
				player.sendMessage(Text.translatable("fermenters_delight.block.chili_pepper.invalid_placement"), true);
			}
		}
		return !result.isAccepted() ? this.use(context.getWorld(), context.getPlayer(), context.getHand()) : result;
	}
}
