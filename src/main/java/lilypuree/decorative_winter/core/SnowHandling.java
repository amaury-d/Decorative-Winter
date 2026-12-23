package lilypuree.decorative_winter.core;

import lilypuree.decorative_blocks.blocks.PalisadeBlock;
import lilypuree.decorative_blocks.blocks.SeatBlock;
import lilypuree.decorative_winter.blocks.SnowLoggable;
import lilypuree.decorative_winter.blocks.SnowyFoliageBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/** Snow layers put on, and shovelled off, palisades, seats and dry plants. */
public class SnowHandling {

    public static InteractionResult useOn(Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack held) {
        BlockState state = level.getBlockState(pos);
        if (held.is(ItemTags.SHOVELS) && hasSnow(state)) {
            shovel(level, pos, state, player, hand, held);
            return InteractionResult.SUCCESS;
        }
        BlockState snowy = withSnow(level, pos, state, held);
        if (snowy != null) {
            if (!level.isClientSide()) {
                held.consume(1, player);
                level.setBlockAndUpdate(pos, snowy);
            }
            level.playSound(player, pos, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        boolean tallPlant = state.is(DWBlocks.DRY_TALL_GRASS) || state.is(DWBlocks.DRY_LARGE_FERN);
        return tallPlant && canHoldSnow(level, pos, held) ? InteractionResult.FAIL : InteractionResult.PASS;
    }

    private static boolean hasSnow(BlockState state) {
        return state.getBlock() instanceof SnowLoggable ? state.getValue(BlockStateProperties.SNOWY)
                : state.getBlock() instanceof SnowyFoliageBlock && state.getValue(SnowyFoliageBlock.LAYERS) > 0;
    }

    private static boolean canHoldSnow(LevelReader level, BlockPos pos, ItemStack held) {
        return held.is(Items.SNOW) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
    }

    /** The block with one more layer of snow, or null when this item does not add any. */
    private static @Nullable BlockState withSnow(Level level, BlockPos pos, BlockState state, ItemStack held) {
        Block block = state.getBlock();
        if (block == Blocks.SNOW && held.getItem() instanceof BlockItem item && item.getBlock() instanceof PalisadeBlock palisade) {
            BlockState snowy = snowyPalisade(palisade.defaultBlockState());
            return snowy == null ? null : Block.updateFromNeighbourShapes(snowy.setValue(BlockStateProperties.SNOWY, true), level, pos);
        }
        if (!canHoldSnow(level, pos, held)) return null;
        if (block instanceof SnowyFoliageBlock) {
            int layers = state.getValue(SnowyFoliageBlock.LAYERS);
            return layers < 8 ? state.setValue(SnowyFoliageBlock.LAYERS, layers + 1) : null;
        }
        BlockState snowy = block instanceof SnowLoggable ? state : snowyFrom(state);
        return snowy == null || snowy.getValue(BlockStateProperties.SNOWY) ? null : snowy.setValue(BlockStateProperties.SNOWY, true);
    }

    /** The block of this mod that stands for a palisade or a seat of Decorative Blocks, still without snow; null for anything else. */
    public static @Nullable BlockState snowyFrom(BlockState state) {
        if (state.getBlock() instanceof SnowLoggable) return null;
        if (state.getBlock() instanceof PalisadeBlock) return snowyPalisade(state);
        if (!(state.getBlock() instanceof SeatBlock seat)) return null;
        Block snowy = DWBlocks.SNOWY_SEATS.get(seat.getWoodType());
        return snowy == null ? null : snowy.withPropertiesOf(state).setValue(BlockStateProperties.WATERLOGGED, false);
    }

    private static @Nullable BlockState snowyPalisade(BlockState state) {
        if (state.getBlock() instanceof SnowLoggable) return state;
        Block snowy = DWBlocks.SNOWY_PALISADES.get(((PalisadeBlock) state.getBlock()).getWoodType());
        return snowy == null ? null : snowy.withPropertiesOf(state).setValue(BlockStateProperties.WATERLOGGED, false);
    }

    private static void shovel(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, ItemStack shovel) {
        level.playSound(player, pos, SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (level.isClientSide()) return;
        boolean plant = state.getBlock() instanceof SnowyFoliageBlock;
        int count = plant ? state.getValue(SnowyFoliageBlock.LAYERS) : 1;
        level.setBlockAndUpdate(pos, plant ? state.setValue(SnowyFoliageBlock.LAYERS, 0) : state.setValue(BlockStateProperties.SNOWY, false));
        var silkTouch = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        boolean whole = EnchantmentHelper.getItemEnchantmentLevel(silkTouch, shovel) > 0;
        drop(level, pos, new ItemStack(whole ? Items.SNOW : Items.SNOWBALL, count));
        shovel.hurtAndBreak(1, player, hand);
    }

    public static void drop(Level level, BlockPos pos, ItemStack stack) {
        var random = level.getRandom();
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.15 + random.nextFloat() * 0.7, pos.getY() + 0.66 + random.nextFloat() * 0.7,
                pos.getZ() + 0.15 + random.nextFloat() * 0.7, stack);
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }
}
