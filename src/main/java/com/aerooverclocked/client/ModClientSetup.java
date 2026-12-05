package com.aerooverclocked.client;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engine.EngineTimerScreen;
import com.aerooverclocked.content.engineering.EngineeringTableScreen;
import com.aerooverclocked.registry.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = AeroOverclockedMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ModClientSetup {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.ENGINE_TIMER.get(), EngineTimerScreen::new);
        event.register(ModMenuTypes.ENGINEERING_TABLE.get(), EngineeringTableScreen::new);
    }
}
