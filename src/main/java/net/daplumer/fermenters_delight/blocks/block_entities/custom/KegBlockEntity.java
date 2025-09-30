package net.daplumer.fermenters_delight.blocks.block_entities.custom;

import net.daplumer.fermenters_delight.FermentersDelight;
import net.daplumer.fermenters_delight.blocks.screens.KegScreenHandler;
import net.daplumer.fermenters_delight.recipe.ModRecipeTypes;
import net.daplumer.fermenters_delight.recipe.custom.FermentationRecipe;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("DataFlowIssue")
public class KegBlockEntity extends LockableContainerBlockEntity implements SidedInventory {
    private FermentationRecipe currentRecipe;
    protected ItemStack heldStack = ItemStack.EMPTY;
    protected byte fermentationProgress = 0;
    public KegBlockEntity(BlockPos pos, BlockState state) {
        super(FermentersDelight.KEG_BLOCK_ENTITY_TYPE, pos, state);
    }
    public int[] getAvailableSlots(Direction side) {
        return side.getAxis() == Direction.Axis.Y || side.getAxis() == getCachedState().get(Properties.HORIZONTAL_FACING).getAxis()?new int[]{0}:new int[]{};
    }
    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        if((dir.getAxis() == getCachedState().get(Properties.HORIZONTAL_FACING).getAxis())) return hasRecipe(stack) && heldStack.isEmpty();
        if(dir == Direction.UP) return hasRecipe(stack) && heldStack.isEmpty();

        return false;
    }
    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return dir == Direction.DOWN &! (hasRecipe(stack));
    }
    @Override
    public int size() {
        return 1;
    }
    public boolean hasRecipe(ItemStack stack){
        return world.getServer().getRecipeManager().getFirstMatch(ModRecipeTypes.FERMENTING, new SingleStackRecipeInput(stack), world).isPresent();
    }
    @Override
    public boolean isEmpty() {
        return heldStack.isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        return slot == 0?heldStack:ItemStack.EMPTY;
    }
    @Override
    public ItemStack removeStack(int slot, int amount) {
        return amount !=0? removeStack(slot):ItemStack.EMPTY;
    }
    @Override
    public ItemStack removeStack(int slot) {
        if(slot == 0){
            ItemStack stack = heldStack;
            heldStack = ItemStack.EMPTY;
            fermentationProgress = 0;
            return stack;
        }
        return ItemStack.EMPTY;
    }
    @Override
    public void setStack(int slot, ItemStack stack) {
        if(slot == 0) {heldStack = stack; fermentationProgress = 0;}
    }
    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }
    @Override
    public void clear() {
        heldStack = ItemStack.EMPTY;

    }

    @Override
    protected ScreenHandler createScreenHandler(int syncId, PlayerInventory playerInventory) {
        return new KegScreenHandler(syncId,playerInventory,this);
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        heldStack = view.read("held_item",ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        fermentationProgress = view.getByte("fermentation_progress", (byte) 0);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.put("held_item",ItemStack.OPTIONAL_CODEC,heldStack);
        view.putByte("fermentation_progress", fermentationProgress);
    }

    @Override
    protected Text getContainerName() {
        return Text.translatable("container.fermenters_delight.keg");
    }

    @Override
    protected DefaultedList<ItemStack> getHeldStacks() {
        return DefaultedList.copyOf(heldStack,heldStack);
    }

    @Override
    protected void setHeldStacks(DefaultedList<ItemStack> inventory) {
        heldStack = inventory.getFirst();
    }

    public void randomTick(ServerWorld world) {
        for (int horizontal = -1; horizontal <= 1; horizontal++){
            for(int y = -1; y <= 1; y++){
                for (int x = -1; x <= 0; x++){
                    Direction facing = getCachedState().get(Properties.HORIZONTAL_FACING);
                    BlockPos thisPos = getPos().toImmutable();
                    BlockPos pos = thisPos.offset(facing, x).offset(facing.rotateYClockwise(), horizontal).up(y);
                    world.getBlockEntity(pos, FermentersDelight.KEG_BLOCK_ENTITY_TYPE).ifPresent(KegBlockEntity::incrementFermentationProgress);
                }
            }
        }
    }
    private void incrementFermentationProgress(){
        if(currentRecipe == null) currentRecipe = world.getServer().getRecipeManager().getFirstMatch(ModRecipeTypes.FERMENTING, new SingleStackRecipeInput(heldStack), world).map(RecipeEntry::value).orElse(null);
        if( currentRecipe != null) if(!currentRecipe.ingredient().test(heldStack)) {currentRecipe = world.getServer().getRecipeManager().getFirstMatch(ModRecipeTypes.FERMENTING, new SingleStackRecipeInput(heldStack), getWorld()).map(RecipeEntry::value).orElse(null);fermentationProgress = 0;}
        if (currentRecipe != null) {
            if (fermentationProgress == -1) heldStack = currentRecipe.getResult().asStack();
            fermentationProgress++;
            markDirty();
        }

    }

}
