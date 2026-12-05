package com.aerooverclocked.registry;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engine.EngineTimerMenu;
import com.aerooverclocked.content.engineering.EngineeringTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AeroOverclockedMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<EngineTimerMenu>> ENGINE_TIMER =
            MENUS.register("engine_timer", () -> IMenuTypeExtension.create(EngineTimerMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<EngineeringTableMenu>> ENGINEERING_TABLE =
            MENUS.register("engineering_table", () -> IMenuTypeExtension.create(EngineeringTableMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
