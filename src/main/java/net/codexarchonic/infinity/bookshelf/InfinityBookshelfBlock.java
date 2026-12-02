package net.codexarchonic.infinity.bookshelf;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Infinity Bookshelf. Right-click it and it spits out a signed book.
 *
 * <ul>
 *   <li>Anywhere else: a brand new, randomly generated and randomly named book. Page one is the
 *       text that seeds a dimension, so throwing the book into a portal opens that dimension.</li>
 *   <li>Inside an Endless Portals dimension: the book that was used to open the portal to this
 *       dimension (as recorded in {@code translation_tables.json}).</li>
 * </ul>
 */
public class InfinityBookshelfBlock extends Block {
    /** Minimum ticks between two books for the same player. */
    private static final int COOLDOWN_TICKS = 10;
    private static final Map<UUID, Long> LAST_USE = new ConcurrentHashMap<>();

    public InfinityBookshelfBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        long now = serverLevel.getGameTime();
        Long last = LAST_USE.get(player.getUUID());
        if (last != null && now - last < COOLDOWN_TICKS) {
            return InteractionResult.SUCCESS_SERVER;
        }
        if (LAST_USE.size() > 512) LAST_USE.clear();
        LAST_USE.put(player.getUUID(), now);

        ItemStack book = createBook(serverLevel);
        spit(serverLevel, pos, hit.getDirection(), book);

        serverLevel.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0f,
                0.8f + serverLevel.getRandom().nextFloat() * 0.4f);
        serverLevel.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        serverLevel.sendParticles(ParticleTypes.ENCHANT,
                pos.getX() + 0.5 + hit.getDirection().getStepX() * 0.6,
                pos.getY() + 0.5 + hit.getDirection().getStepY() * 0.6,
                pos.getZ() + 0.5 + hit.getDirection().getStepZ() * 0.6,
                14, 0.3, 0.3, 0.3, 0.6);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Chooses between the dimension's origin book and a freshly generated one. */
    private static ItemStack createBook(ServerLevel level) {
        Identifier dimension = level.dimension().identifier();
        if (DimensionBookLookup.isEndlessDimension(dimension)) {
            Optional<ItemStack> origin = DimensionBookLookup.originBook(level.getServer(), dimension);
            if (origin.isPresent()) return origin.get();
            return DimensionBookLookup.unknownOriginBook(dimension);
        }
        return BookGenerator.createSignedBook(BookGenerator.generate(level.getRandom()));
    }

    /** Ejects the book from the face that was clicked, like a dispenser would. */
    private static void spit(ServerLevel level, BlockPos pos, Direction face, ItemStack stack) {
        double x = pos.getX() + 0.5 + face.getStepX() * 0.65;
        double y = pos.getY() + 0.5 + face.getStepY() * 0.65 - (face.getAxis().isHorizontal() ? 0.2 : 0.0);
        double z = pos.getZ() + 0.5 + face.getStepZ() * 0.65;
        double vx = face.getStepX() * 0.18 + level.getRandom().nextGaussian() * 0.02;
        double vy = 0.12 + (face == Direction.UP ? 0.15 : 0.0) + level.getRandom().nextGaussian() * 0.01;
        double vz = face.getStepZ() * 0.18 + level.getRandom().nextGaussian() * 0.02;

        ItemEntity entity = new ItemEntity(level, x, y, z, stack, vx, vy, vz);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }
}
