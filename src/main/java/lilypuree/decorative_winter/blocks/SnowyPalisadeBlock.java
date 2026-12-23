package lilypuree.decorative_winter.blocks;

import lilypuree.decorative_blocks.blocks.PalisadeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SnowyPalisadeBlock extends PalisadeBlock implements SnowLoggable {
    public static final BooleanProperty SNOWY = BlockStateProperties.SNOWY;
    static final VoxelShape SNOW = Block.box(0, 0, 0, 16, 2, 16);

    public SnowyPalisadeBlock(WoodType wood, Properties properties) {
        super(wood, properties);
        this.registerDefaultState(this.defaultBlockState().setValue(SNOWY, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape palisade = super.getShape(state, level, pos, context);
        return state.getValue(SNOWY) ? Shapes.or(SNOW, palisade) : palisade;
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
        return this.keepSnow(super.updateShape(state, level, ticks, pos, side, otherPos, other, random), level, pos, side, otherPos, other);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(SNOWY, context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.SNOW));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SNOWY);
    }
}
