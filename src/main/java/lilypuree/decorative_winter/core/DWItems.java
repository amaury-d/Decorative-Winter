package lilypuree.decorative_winter.core;

import lilypuree.decorative_winter.DecorativeWinter;
import lilypuree.decorative_winter.items.FrostyWandItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class DWItems {
    private static final List<Item> ALL = new ArrayList<>();

    public static final Item FROSTY_WAND = register("frosty_wand", FrostyWandItem::new, new Item.Properties().stacksTo(1));

    public static void init() {
        block(DWBlocks.FESTIVE_CHAIN, new Item.Properties());
        block(DWBlocks.WREATH, burnsFor(10));
        for (Block block : List.of(DWBlocks.DRY_GRASS_BLOCK, DWBlocks.DRY_GRASS, DWBlocks.DRY_TALL_GRASS, DWBlocks.DRY_FERN, DWBlocks.DRY_LARGE_FERN)) {
            block(block, new Item.Properties());
        }
        block(DWBlocks.THIN_BRANCH, burnsFor(20));
        block(DWBlocks.SNOWY_THIN_BRANCH, new Item.Properties());
        DWBlocks.BRANCHES.values().forEach(branch -> block(branch, burnsFor(50)));
        DWBlocks.SNOWY_PALISADES.values().forEach(palisade -> block(palisade, new Item.Properties()));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, DecorativeWinter.id("general"), tab());
    }

    private static CreativeModeTab tab() {
        return FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.decorative_winter"))
                .icon(() -> DWBlocks.WREATH.asItem().getDefaultInstance())
                .displayItems((parameters, output) -> ALL.forEach(output::accept))
                .build();
    }

    private static Item.Properties burnsFor(int ticks) {
        return new Item.Properties().component(DataComponents.COOKING_FUEL, new CookingFuel(new ResolvableInt.Constant(ticks),
                ResolvableFloat.fromKey(ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)));
    }

    private static void block(Block block, Item.Properties properties) {
        register(BuiltInRegistries.BLOCK.getKey(block).getPath(), ready -> new BlockItem(block, ready), properties.useBlockDescriptionPrefix());
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DecorativeWinter.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ALL.add(item);
        return item;
    }
}
