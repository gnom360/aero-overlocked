package com.aerooverclocked.network;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.backpack.BackpackSteamGeneratorItem;
import com.aerooverclocked.registry.ModItems;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BackpackDrivePayload(BlockPos shaftPos) implements CustomPacketPayload {
    public static final Type<BackpackDrivePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AeroOverclockedMod.MOD_ID, "backpack_drive"));

    public static final StreamCodec<FriendlyByteBuf, BackpackDrivePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BackpackDrivePayload::shaftPos,
            BackpackDrivePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BackpackDrivePayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            Player player = ctx.player();
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (!chest.is(ModItems.BACKPACK_STEAM_GENERATOR.get())) return;
            if (player.distanceToSqr(payload.shaftPos().getCenter()) > 36.0) return;

            int water = BackpackSteamGeneratorItem.getWaterMb(chest);
            if (water <= 0) return;

            // Consume coal from inventory periodically (1 coal every ~1600 ticks, approximated per activation burst)
            boolean hasCoal = player.isCreative() || consumeCoalIfNeeded(player);
            if (!hasCoal) return;

            if (player.level().getBlockEntity(payload.shaftPos()) instanceof KineticBlockEntity kbe) {
                int rpm = BackpackSteamGeneratorItem.getTargetRpm(chest);
                kbe.setSpeed(rpm);
                kbe.notifyUpdate();
                if (!player.isCreative() && player.level().getGameTime() % 4 == 0) {
                    BackpackSteamGeneratorItem.setWaterMb(chest, water - 1);
                }
            }
        });
    }

    private static boolean consumeCoalIfNeeded(Player player) {
        if (player.level().getGameTime() % 1200 != 0) {
            return player.getInventory().contains(new ItemStack(Items.COAL))
                    || player.getInventory().contains(new ItemStack(Items.CHARCOAL));
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(Items.COAL) || s.is(Items.CHARCOAL)) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }
}
