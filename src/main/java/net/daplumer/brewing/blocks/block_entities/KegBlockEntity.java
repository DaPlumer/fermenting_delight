package net.daplumer.brewing.blocks.block_entities;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.screens.KegScreenHandler;
import net.daplumer.brewing.items.Mash;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.state.property.Properties;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class KegBlockEntity extends LockableContainerBlockEntity implements SidedInventory {
    protected ItemStack heldStack = ItemStack.EMPTY;
    protected byte fermentationProgress = 0;
    public int evaporationSpeed = 0;
    public KegBlockEntity(BlockPos pos, BlockState state) {
        super(Brewing.KEG_BLOCK_ENTITY_TYPE, pos, state);
    }

    /**
     * {@return the available slot positions that are reachable from a given side}
     *
     * @param side
     */
    @Override
    public int[] getAvailableSlots(Direction side) {
        return side.getAxis() == Direction.Axis.Y || side == getCachedState().get(Properties.HORIZONTAL_FACING)?new int[]{0}:new int[]{};
    }

    /**
     * {@return whether the given stack can be inserted into this inventory
     * at the specified slot position from the given direction}
     *
     * @param slot
     * @param stack
     * @param dir
     */
    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        if((dir == getCachedState().get(Properties.HORIZONTAL_FACING))) return stack.getItem() instanceof Mash && heldStack.isEmpty();;
        if(dir == Direction.UP) return stack.getItem() instanceof Mash && heldStack.isEmpty();

        return false;
    }

    /**
     * {@return whether the given stack can be removed from this inventory at the
     * specified slot position from the given direction}
     *
     * @param slot
     * @param stack
     * @param dir
     */
    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return dir == Direction.DOWN &! (stack.getItem() instanceof Mash);
    }
    @Override
    public int size() {
        return 1;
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
        if(slot == 0) heldStack = stack;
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
        return Text.translatable("container.brewing.keg");
    }

    @Override
    protected DefaultedList<ItemStack> getHeldStacks() {
        return DefaultedList.copyOf(heldStack,heldStack);
    }

    @Override
    protected void setHeldStacks(DefaultedList<ItemStack> inventory) {
        heldStack = inventory.getFirst();
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }
    public void randomTick(){
        fermentationProgress++;
        if(fermentationProgress == -128){
            fermentationProgress = 0;
            if(heldStack.getItem() instanceof Mash mash){
                heldStack = mash.getFermentedVersion().updateNonDistilledItemStack(mash.getFermentedVersion().getDefaultStack());
            }
        }
    }


    /**
     * Ticks the block entity.
     *
     * @param world
     * @param pos
     * @param state
     * @param blockEntity
     */
}
