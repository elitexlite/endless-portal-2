package net.lerariemann.infinity.block.custom;

import com.mojang.serialization.MapCodec;
import net.lerariemann.infinity.block.entity.ChromaticBlockEntity;
import net.lerariemann.infinity.registry.core.ModBlocks;
import net.lerariemann.infinity.registry.core.ModItems;
import net.minecraft.block.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class IridescentBlock extends Block {
    public static int num_models = 24;
    public static final IntegerProperty COLOR_OFFSET = IntegerProperty.create("color", 0, num_models - 1);
    public static final MapCodec<IridescentBlock> CODEC = simpleCodec(IridescentBlock::new);

    public IridescentBlock(BlockBehaviour.Properties settings) {
        super(settings);
        this.registerDefaultState(defaultBlockState().setValue(COLOR_OFFSET, 0));
    }

    @Override
    public MapCodec<? extends IridescentBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(COLOR_OFFSET);
    }

    @Nullable
    public BlockState toStatic(BlockState state) {
        return ModBlocks.CHROMATIC_WOOL.get().defaultBlockState();
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.STAR_OF_LANG.get())) {
            BlockState state1 = toStatic(state);
            if (state1 != null) {
                world.setBlockAndUpdate(pos, state1);
                if (world.getBlockEntity(pos) instanceof ChromaticBlockEntity cbe) {
                    cbe.setColor(state.getValue(COLOR_OFFSET)*(360 / num_models), 255, 255, null);
                }
                world.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 1f, 1f);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useWithoutItem(state, world, pos, player, hit);
    }

    public static class Carpet extends IridescentBlock {
        protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

        public Carpet(Properties settings) {
            super(settings);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
            return SHAPE;
        }

        @Override
        protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess tickView, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
            return !state.canSurvive(world, pos)
                    ? Blocks.AIR.defaultBlockState()
                    : super.updateShape(state, world, tickView, pos, direction, neighborPos, neighborState, random);
        }

        @Override
        protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
            return !world.isEmptyBlock(pos.below());
        }

        @Override
        public BlockState toStatic(BlockState state) {
            return ModBlocks.CHROMATIC_CARPET.get().defaultBlockState();
        }
    }
}
