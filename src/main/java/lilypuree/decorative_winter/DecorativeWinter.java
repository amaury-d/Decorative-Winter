package lilypuree.decorative_winter;

import lilypuree.decorative_blocks.CommonAPI;
import lilypuree.decorative_winter.core.DWBlocks;
import lilypuree.decorative_winter.core.DWFluids;
import lilypuree.decorative_winter.core.DWItems;
import lilypuree.decorative_winter.core.SnowHandling;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class DecorativeWinter implements ModInitializer {
    public static final String MOD_ID = "decorative_winter";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        DWFluids.init();
        DWBlocks.init();
        DWItems.init();
        CommonAPI.addThatchlikeFluid(DWFluids.SNOW);
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> player.isSpectator()
                ? InteractionResult.PASS
                : SnowHandling.useOn(level, hit.getBlockPos(), player, hand, player.getItemInHand(hand)));
    }
}
