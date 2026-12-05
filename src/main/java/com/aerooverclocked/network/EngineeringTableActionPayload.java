package com.aerooverclocked.network;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engineering.EngineeringTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record EngineeringTableActionPayload(
        BlockPos pos,
        boolean disassemble,
        ResourceLocation targetItem
) implements CustomPacketPayload {
    public static final Type<EngineeringTableActionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AeroOverclockedMod.MOD_ID, "engineering_action"));

    public static final StreamCodec<FriendlyByteBuf, EngineeringTableActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, EngineeringTableActionPayload::pos,
            ByteBufCodecs.BOOL, EngineeringTableActionPayload::disassemble,
            ResourceLocation.STREAM_CODEC, EngineeringTableActionPayload::targetItem,
            EngineeringTableActionPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EngineeringTableActionPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getBlockEntity(payload.pos()) instanceof EngineeringTableBlockEntity be) {
                if (payload.disassemble()) {
                    be.disassembleInputToMatter();
                } else {
                    be.synthesizeItemFromMatter(payload.targetItem());
                }
            }
        });
    }
}
