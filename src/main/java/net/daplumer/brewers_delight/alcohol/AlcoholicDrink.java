package net.daplumer.brewers_delight.alcohol;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.alcohol.cups.AlcoholCup;
import net.daplumer.brewers_delight.alcohol.effects.AlcoholConsumeEffect;
import net.daplumer.brewers_delight.blocks.block_entities.AlcoholicDrinkBlockEntity;
import net.daplumer.brewers_delight.datagen.tools.json.AlcoholicDrinkBuilder;
import net.daplumer.brewers_delight.initializers.BrewersDelightBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.component.type.UseRemainderComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipData;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

import static net.daplumer.brewers_delight.initializers.BrewersDelightComponentTypes.CONSUME_DATA;

public class AlcoholicDrink extends BlockItem {

    public AlcoholicDrink(Settings settings) {
        super(BrewersDelightBlocks.ALCOHOL_DRINK,settings);
    }

    @Override
    public void postProcessComponents(ItemStack stack) {
        super.postProcessComponents(stack);
        AlcoholicDrinkData data = stack.getOrDefault(CONSUME_DATA, AlcoholicDrinkData.EMPTY);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
        stack.set(DataComponentTypes.USE_REMAINDER, new UseRemainderComponent( data.alcoholCup().asItem()));
    }
    public static ItemStack ofData(AlcoholicDrinkData data){
        ItemStack stack = BrewersDelight.ALCOHOL_DRINK.getDefaultStack();
        stack.set(CONSUME_DATA, data);
        stack.set(DataComponentTypes.ITEM_NAME, Text.translatable("item." + data.id().getNamespace() + "." + data.id().getPath()));
        stack.set(DataComponentTypes.ITEM_MODEL, data.modelId());
        stack.set(DataComponentTypes.FOOD, new FoodComponent(data.nutrition(),data.saturation(), true));
        stack.set(DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().consumeEffect(AlcoholConsumeEffect.INSTANCE).sound(data.drinkSound()).build());
        stack.set(DataComponentTypes.USE_REMAINDER, new UseRemainderComponent( data.alcoholCup().asItem()));
        return stack;
    }
    public static ItemStack forDisplay(Identifier id){
        return ofData(AlcoholicDrinkBuilder.virgin(AlcoholCup.CUP).build(id));
    }
    public static ItemStack forDisplay(String id){
        return ofData(AlcoholicDrinkBuilder.virgin(AlcoholCup.CUP).build(Identifier.of(BrewersDelight.MOD_ID,id)));
    }

    @Override
    public Optional<TooltipData> getTooltipData(ItemStack stack) {
        return stack.contains(CONSUME_DATA)? Optional.of(AlcoholTooltipData.of(stack.get(CONSUME_DATA).consumeEffect())):Optional.empty();
    }

    @Override
    public Block getBlock() {
        return BrewersDelightBlocks.ALCOHOL_DRINK;
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return Objects.requireNonNullElse(stack.get(CONSUME_DATA), AlcoholicDrinkData.EMPTY).alcoholCup().asItem();
    }

    @Override
    protected boolean canPlace(ItemPlacementContext context, BlockState state) {
        if(!context.getWorld().isTopSolid(context.getBlockPos().down(), context.getPlayer())) return false;
        return super.canPlace(context, state);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if(context.getPlayer() != null)
            if(!context.getPlayer().isSneaking() && context.getStack().getCount() < context.getStack().getMaxCount())
                if(context.getStack().get(CONSUME_DATA).id() == context.getWorld().getBlockEntity(context.getBlockPos(),BrewersDelight.ALCOHOL_DRINK_BLOCK_ENTITY_TYPE).map(entity -> entity.drinkData.id()).orElse(null)) return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
        return super.useOnBlock(context);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        UseCooldownComponent useCooldownComponent = new UseCooldownComponent(.5F);
        ItemStack stack1 = super.finishUsing(stack, world, user);
        useCooldownComponent.set(stack, user);
        useCooldownComponent.set(stack1, user);
        return stack1;
    }
}