package com.aerooverclocked;

import com.aerooverclocked.config.ModConfig;
import com.aerooverclocked.events.ModInteractionEvents;
import com.aerooverclocked.network.ModNetworking;
import com.aerooverclocked.registry.ModBlockEntities;
import com.aerooverclocked.registry.ModBlocks;
import com.aerooverclocked.registry.ModCreativeTabs;
import com.aerooverclocked.registry.ModDataComponents;
import com.aerooverclocked.registry.ModItems;
import com.aerooverclocked.registry.ModMenuTypes;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(AeroOverclockedMod.MOD_ID)
public class AeroOverclockedMod {
    public static final String MOD_ID = "aero_overclocked";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AeroOverclockedMod(IEventBus modEventBus, ModContainer modContainer) {
        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modEventBus.addListener(ModNetworking::register);
        modContainer.registerConfig(Type.COMMON, ModConfig.SPEC);

        NeoForge.EVENT_BUS.register(ModInteractionEvents.class);
        LOGGER.info("Aero Overclocked initialized for Create Aeronautics & Create!");
    }
}
