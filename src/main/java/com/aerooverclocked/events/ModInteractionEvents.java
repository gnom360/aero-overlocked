package com.aerooverclocked.events;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.backpack.BackpackSteamGeneratorItem;
import com.aerooverclocked.content.engine.EngineTimerMenu;
import com.aerooverclocked.content.engine.IUpgradablePortableEngine;
import com.aerooverclocked.content.engine.PortableEngineUpgradeData;
import com.aerooverclocked.content.shaft.OverstressExplosionHandler;
import com.aerooverclocked.registry.ModItems;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ModInteractionEvents {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        ItemStack held = event.getItemStack();
        BlockEntity be = level.getBlockEntity(pos);

        // 1. Upgrade Portable Engine (Brass Sheet or Precision Mechanism)
        if (be instanceof IUpgradablePortableEngine engine) {
            PortableEngineUpgradeData data = engine.aeroOverclocked$getUpgradeData();
            if (held.is(AllItems.BRASS_SHEET.get()) && !data.brassUpgraded) {
                if (!level.isClientSide) {
                    data.brassUpgraded = true;
                    if (!event.getEntity().isCreative()) held.shrink(1);
                    be.setChanged();
                    event.getEntity().displayClientMessage(Component.translatable("msg.aero_overclocked.engine_brass_upgraded"), true);
                }
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
                return;
            }
            if (held.is(AllItems.PRECISION_MECHANISM.get()) && !data.precisionUpgraded) {
                if (!level.isClientSide) {
                    data.precisionUpgraded = true;
                    if (!event.getEntity().isCreative()) held.shrink(1);
                    be.setChanged();
                    event.getEntity().displayClientMessage(Component.translatable("msg.aero_overclocked.engine_precision_upgraded"), true);
                }
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
                return;
            }
        }

        // 2. Reinforce Shaft with Brass Sheet to prevent Overstress Explosions
        if (level.getBlockState(pos).is(AllBlocks.SHAFT.get()) && held.is(AllItems.BRASS_SHEET.get())) {
            if (!OverstressExplosionHandler.isShaftReinforced(pos)) {
                if (!level.isClientSide) {
                    OverstressExplosionHandler.markShaftReinforced(pos);
                    if (!event.getEntity().isCreative()) held.shrink(1);
                    event.getEntity().displayClientMessage(Component.translatable("msg.aero_overclocked.shaft_reinforced"), true);
                }
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        // Shift + Left Click on Precision-Upgraded Portable Engine opens Timer/Algorithm GUI
        if (!event.getEntity().isShiftKeyDown()) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (level.getBlockEntity(pos) instanceof IUpgradablePortableEngine engine) {
            PortableEngineUpgradeData data = engine.aeroOverclocked$getUpgradeData();
            if (data.precisionUpgraded || data.brassUpgraded) {
                if (!level.isClientSide && event.getEntity() instanceof ServerPlayer sp) {
                    sp.openMenu(new SimpleMenuProvider(
                            (id, inv, p) -> new EngineTimerMenu(id, inv, pos, data),
                            Component.translatable("gui.aero_overclocked.engine_timer_title")
                    ), buf -> EngineTimerMenu.writeData(buf, pos, data));
                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide) return;
        ItemStack chest = event.getEntity().getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(ModItems.BACKPACK_STEAM_GENERATOR.get())) return;

        // Refill water when standing next to a working Mechanical Pump
        if (event.getEntity().level().getGameTime() % 10 == 0) {
            BlockPos center = event.getEntity().blockPosition();
            for (BlockPos check : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 2, 2))) {
                if (event.getEntity().level().getBlockEntity(check) instanceof PumpBlockEntity pump
                        && Math.abs(pump.getSpeed()) > 0) {
                    BackpackSteamGeneratorItem.setWaterMb(chest, BackpackSteamGeneratorItem.getWaterMb(chest) + 250);
                    break;
                }
            }
        }
    }
}
