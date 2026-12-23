package lilypuree.decorative_winter.core;

import lilypuree.decorative_blocks.fluid.ThatchFluid;
import lilypuree.decorative_winter.DecorativeWinter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

/** Powder snow cut with shears flows down, as hay does in Decorative Blocks. */
public class DWFluids {
    public static final ThatchFluid.FluidReferenceHolder SNOW = new ThatchFluid.FluidReferenceHolder(
            () -> Blocks.POWDER_SNOW,
            () -> DWBlocks.FLUID_SNOW,
            () -> DWFluids.FLOWING_SNOW,
            () -> DWFluids.STILL_SNOW,
            Identifier.withDefaultNamespace("block/snow"),
            DecorativeWinter.id("block/snow_flowing"),
            0xFFFFFF);
    public static final ThatchFluid.Flowing FLOWING_SNOW = Registry.register(BuiltInRegistries.FLUID, DecorativeWinter.id("flowing_snow"), new ThatchFluid.Flowing(SNOW));
    public static final ThatchFluid.Source STILL_SNOW = Registry.register(BuiltInRegistries.FLUID, DecorativeWinter.id("fluid_snow"), new ThatchFluid.Source(SNOW));

    public static void init() {
    }
}
