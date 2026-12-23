package lilypuree.decorative_winter.core;

import lilypuree.decorative_blocks.blocks.ChainBlock;
import lilypuree.decorative_blocks.blocks.LatticeBlock;
import lilypuree.decorative_blocks.platform.Services;
import lilypuree.decorative_winter.DecorativeWinter;
import lilypuree.decorative_winter.blocks.BranchBlock;
import lilypuree.decorative_winter.blocks.DryGrassBlock;
import lilypuree.decorative_winter.blocks.SnowyFoliageBlock;
import lilypuree.decorative_winter.blocks.SnowyPalisadeBlock;
import lilypuree.decorative_winter.blocks.SnowySeatBlock;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class DWBlocks {
    /** Woods with snowy palisades and seats. */
    public static final List<WoodType> WOODS = List.of(WoodType.OAK, WoodType.SPRUCE, WoodType.BIRCH, WoodType.JUNGLE, WoodType.ACACIA,
            WoodType.DARK_OAK, WoodType.MANGROVE, WoodType.CRIMSON, WoodType.WARPED);
    /** Woods with a branch of their own; the leaves of the others give the plain one. */
    public static final List<WoodType> BRANCH_WOODS = WOODS.stream().filter(wood -> wood != WoodType.MANGROVE).toList();

    public static final Block FESTIVE_CHAIN = register("festive_chain", ChainBlock::new,
            Properties.of().mapColor(MapColor.COLOR_RED).strength(4.3F).sound(SoundType.METAL).noOcclusion());
    public static final Block WREATH = register("wreath", LatticeBlock::new, copy(Blocks.SWEET_BERRY_BUSH));
    public static final Block DRY_GRASS_BLOCK = register("dry_grass_block", DryGrassBlock::new, dry(Blocks.GRASS_BLOCK));
    public static final Block DRY_GRASS = register("dry_grass", SnowyFoliageBlock::new, foliage(Blocks.SHORT_GRASS));
    public static final Block DRY_TALL_GRASS = register("dry_tall_grass", DoublePlantBlock::new, dry(Blocks.TALL_GRASS));
    public static final Block DRY_FERN = register("dry_fern", SnowyFoliageBlock::new, foliage(Blocks.FERN));
    public static final Block DRY_LARGE_FERN = register("dry_large_fern", DoublePlantBlock::new, dry(Blocks.LARGE_FERN));
    public static final Block THIN_BRANCH = register("thin_branch", BranchBlock::new, branch());
    public static final Block SNOWY_THIN_BRANCH = register("snowy_thin_branch", BranchBlock::new, branch());
    public static final Map<WoodType, Block> BRANCHES = new LinkedHashMap<>();
    public static final Map<WoodType, Block> SNOWY_PALISADES = new LinkedHashMap<>();
    public static final Map<WoodType, Block> SNOWY_SEATS = new LinkedHashMap<>();
    public static final LiquidBlock FLUID_SNOW = (LiquidBlock) register("fluid_snow",
            properties -> Services.PLATFORM.createThatchFluidBlock(() -> DWFluids.STILL_SNOW, properties),
            Properties.of().liquid().replaceable().noCollision().randomTicks().noLootTable()
                    .mapColor(MapColor.SNOW).pushReaction(PushReaction.POPPED).strength(100.0F));

    static {
        for (WoodType wood : BRANCH_WOODS) {
            BRANCHES.put(wood, register(wood.name() + "_thin_branch", BranchBlock::new, branch()));
        }
        for (WoodType wood : WOODS) {
            SNOWY_PALISADES.put(wood, register("snowy_" + wood.name() + "_palisade", properties -> new SnowyPalisadeBlock(wood, properties), wood(wood).strength(2.0F, 4.0F)));
            SNOWY_SEATS.put(wood, register("snowy_" + wood.name() + "_seat", properties -> new SnowySeatBlock(wood, properties), wood(wood).strength(1.2F)));
        }
    }

    public static void init() {
        FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
        fire.add(WREATH, 5, 20);
        for (Block plant : List.of(DRY_GRASS, DRY_TALL_GRASS, DRY_FERN, DRY_LARGE_FERN)) {
            fire.add(plant, 60, 100);
        }
        BRANCHES.forEach((wood, block) -> {
            if (burns(wood)) fire.add(block, 20, 50);
        });
        fire.add(THIN_BRANCH, 20, 50);
    }

    public static boolean burns(WoodType wood) {
        return wood != WoodType.CRIMSON && wood != WoodType.WARPED;
    }

    private static Properties copy(Block block) {
        return Properties.ofFullCopy(block);
    }

    private static Properties dry(Block block) {
        return copy(block).mapColor(MapColor.COLOR_LIGHT_GRAY);
    }

    private static Properties foliage(Block block) {
        return dry(block).offsetType(BlockBehaviour.OffsetType.NONE).noOcclusion().dynamicShape();
    }

    private static Properties branch() {
        return Properties.of().mapColor(MapColor.WOOD).strength(0.2F).sound(SoundType.GRASS).noOcclusion()
                .offsetType(BlockBehaviour.OffsetType.XYZ).dynamicShape();
    }

    private static Properties wood(WoodType wood) {
        Properties properties = Properties.of().mapColor(MapColor.WOOD).sound(wood.soundType());
        return burns(wood) ? properties.ignitedByLava() : properties;
    }

    private static Block register(String name, Function<Properties, Block> factory, Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, DecorativeWinter.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }
}
