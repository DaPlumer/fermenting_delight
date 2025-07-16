package net.daplumer.brewing.blocks;

import net.daplumer.brewing.alcohol.RegistryProperty;
import net.daplumer.brewing.items.Mash;
import net.minecraft.block.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.potion.Potions;
import net.minecraft.registry.Registries;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.StringIdentifiable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class BrewingPot extends Block{
    public static final EnumProperty<Contents> CONTENTS = EnumProperty.of("contents",Contents.class);
    public static final RegistryProperty<Mash> MASHES = new RegistryProperty<>("mash", Mash.class, Mash.MASHES);
    public static final VoxelShape SHAPE = Block.createColumnShape(12,0,9);


    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    public BrewingPot(Settings settings) {
        super(settings);
    }
    public static boolean isAboveHeatSource(World world, BlockPos pos){ //make work better
        BlockPos down = pos.down();
        BlockState state = world.getBlockState(down);
        if(state.getBlock() instanceof AbstractFurnaceBlock || state.getBlock() instanceof CampfireBlock) return state.get(Properties.LIT);
        return false;
    }


    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        super.appendProperties(builder);
        builder.add(CONTENTS, MASHES, Properties.HORIZONTAL_AXIS);
    }

    @Override
    protected ActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        Contents contents = state.get(CONTENTS);
        if(stack.isOf(Items.POTION) && contents.equals(Contents.EMPTY)){
            if(stack.get(DataComponentTypes.POTION_CONTENTS).matches(Potions.WATER)){
                player.setStackInHand(hand,Items.GLASS_BOTTLE.getDefaultStack());
                world.setBlockState(pos,state.with(CONTENTS, Contents.WATER));
                return ActionResult.SUCCESS;
            }
        }
        if(stack.isOf(Items.GLASS_BOTTLE) &! contents.equals(Contents.EMPTY)){

            ItemStack added = contents.equals(Contents.SLUDGE)?state.get(MASHES).getDefaultStack():Items.POTION.getDefaultStack();
            if(stack.getCount() == 1) player.setStackInHand(hand, added);
            else{
                stack.decrementUnlessCreative(1,player);
                player.giveOrDropStack(added);
            }
            world.setBlockState(pos, state.with(CONTENTS, Contents.EMPTY));
            return ActionResult.SUCCESS;
        }
        if(!isAboveHeatSource(world,pos)) return ActionResult.FAIL;
        if(Mash.MASHES.containsId(Registries.ITEM.getId(stack.getItem())) && contents.equals(Contents.WATER)){
            world.setBlockState(pos,state.with(CONTENTS,Contents.SLUDGE).with(MASHES,Mash.getOf(stack.getItem())));
            stack.decrementUnlessCreative(1, player);
            return ActionResult.CONSUME;
        }
        return ActionResult.PASS_TO_DEFAULT_BLOCK_ACTION;
    }

    @Override
    public @Nullable BlockState getPlacementState(ItemPlacementContext ctx) {
        return super.getPlacementState(ctx).with(Properties.HORIZONTAL_AXIS, ctx.getHorizontalPlayerFacing().getAxis());
    }
    public enum Contents implements StringIdentifiable{
        EMPTY("empty"),
        WATER("water"),
        SLUDGE("sludge");
        private final String name;

        Contents(String name) {
            this.name = name;
        }
        @Override
        public String asString() {
            return name;
        }
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        if(state.get(CONTENTS) == Contents.WATER && isAboveHeatSource(world,pos)){
            addParticles(ParticleTypes.BUBBLE_POP,pos,world,random);
        }
    }
    protected void addParticles(ParticleEffect effect, BlockPos pos, World world, Random random){
        for(int i = 0; i < random.nextBetween(1,3); i++){
            addParticle(effect,pos,world,random);
        }
    }
    protected void addParticle(ParticleEffect effect, BlockPos pos, World world, Random random){
        double x = pos.getX()+.5 + (random.nextDouble()-.5)*.5;
        double y = pos.getY()+.6;
        double z = pos.getZ()+.5 + (random.nextDouble()-.5)*.5;
        world.addImportantParticleClient(effect,x,y,z,0,0,0);
    }
}
