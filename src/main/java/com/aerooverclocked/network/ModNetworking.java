package com.aerooverclocked.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetworking {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(EngineTimerPayload.TYPE, EngineTimerPayload.STREAM_CODEC, EngineTimerPayload::handle);
        registrar.playToServer(EngineeringTableActionPayload.TYPE, EngineeringTableActionPayload.STREAM_CODEC, EngineeringTableActionPayload::handle);
        registrar.playToServer(BackpackConfigPayload.TYPE, BackpackConfigPayload.STREAM_CODEC, BackpackConfigPayload::handle);
        registrar.playToServer(BackpackDrivePayload.TYPE, BackpackDrivePayload.STREAM_CODEC, BackpackDrivePayload::handle);
    }
}
