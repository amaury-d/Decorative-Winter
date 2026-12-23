package lilypuree.decorative_winter.items;

import lilypuree.decorative_winter.core.DWBlocks;
import lilypuree.decorative_winter.core.SnowHandling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Map;

/** Dries the plants around the block it touches, and readies palisades and seats for snow. */
public class FrostyWandItem extends Item {
    private static final Map<Block, Block> DRIED = Map.of(
            Blocks.SHORT_GRASS, DWBlocks.DRY_GRASS,
            Blocks.TALL_GRASS, DWBlocks.DRY_TALL_GRASS,
            Blocks.GRASS_BLOCK, DWBlocks.DRY_GRASS_BLOCK,
            Blocks.FERN, DWBlocks.DRY_FERN,
            Blocks.LARGE_FERN, DWBlocks.DRY_LARGE_FERN);
    private static final int REACH = 3;
    private static final int HEIGHT = 2;

    public FrostyWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState clicked = level.getBlockState(pos);
        BlockState snowy = SnowHandling.snowyFrom(clicked);
        if (snowy != null) {
            if (!level.isClientSide()) level.setBlockAndUpdate(pos, snowy);
        } else if (DRIED.containsKey(clicked.getBlock())) {
            if (!level.isClientSide()) dryAround(level, pos);
        } else {
            return super.useOn(context);
        }
        Player player = context.getPlayer();
        if (level.isClientSide()) puff(level, pos, clicked);
        level.playSound(player, pos, SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private static void dryAround(Level level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-REACH, -HEIGHT, -REACH), center.offset(REACH, HEIGHT, REACH))) {
            Block dried = DRIED.get(level.getBlockState(pos).getBlock());
            if (dried != null) dry(level, pos.immutable(), dried);
        }
    }

    private static void dry(Level level, BlockPos pos, Block dried) {
        BlockState old = level.getBlockState(pos);
        if (dried instanceof DoublePlantBlock) {
            BlockPos lower = old.getValue(DoublePlantBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER ? pos : pos.below();
            DoublePlantBlock.placeAt(level, dried.defaultBlockState(), lower, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            return;
        }
        BlockState state = dried.defaultBlockState();
        if (old.hasProperty(BlockStateProperties.SNOWY)) state = state.setValue(BlockStateProperties.SNOWY, old.getValue(BlockStateProperties.SNOWY));
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static void puff(Level level, BlockPos pos, BlockState state) {
        var random = level.getRandom();
        double top = state.getShape(level, pos).max(net.minecraft.core.Direction.Axis.Y, 0.5, 0.5) + 0.03125;
        for (int i = 0; i < 10; i++) {
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.13125 + 0.7375 * random.nextFloat(), pos.getY() + top + random.nextFloat() * (1 - top),
                    pos.getZ() + 0.13125 + 0.7375 * random.nextFloat(), random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02);
        }
    }
}
