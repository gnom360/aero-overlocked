package com.aerooverclocked.network;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engineering.EngineeringTableBlockEntity;
import com.aerooverclocked.registry.ModDataComponents;
import com.aerooverclocked.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record BackpackConfigPayload(BlockPos pos, int targetRpm) implements CustomPacketPayload {
    public static final Type<BackpackConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AeroOverclockedMod.MOD_ID, "backpack_config"));

    public static final StreamCodec<FriendlyByteBuf, BackpackConfigPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BackpackConfigPayload::pos,
            ByteBufCodecs.VAR_INT, BackpackConfigPayload::targetRpm,
            BackpackConfigPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BackpackConfigPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getBlockEntity(payload.pos()) instanceof EngineeringTableBlockEntity be) {
                ItemStack stack = be.inventory.getStackInSlot(0);
                if (stack.is(ModItems.BACKPACK_STEAM_GENERATOR.get())) {
                    stack.set(ModDataComponents.TARGET_RPM.get(), payload.targetRpm());
                    stack.set(ModDataComponents.AUTO_DRIVE_ENABLED.get(), true);
                    be.setChanged();
                }
            }
        });
    }
}
