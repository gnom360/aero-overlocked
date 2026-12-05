package com.aerooverclocked.registry;

import com.aerooverclocked.AeroOverclockedMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AeroOverclockedMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.aero_overclocked"))
                    .icon(() -> new ItemStack(ModItems.PORTABLE_STEAM_GENERATOR.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.PORTABLE_STEAM_GENERATOR.get());
                        output.accept(ModItems.BACKPACK_STEAM_GENERATOR.get());
                        output.accept(ModItems.ENGINEERING_TABLE.get());
                        output.accept(ModItems.MATTER.get());
                        output.accept(ModItems.MATTER_BLOCK.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
