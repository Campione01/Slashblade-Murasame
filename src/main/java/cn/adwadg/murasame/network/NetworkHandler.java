package cn.adwadg.murasame.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class NetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    private NetworkHandler() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(ToggleKeyPacket.TYPE, ToggleKeyPacket.STREAM_CODEC, ToggleKeyPacket::handle);
        registrar.playToClient(SoulVisibilityPacket.TYPE, SoulVisibilityPacket.STREAM_CODEC, SoulVisibilityPacket::handle);
    }
}
