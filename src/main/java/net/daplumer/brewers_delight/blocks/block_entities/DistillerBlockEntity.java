package net.daplumer.brewers_delight.blocks.block_entities;

import net.daplumer.brewers_delight.BrewersDelight;
import net.daplumer.brewers_delight.ModDataComponentTypes;
import net.daplumer.brewers_delight.alcohol.AlcoholicDrinkData;
import net.daplumer.brewers_delight.blocks.screens.DistillerScreenHandler;
import net.daplumer.brewers_delight.recipe.ModRecipePropertySets;
import net.daplumer.brewers_delight.recipe.ModRecipeTypes;
import net.daplumer.brewers_delight.recipe.custom.DistillerRecipe;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

import static net.daplumer.brewers_delight.recipe.ModRecipeSerializers.DISTILLATION_RECIPE_CODEC;

public class DistillerBlockEntity extends LockableContainerBlockEntity implements SidedInventory, BlockEntityTicker<DistillerBlockEntity> {
    protected ItemStack input  = ItemStack.EMPTY;
    protected ItemStack output = ItemStack.EMPTY;
    protected ItemStack fuel   = ItemStack.EMPTY;
    protected ItemStack ghostStack = ItemStack.EMPTY;
    protected ItemStack containerStack = ItemStack.EMPTY;
    protected ItemStack leftoverStack = ItemStack.EMPTY;
    protected @Nullable DistillerRecipe currentRecipe = null;
    protected int storedFuel = 0;
    protected int progress = 0;
    protected int evaporationSpeed = 0;


    public DistillerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BrewersDelight.DISTILLER_BLOCK_ENTITY_TYPE, blockPos, blockState);
    }

    @Override
    protected Text getContainerName() {
        return Text.translatable("container.brewers_delight.distiller");
    }


    public void updateRecipe(){
        if(currentRecipe == null &! world.isClient() && ghostStack.isEmpty()){
            currentRecipe = ((ServerWorld) world).getRecipeManager().getFirstMatch(ModRecipeTypes.DISTILLING, new SingleStackRecipeInput(input), world).map(RecipeEntry::value).orElse(null);
        }

    }
    @Override
    protected DefaultedList<ItemStack> getHeldStacks() {
        return DefaultedList.copyOf(output, ghostStack, fuel, input, containerStack);
    }
    protected boolean canInsertInputStack(ItemStack stack){
        return world.getRecipeManager().getPropertySet(ModRecipePropertySets.DISTILLING).canUse(stack);


    }

    @Override
    protected void setHeldStacks(DefaultedList<ItemStack> inventory) {
        output = inventory.get(0);
        ghostStack = inventory.get(1);
        fuel = inventory.get(2);
        input = inventory.get(3);
        containerStack = inventory.get(4);
        leftoverStack = inventory.get(5);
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
                    case 2 -> Optional.ofNullable(currentRecipe).map(DistillerRecipe::getTime).orElse(Integer.MAX_VALUE);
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
                return 3;
            }
        });
    }
    @Override
    public int size() {
        return 6;
    }

    /**
     * {@return the available slot positions that are reachable from a given side}
     *
     * @param side
     */
    @Override
    public int[] getAvailableSlots(Direction side) {
        if(side == getCachedState().get(Properties.HORIZONTAL_FACING).getOpposite()) return new int[]{4};
        if(side.getAxis().isHorizontal() && side.getAxis() != getCachedState().get(Properties.HORIZONTAL_FACING).getAxis()) return new int[]{2};
        return switch (side){
            case Direction.UP -> new int[]{3};
            case Direction.DOWN -> new int[]{0,5};
            default -> new int[]{};
        };
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return switch (slot){
            case 0 -> false;
            case 1 -> false;
            case 2 -> stack.isOf(Items.BLAZE_POWDER);
            case 3 -> canInsertInputStack(stack);
            case 4 -> currentRecipe == null || (currentRecipe.getResult().alcoholCup() == stack.get(ModDataComponentTypes.CUP));
            case 5 -> false;
			default -> throw new IllegalStateException("Unexpected value: " + slot);
		};

    }
    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return slot == 0 || slot == 5;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        switch (slot){
            case 0 -> output = stack;
            case 1 -> ghostStack = stack;
            case 2 -> fuel = stack;
            case 3 -> input = stack;
            case 4 -> containerStack = stack;
            case 5 -> leftoverStack = stack;
        }
    }

    @Override
    public ItemStack getStack(int slot) {
        return switch (slot){
            case 0 -> output;
            case 1 -> ghostStack;
            case 2 -> fuel;
            case 3 -> input;
            case 4 -> containerStack;
            case 5 -> leftoverStack;
            default -> throw new IllegalStateException("Unexpected value: " + slot);
        };
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        output = view.read("output", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        ghostStack = view.read("ghost_stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        fuel = view.read("fuel", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        input = view.read("input", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        containerStack = view.read("container_stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        leftoverStack = view.read("leftover_stack", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        currentRecipe = view.read("current_recipe", DISTILLATION_RECIPE_CODEC.codec()).orElse(null);
        storedFuel = view.getInt("stored_fuel", 0);
        progress = view.getInt("progress", 0);
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.put("output", ItemStack.OPTIONAL_CODEC, output);
        view.put("ghost_stack", ItemStack.OPTIONAL_CODEC, ghostStack);
        view.put("fuel", ItemStack.OPTIONAL_CODEC, fuel);
        view.put("input", ItemStack.OPTIONAL_CODEC, input);
        view.put("container_stack", ItemStack.OPTIONAL_CODEC, containerStack);
        view.put("leftover_stack", ItemStack.OPTIONAL_CODEC, leftoverStack);
        if(currentRecipe != null) view.put("current_recipe", DISTILLATION_RECIPE_CODEC.codec(), currentRecipe);
        view.putInt("stored_fuel", storedFuel);
        view.putInt("progress", progress);
    }

    @Override
    public void clear() {
        output = ItemStack.EMPTY;
        ghostStack = ItemStack.EMPTY;
        fuel = ItemStack.EMPTY;
        input = ItemStack.EMPTY;
        containerStack = ItemStack.EMPTY;
        leftoverStack = ItemStack.EMPTY;
    }

    @Override
    public boolean isEmpty() {
        return input.isEmpty() && output.isEmpty() && fuel.isEmpty() && ghostStack.isEmpty() && containerStack.isEmpty() && leftoverStack.isEmpty();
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
            case 0 -> output = ItemStack.EMPTY;
            case 1 -> ghostStack = ItemStack.EMPTY;
            case 2 -> fuel = ItemStack.EMPTY;
            case 3 -> input = ItemStack.EMPTY;
            case 4 -> containerStack = ItemStack.EMPTY;
            case 5 -> leftoverStack = ItemStack.EMPTY;
        }
        return slot < size()?stack:ItemStack.EMPTY;
    }

    @Override
    public void tick(World world, BlockPos pos, BlockState state, DistillerBlockEntity blockEntity) {
        if(storedFuel <= 0 &! fuel.isEmpty()){
            fuel.decrement(1);
            storedFuel += 1200;
        }
        tryDistillingThings();
        updateRecipe();
        if(canProgressTick()) {
            progress += calculateProgressRate(world, pos);
            if(progress > currentRecipe.getTime()){
                progress = 0;
                if(ghostStack.isEmpty())
                    ghostStack = currentRecipe.getResult().toItem();
                else ghostStack.increment(1);
                if(leftoverStack.isEmpty()) leftoverStack = BrewersDelight.SLUDGE.getDefaultStack();
                else leftoverStack.increment(1);

                input.decrement(1);
                tryDistillingThings();
            }
            markDirty();
        } else progress = 0;



    }
    public int calculateProgressRate(World world, BlockPos pos){
        int tally = 0;
        Biome biome = world.getBiome(pos).value();
        if(biome.getTemperature() == 2) tally += 1;
        if(storedFuel > 0) tally += 7;
        if(world.getDimension().ultrawarm()) tally += 5;
        evaporationSpeed = tally;
        return tally;
    }

    @Override
    public void onBlockReplaced(BlockPos pos, BlockState oldState) {
		if (this.world != null) {
            ItemScatterer.spawn(this.world, pos, DefaultedList.copyOf(input, input,fuel,output,containerStack));
        }
    }
    public boolean canProgressTick(){
        if(currentRecipe == null) return false;
        if(!currentRecipe.ingredient().test(input)) return false;

        if(!ghostStack.isEmpty()){
            if(ghostStack.get(ModDataComponentTypes.CONSUME_DATA) != currentRecipe.getResult()) return false;
            if(ghostStack.getMaxCount() == ghostStack.getCount()) return false;
        }
        if(!leftoverStack.isEmpty()){
            if(leftoverStack.getMaxCount() == leftoverStack.getCount()) return false;
        }
        return true;
    }
    public void tryDistillingThings(){
        if(ghostStack.isEmpty()) return;
        if(containerStack.isEmpty()) return;
        AlcoholicDrinkData data = ghostStack.get(ModDataComponentTypes.CONSUME_DATA);
        if(containerStack.get(ModDataComponentTypes.CUP) == data.alcoholCup()){
            int itemsCrafted = Math.min(containerStack.getCount(), ghostStack.getCount());
            if(!output.isEmpty()) itemsCrafted = Math.min(itemsCrafted, output.getMaxCount() - output.getCount());
            if (output.isEmpty()) output = currentRecipe.getResult().toItem().copyWithCount(itemsCrafted);
            else output.increment(itemsCrafted);
            ghostStack.decrement(itemsCrafted);
            containerStack.decrement(itemsCrafted);
        }
    }
}
