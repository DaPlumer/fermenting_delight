package net.daplumer.brewing.blocks.block_entities;

import net.daplumer.brewing.Brewing;
import net.daplumer.brewing.blocks.Distiller;
import net.daplumer.brewing.blocks.screens.DistillerScreenHandler;
import net.daplumer.brewing.recipe.ModRecipeTypes;
import net.daplumer.brewing.recipe.custom.DistillerRecipe;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.input.SingleStackRecipeInput;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.jetbrains.annotations.Nullable;

public class DistillerBlockEntity extends LockableContainerBlockEntity implements SidedInventory, BlockEntityTicker<DistillerBlockEntity> {
    public static final int EVAPORATION_TIME = 3600;
    protected ItemStack input  = ItemStack.EMPTY;
    protected ItemStack output = ItemStack.EMPTY;
    protected ItemStack fuel   = ItemStack.EMPTY;
    protected @Nullable DistillerRecipe currentRecipe = null;
    protected int storedFuel = 0;
    protected int progress = 0;
    protected int evaporationSpeed = 0;

    public DistillerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(Brewing.DISTILLER_BLOCK_ENTITY_TYPE, blockPos, blockState);
    }

    @Override
    protected Text getContainerName() {
        return Text.translatable("container.brewing.distiller");
    }

    @Override
    protected DefaultedList<ItemStack> getHeldStacks() {
        return DefaultedList.copyOf(input, input, output, fuel);
    }

    @Override
    protected void setHeldStacks(DefaultedList<ItemStack> inventory) {
        input = inventory.get(0);
        output = inventory.get(1);
        fuel = inventory.get(2);
    }


    public void setInput(ItemStack input) {this.input = input;}
    public void setOutput(ItemStack output) {this.output = output;}
    public ItemStack getInput() {return input;}
    public ItemStack getOutput() {return output;}

    @Override
    protected ScreenHandler createScreenHandler(int syncId, PlayerInventory playerInventory) {
        return new DistillerScreenHandler(syncId, playerInventory, this, new PropertyDelegate() {
            @Override
            public int get(int index) {
                return switch (index){
                    case 0 -> progress;
                    case 1 -> storedFuel;
                    default -> throw new IllegalStateException("Unexpected value: " + index);
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index){
                    case 0 -> progress = value;
                    case 1 -> storedFuel = value;
                }
            }

            @Override
            public int size() {
                return 2;
            }
        });
    }
    @Override
    public int size() {
        return 3;
    }

    /**
     * {@return the available slot positions that are reachable from a given side}
     *
     * @param side
     */
    @Override
    public int[] getAvailableSlots(Direction side) {
        if(side == getCachedState().get(Properties.HORIZONTAL_FACING).getOpposite()) return new int[]{2};
        return switch (side){
            case Direction.UP -> new int[]{0};
            case Direction.DOWN -> new int[]{0,1};
            default -> new int[]{};
        };
    }
    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        if(dir == getCachedState().get(Properties.HORIZONTAL_FACING).getOpposite()) return stack.isOf(Items.BLAZE_POWDER);
        return getInput().isEmpty() && Distiller.RECIPIE_MAP.containsKey(stack.getItem());

    }
    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return !Distiller.RECIPIE_MAP.containsKey(stack.getItem());
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        switch (slot){
            case 0 -> input = stack;
            case 1 -> output = stack;
            case 2 -> fuel = stack;
        }
        if(slot != 2) progress = 0;
    }

    @Override
    public ItemStack getStack(int slot) {
        return switch (slot){
            case 0 -> input;
            case 1 -> output;
            case 2 -> fuel;
            default -> throw new IllegalStateException("Unexpected value: " + slot);
        };
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        input = view.read("input", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        output = view.read("output", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        fuel = view.read("fuel", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        storedFuel = view.getInt("stored_fuel", 0);
        progress = view.getInt("progress", 0);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.put("input", ItemStack.OPTIONAL_CODEC, input);
        view.put("output", ItemStack.OPTIONAL_CODEC, output);
        view.put("fuel", ItemStack.OPTIONAL_CODEC, fuel);
        view.putInt("stored_fuel", storedFuel);
        view.putInt("progress", progress);
    }

    @Override
    public void clear() {
        input = ItemStack.EMPTY;
        output = ItemStack.EMPTY;
        fuel = ItemStack.EMPTY;
    }

    @Override
    public boolean isEmpty() {
        return input.isEmpty() && output.isEmpty() && fuel.isEmpty();
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        int amountRemoved = Math.min(getStack(slot).getCount(), amount);
        ItemStack stack = getStack(slot).copyWithCount(amountRemoved);
        getStack(slot).decrement(amountRemoved);
        return stack;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack stack = getStack(slot).copy();
        switch (slot){
            case 0 -> input = ItemStack.EMPTY;
            case 1 -> output = ItemStack.EMPTY;
            case 2 -> fuel = ItemStack.EMPTY;
        }
        return slot < 3?stack:ItemStack.EMPTY;
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state, DistillerBlockEntity blockEntity) {
        if(storedFuel <= 2400 &! fuel.isEmpty()){
            fuel.decrement(1);
            storedFuel += 1200;
        }

        currentRecipe = getWorld().getServer().getRecipeManager().getFirstMatch(ModRecipeTypes.DISTILLING, new SingleStackRecipeInput(input), getWorld()).map(RecipeEntry::value).orElse(null);
        if(currentRecipe != null && output.isOf(Items.GLASS_BOTTLE) && calculateProgressRate(world,pos) > 0){
            if(storedFuel > 0) storedFuel--;
            progress += evaporationSpeed;
            if(progress >= EVAPORATION_TIME){
                progress = 0;
                output = currentRecipe.craft(new SingleStackRecipeInput(input),getWorld().getRegistryManager());
                input = Brewing.SLUDGE.getDefaultStack();
                world.playSoundAtBlockCenterClient(pos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS,1,1,true);
            }
        } else{
            progress = 0;
        }
    }
    public int calculateProgressRate(World world, BlockPos pos){
        int tally = 0;
        Biome biome = world.getBiome(pos).value();
        if(biome.getTemperature() == 2) tally += 1;
        if(storedFuel > 0) tally += 2;
        if(world.getDimension().ultrawarm()) tally += 5;
        evaporationSpeed = tally;
        return tally;
    }
}
