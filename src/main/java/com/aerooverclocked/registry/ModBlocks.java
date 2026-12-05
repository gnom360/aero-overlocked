package com.aerooverclocked.registry;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engineering.EngineeringTableBlock;
import com.aerooverclocked.content.matter.MatterBlock;
import com.aerooverclocked.content.steam.PortableSteamGeneratorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AeroOverclockedMod.MOD_ID);

    public static final DeferredBlock<PortableSteamGeneratorBlock> PORTABLE_STEAM_GENERATOR = BLOCKS.register(
            "portable_steam_generator",
            () -> new PortableSteamGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.COPPER)
                    .noOcclusion())
    );

    public static final DeferredBlock<EngineeringTableBlock> ENGINEERING_TABLE = BLOCKS.register(
            "engineering_table",
            () -> new EngineeringTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion())
    );

    public static final DeferredBlock<MatterBlock> MATTER_BLOCK = BLOCKS.register(
            "matter_block",
            () -> new MatterBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(0.2f, 1.0f)
                    .sound(SoundType.STONE))
    );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
