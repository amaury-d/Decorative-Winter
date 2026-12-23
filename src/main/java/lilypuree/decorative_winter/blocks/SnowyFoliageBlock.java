package lilypuree.decorative_winter.blocks;

import lilypuree.decorative_winter.core.SnowHandling;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Dry grass and ferns: a snowball whitens them, and snow can pile up around them. */
public class SnowyFoliageBlock extends VegetationBlock {
    public static final BooleanProperty SNOWY = BlockStateProperties.SNOWY;
    public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 0, 8);
    private static final VoxelShape[] SHAPES = Block.boxes(8, layers -> layers == 0 ? Block.column(12, 0, 13) : Block.column(16, 0, layers * 2));

    public SnowyFoliageBlock(Properties properties) {
        super(properties.forceSolidOff());
        this.registerDefaultState(this.stateDefinition.any().setValue(SNOWY, false).setValue(LAYERS, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext some && some.getEntity() != null && some.getEntity().getType() == EntityTypes.SNOWBALL) return Shapes.block();
        int layers = state.getValue(LAYERS);
        return layers <= 1 ? Shapes.empty() : SHAPES[layers - 1];
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockState now = level.getBlockState(pos);
        if (!now.isAir() && !now.is(Blocks.SNOW) && state.getValue(LAYERS) > 0) {
            SnowHandling.drop(level, pos, new ItemStack(Items.SNOWBALL, state.getValue(LAYERS)));
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        leaveSnow(level, pos, state);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState destroyed = super.playerWillDestroy(level, pos, state, player);
        if (player.getAbilities().instabuild && !level.isClientSide()) level.getServer().schedule(level.getServer().wrapRunnable(() -> leaveSnow(level, pos, state)));
        return destroyed;
    }

    /** The plant is gone, the snow around it stays. */
    private static void leaveSnow(Level level, BlockPos pos, BlockState state) {
        int layers = state.getValue(LAYERS);
        if (layers > 0 && level.getBlockState(pos).isAir()) level.setBlockAndUpdate(pos, Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, layers));
    }

    @Override
    protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        if (projectile.getType() == EntityTypes.SNOWBALL && !state.getValue(SNOWY)) level.setBlockAndUpdate(hit.getBlockPos(), state.setValue(SNOWY, true));
        super.onProjectileHit(level, state, hit, projectile);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(SNOWY, context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.SNOW));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SNOWY, LAYERS);
    }
}
