package net.lerariemann.infinity.block.custom;

import com.mojang.serialization.MapCodec;
import net.lerariemann.infinity.util.PlatformMethods;
import net.minecraft.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

public class AntBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<AntBlock> CODEC = simpleCodec(AntBlock::new);

    public AntBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    private static boolean inverseExists(Block down) {
        var s = BuiltInRegistries.BLOCK.wrapAsHolder(down).getRegisteredName();
        var state = down.defaultBlockState();
        if (PlatformMethods.isInBlack(state)) {
            return BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(s.replace("black", "white")));
        }
        if (PlatformMethods.isInWhite(state)) {
            return BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(s.replace("white", "black")));
        }
        return false;
    }
    public static boolean isSafeToRecolor(Level world, BlockPos pos) {
        return inverseExists(world.getBlockState(pos).getBlock()) && (world.getBlockEntity(pos) == null);
    }

    public static Block recolor(Block down, boolean toWhite) {
        String s = BuiltInRegistries.BLOCK.wrapAsHolder(down).getRegisteredName();
        var state = down.defaultBlockState();
        if (PlatformMethods.isInBlack(state)) {
            return toWhite ? BuiltInRegistries.BLOCK.getValue(ResourceLocation.parse(s.replace("black", "white"))) : down;
        }
        if (PlatformMethods.isInWhite(state)) {
            return toWhite ? down : BuiltInRegistries.BLOCK.getValue(ResourceLocation.parse(s.replace("white", "black")));
        }
        return null;
    }

    @Nullable
    public static Clockwiseness getCW(Block down) {
        String s = BuiltInRegistries.BLOCK.wrapAsHolder(down).getRegisteredName();
        if (s.contains("black")) {
            return Clockwiseness.CCW;
        }
        if (s.contains("white")) {
            return Clockwiseness.CW;
        }
        return null;
    }

    @Override
    public void tick(BlockState state, ServerLevel world, BlockPos pos, net.minecraft.util.RandomSource random) {
        super.tick(state, world, pos, random);
        if (isSafeToRecolor(world, pos.below())) {
            this.safeMove(state, world, pos);
        }
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return move(state, world, pos);
    }

    private InteractionResult move(BlockState blockState, Level world, BlockPos pos) {
        if (isSafeToRecolor(world, pos.below())) return safeMove(blockState, world, pos);
        return InteractionResult.FAIL;
    }

    private InteractionResult safeMove(BlockState blockState, Level world, BlockPos pos) {
        BlockState down = world.getBlockState(pos.below());
        Clockwiseness clockwiseness = getCW(down.getBlock());
        if (clockwiseness == null) return InteractionResult.FAIL;
        Direction direction = blockState.getValue(FACING);
        Direction direction2 = clockwiseness == Clockwiseness.CW ? direction.getClockWise() : direction.getCounterClockWise();
        BlockPos blockPos = pos.relative(direction2);
        if (world.isUnobstructed(blockState, blockPos, CollisionContext.empty()) && world.getBlockState(blockPos).canBeReplaced()) {
            switch (clockwiseness) {
                case CW:
                    world.setBlock(pos.below(), recolor(down.getBlock(), false).withPropertiesOf(down), 19);
                    world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    world.setBlock(blockPos, blockState.setValue(FACING, direction2), 3);
                    break;
                case CCW:
                    world.setBlock(pos.below(), recolor(down.getBlock(), true).withPropertiesOf(down), 19);
                    world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    world.setBlock(blockPos, blockState.setValue(FACING, direction2), 3);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }
    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
        world.scheduleTick(pos, this, 1);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    public enum Clockwiseness {
        CW,
        CCW
    }
}
