package com.aerooverclocked.network;

import com.aerooverclocked.AeroOverclockedMod;
import com.aerooverclocked.content.engine.IUpgradablePortableEngine;
import com.aerooverclocked.content.engine.PortableEngineUpgradeData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record EngineTimerPayload(
        BlockPos pos,
        int targetRpm,
        boolean timerEnabled,
        int startDelayTicks,
        int runDurationTicks,
        int pauseTicks,
        boolean loop
) implements CustomPacketPayload {
    public static final Type<EngineTimerPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(AeroOverclockedMod.MOD_ID, "engine_timer"));

   public static final StreamCodec<FriendlyByteBuf, EngineTimerPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos());
                buf.writeVarInt(p.targetRpm());
                buf.writeBoolean(p.timerEnabled());
                buf.writeVarInt(p.startDelayTicks());
                buf.writeVarInt(p.runDurationTicks());
                buf.writeVarInt(p.pauseTicks());
                buf.writeBoolean(p.loop());
            },
            buf -> new EngineTimerPayload(
                    buf.readBlockPos(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readBoolean()
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(EngineTimerPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            BlockEntity be = ctx.player().level().getBlockEntity(payload.pos());
            if (be instanceof IUpgradablePortableEngine engine) {
                PortableEngineUpgradeData data = engine.aeroOverclocked$getUpgradeData();
                if (data.brassUpgraded) data.targetRpm = payload.targetRpm();
                if (data.precisionUpgraded) {
                    data.timerEnabled = payload.timerEnabled();
                    data.startDelayTicks = payload.startDelayTicks();
                    data.runDurationTicks = payload.runDurationTicks();
                    data.pauseTicks = payload.pauseTicks();
                    data.loop = payload.loop();
                    data.currentTick = 0;
                    data.phase = 0;
                }
                be.setChanged();
            }
        });
    }
}
