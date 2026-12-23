package lilypuree.decorative_winter.test;

import lilypuree.decorative_winter.DecorativeWinter;
import lilypuree.decorative_winter.blocks.SnowyFoliageBlock;
import lilypuree.decorative_winter.core.DWBlocks;
import lilypuree.decorative_winter.core.DWItems;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Function;

/** Uses the blocks the way a player does, and takes a picture of all of them. */
public class WinterTest implements FabricClientGameTest {
    private static final BlockPos SPOT = new BlockPos(4, -60, 4);

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            TestServerContext server = world.getServer();
            server.runCommand("gamemode survival @a");
            server.runCommand("time set noon");
            server.runCommand("tp @a 4.5 -60 6.5 180 40");
            context.waitTicks(5);
            server.runOnServer(this::recipes);
            server.runOnServer(this::drops);
            server.runOnServer(this::snowOnPlants);
            server.runOnServer(this::snowOnWood);
            server.runOnServer(this::snowNeedsGround);
            server.runOnServer(this::frostyWand);
            server.runOnServer(this::flowingSnow);
            context.waitTicks(60);
            check(server.computeOnServer(s -> s.overworld().getBlockState(SPOT.above(2)).is(DWBlocks.FLUID_SNOW)
                    && s.overworld().getBlockState(SPOT.above().east()).is(DWBlocks.FLUID_SNOW)), "The cut snow does not flow down");
            context.takeScreenshot("flowing-snow");
            server.runOnServer(this::gallery);
            server.runCommand("gamemode spectator @a");
            server.runCommand("tp @a 11 -54 15 180 45");
            context.waitTicks(60);
            context.takeScreenshot("gallery");
        }
    }

    private void recipes(MinecraftServer server) {
        long recipes = server.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.id().identifier().getNamespace().equals(DecorativeWinter.MOD_ID)).count();
        check(recipes == 39, recipes + " recipes");
    }

    private void drops(MinecraftServer server) {
        for (Block block : BuiltInRegistries.BLOCK.stream().filter(b -> BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(DecorativeWinter.MOD_ID)).toList()) {
            if (block == DWBlocks.FLUID_SNOW) continue;
            List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), server.overworld(), SPOT, null, player(server), new ItemStack(Items.SHEARS));
            boolean needsOtherHalf = block == DWBlocks.DRY_TALL_GRASS || block == DWBlocks.DRY_LARGE_FERN;
            check(needsOtherHalf || !drops.isEmpty(), block + " drops nothing");
        }
        this.drops(server, DWBlocks.DRY_GRASS_BLOCK, Items.DIRT);
        this.drops(server, DWBlocks.BRANCHES.get(WoodType.OAK), Items.STICK);
        this.drops(server, DWBlocks.THIN_BRANCH, DWBlocks.THIN_BRANCH.asItem());
    }

    private void drops(MinecraftServer server, Block block, net.minecraft.world.item.Item expected) {
        List<ItemStack> drops = Block.getDrops(block.defaultBlockState(), server.overworld(), SPOT, null, player(server), new ItemStack(Items.WOODEN_AXE));
        check(drops.size() == 1 && drops.getFirst().is(expected), block + " gives " + drops);
    }

    private void snowOnPlants(MinecraftServer server) {
        put(server, DWBlocks.DRY_GRASS.defaultBlockState());
        for (int layers = 1; layers <= 8; layers++) {
            click(server, new ItemStack(Items.SNOW));
            check(there(server).getValue(SnowyFoliageBlock.LAYERS) == layers, "The snow does not pile up to " + layers);
        }
        click(server, new ItemStack(Items.IRON_SHOVEL));
        check(there(server).getValue(SnowyFoliageBlock.LAYERS) == 0, "The shovel leaves the snow");
        check(dropped(server, Items.SNOWBALL) == 8, "The shovelled snow is lost");
        put(server, DWBlocks.DRY_FERN.defaultBlockState().setValue(SnowyFoliageBlock.LAYERS, 3));
        player(server).gameMode.destroyBlock(SPOT);
        check(there(server).is(Blocks.SNOW) && there(server).getValue(BlockStateProperties.LAYERS) == 3, "The snow goes with the fern: " + there(server));
    }

    private void snowOnWood(MinecraftServer server) {
        for (WoodType wood : DWBlocks.WOODS) {
            put(server, theirs(wood, "palisade").defaultBlockState());
            click(server, new ItemStack(Items.SNOW));
            check(there(server).is(DWBlocks.SNOWY_PALISADES.get(wood)) && there(server).getValue(BlockStateProperties.SNOWY), "No snow on the palisade: " + there(server));
            put(server, theirs(wood, "seat").defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
            click(server, new ItemStack(Items.SNOW));
            check(there(server).is(DWBlocks.SNOWY_SEATS.get(wood)) && there(server).getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST, "No snow on the seat: " + there(server));
            click(server, new ItemStack(Items.IRON_SHOVEL));
            check(!there(server).getValue(BlockStateProperties.SNOWY), "The shovel leaves the snow on the seat");
        }
    }

    private void snowNeedsGround(MinecraftServer server) {
        put(server, DWBlocks.SNOWY_PALISADES.get(WoodType.OAK).defaultBlockState().setValue(BlockStateProperties.SNOWY, true));
        server.overworld().setBlockAndUpdate(SPOT.below(), Blocks.AIR.defaultBlockState());
        check(!there(server).getValue(BlockStateProperties.SNOWY), "The snow lies on nothing");
        server.overworld().setBlockAndUpdate(SPOT.below(), Blocks.GRASS_BLOCK.defaultBlockState());
    }

    private void frostyWand(MinecraftServer server) {
        put(server, Blocks.SHORT_GRASS.defaultBlockState());
        net.minecraft.world.level.block.DoublePlantBlock.placeAt(server.overworld(), Blocks.LARGE_FERN.defaultBlockState(), SPOT.west(), 3);
        click(server, new ItemStack(DWItems.FROSTY_WAND));
        check(there(server).is(DWBlocks.DRY_GRASS), "The wand does not dry the grass");
        check(server.overworld().getBlockState(SPOT.below()).is(DWBlocks.DRY_GRASS_BLOCK), "The wand does not dry the ground");
        check(server.overworld().getBlockState(SPOT.west()).is(DWBlocks.DRY_LARGE_FERN) && server.overworld().getBlockState(SPOT.west().above()).is(DWBlocks.DRY_LARGE_FERN), "The wand does not dry the fern");
        List<ItemStack> sheared = Block.getDrops(server.overworld().getBlockState(SPOT.west()), server.overworld(), SPOT.west(), null, player(server), new ItemStack(Items.SHEARS));
        check(sheared.stream().mapToInt(ItemStack::getCount).sum() == 2, "A large fern gives " + sheared);
        put(server, theirs(WoodType.OAK, "seat").defaultBlockState());
        click(server, new ItemStack(DWItems.FROSTY_WAND));
        check(there(server).is(DWBlocks.SNOWY_SEATS.get(WoodType.OAK)), "The wand does not ready the seat");
    }

    private void flowingSnow(MinecraftServer server) {
        put(server, Blocks.AIR.defaultBlockState());
        // like hay, it spills over an edge, then runs down the wall
        server.overworld().setBlockAndUpdate(SPOT.above(), Blocks.STONE.defaultBlockState());
        server.overworld().setBlockAndUpdate(SPOT.above(2), Blocks.POWDER_SNOW.defaultBlockState());
        click(server, SPOT.above(2), new ItemStack(Items.SHEARS));
    }

    private void gallery(MinecraftServer server) {
        put(server, Blocks.AIR.defaultBlockState());
        server.overworld().setBlockAndUpdate(SPOT.above(2), Blocks.AIR.defaultBlockState());
        server.overworld().setBlockAndUpdate(SPOT.above(), Blocks.AIR.defaultBlockState());
        int index = 0;
        for (Block block : BuiltInRegistries.BLOCK.stream().filter(b -> BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(DecorativeWinter.MOD_ID)).toList()) {
            BlockPos pos = new BlockPos(2 + index % 10 * 2, -60, 4 + index / 10 * 2);
            server.overworld().setBlock(pos, block.defaultBlockState(), 18);
            if (block instanceof net.minecraft.world.level.block.DoublePlantBlock) net.minecraft.world.level.block.DoublePlantBlock.placeAt(server.overworld(), block.defaultBlockState(), pos, 18);
            if (index % 2 == 0 && block.defaultBlockState().hasProperty(BlockStateProperties.SNOWY)) server.overworld().setBlock(pos, block.defaultBlockState().setValue(BlockStateProperties.SNOWY, true), 18);
            index++;
        }
    }

    private static Block theirs(WoodType wood, String shape) {
        return BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("decorative_blocks", wood.name() + "_" + shape));
    }

    private static void put(MinecraftServer server, BlockState state) {
        server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(SPOT).inflate(4)).forEach(net.minecraft.world.entity.Entity::discard);
        server.overworld().setBlockAndUpdate(SPOT.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        server.overworld().setBlockAndUpdate(SPOT, state);
    }

    private static BlockState there(MinecraftServer server) {
        return server.overworld().getBlockState(SPOT);
    }

    private static int dropped(MinecraftServer server, net.minecraft.world.item.Item item) {
        return server.overworld().getEntitiesOfClass(ItemEntity.class, new AABB(SPOT).inflate(4)).stream().map(ItemEntity::getItem).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static void click(MinecraftServer server, ItemStack stack) {
        click(server, SPOT, stack);
    }

    private static void click(MinecraftServer server, BlockPos pos, ItemStack stack) {
        ServerPlayer player = player(server);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, server.overworld(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static ServerPlayer player(MinecraftServer server) {
        return server.getPlayerList().getPlayers().getFirst();
    }

    private static void check(boolean right, String problem) {
        if (!right) throw new AssertionError(problem);
    }
}
