package com.aerooverclocked.registry;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engineering.EngineeringTableBlockEntity;
import com.aerooverclocked.content.steam.PortableSteamGeneratorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AeroOverclockedMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PortableSteamGeneratorBlockEntity>> PORTABLE_STEAM_GENERATOR =
            BLOCK_ENTITIES.register("portable_steam_generator", () ->
                    BlockEntityType.Builder.of(
                            (pos, state) -> new PortableSteamGeneratorBlockEntity(ModBlockEntities.PORTABLE_STEAM_GENERATOR.get(), pos, state),
                            ModBlocks.PORTABLE_STEAM_GENERATOR.get()
                    ).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EngineeringTableBlockEntity>> ENGINEERING_TABLE =
            BLOCK_ENTITIES.register("engineering_table", () ->
                    BlockEntityType.Builder.of(
                            (pos, state) -> new EngineeringTableBlockEntity(ModBlockEntities.ENGINEERING_TABLE.get(), pos, state),
                            ModBlocks.ENGINEERING_TABLE.get()
                    ).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
