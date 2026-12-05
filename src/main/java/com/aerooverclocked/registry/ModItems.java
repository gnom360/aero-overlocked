package com.aerooverclocked.registry;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.backpack.BackpackSteamGeneratorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AeroOverclockedMod.MOD_ID);

    public static final DeferredItem<BlockItem> PORTABLE_STEAM_GENERATOR = ITEMS.registerSimpleBlockItem(
            "portable_steam_generator", ModBlocks.PORTABLE_STEAM_GENERATOR
    );

    public static final DeferredItem<BlockItem> ENGINEERING_TABLE = ITEMS.registerSimpleBlockItem(
            "engineering_table", ModBlocks.ENGINEERING_TABLE
    );

    public static final DeferredItem<BlockItem> MATTER_BLOCK = ITEMS.registerSimpleBlockItem(
            "matter_block", ModBlocks.MATTER_BLOCK
    );

    public static final DeferredItem<Item> MATTER = ITEMS.register("matter",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC))
    );

    public static final DeferredItem<BackpackSteamGeneratorItem> BACKPACK_STEAM_GENERATOR = ITEMS.register(
            "backpack_steam_generator",
            () -> new BackpackSteamGeneratorItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE))
    );

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
