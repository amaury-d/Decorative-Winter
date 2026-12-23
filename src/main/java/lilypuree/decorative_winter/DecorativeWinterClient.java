package lilypuree.decorative_winter;

import lilypuree.decorative_blocks.ClientInitializer;
import lilypuree.decorative_winter.core.DWFluids;
import net.fabricmc.api.ClientModInitializer;

public class DecorativeWinterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientInitializer.registerThatchlike(DWFluids.SNOW);
    }
}
