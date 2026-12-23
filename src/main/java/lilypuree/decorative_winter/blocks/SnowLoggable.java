package lilypuree.decorative_winter.blocks;

import lilypuree.decorative_winter.core.SnowHandling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** A block that one layer of snow can lie on, as long as something carries that layer. */
public interface SnowLoggable {
    default BlockState keepSnow(BlockState state, LevelReader reader, BlockPos pos, Direction side, BlockPos otherPos, BlockState other) {
        if (side != Direction.DOWN || !state.getValue(BlockStateProperties.SNOWY) || other.isFaceSturdy(reader, otherPos, Direction.UP)) return state;
        if (reader instanceof net.minecraft.server.level.ServerLevel level) SnowHandling.drop(level, pos, new ItemStack(Items.SNOWBALL));
        return state.setValue(BlockStateProperties.SNOWY, false);
    }
}
