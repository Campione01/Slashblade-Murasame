package cn.adwadg.murasame.network;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.events.PlayerSoulHandler;
import cn.adwadg.murasame.playerdata.PlayerSoulData;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleKeyPacket() implements CustomPacketPayload {
    public static final Type<ToggleKeyPacket> TYPE = new Type<>(Murasame.prefix("toggle_soul"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleKeyPacket> STREAM_CODEC =
            CustomPacketPayload.codec(ToggleKeyPacket::write, ToggleKeyPacket::new);

    private ToggleKeyPacket(RegistryFriendlyByteBuf buf) {
        this();
    }

    private void write(RegistryFriendlyByteBuf buf) {
    }

    @Override
    public @NotNull Type<ToggleKeyPacket> type() {
        return TYPE;
    }

    public static void handle(ToggleKeyPacket msg, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
        }

        PlayerSoulData playerData = PlayerSoulDataManager.getOrCreatePlayerData(player);
        playerData.setShowMurasameSoul(!playerData.shouldShowMurasameSoul());
        PlayerSoulHandler.updateSoulState(player);
    }
}
