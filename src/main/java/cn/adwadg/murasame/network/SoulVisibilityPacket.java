package cn.adwadg.murasame.network;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.Murasame;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record SoulVisibilityPacket(int entityId, boolean visible) implements CustomPacketPayload {
    public static final Type<SoulVisibilityPacket> TYPE = new Type<>(Murasame.prefix("soul_visibility"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulVisibilityPacket> STREAM_CODEC =
            CustomPacketPayload.codec(SoulVisibilityPacket::write, SoulVisibilityPacket::new);

    public SoulVisibilityPacket(EntityMurasameSoul soul, boolean visible) {
        this(soul.getId(), visible);
    }

    private SoulVisibilityPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readInt(), buf.readBoolean());
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeBoolean(this.visible);
    }

    @Override
    public @NotNull Type<SoulVisibilityPacket> type() {
        return TYPE;
    }

    public static void handle(SoulVisibilityPacket msg, IPayloadContext ctx) {
        if (Minecraft.getInstance().level == null) {
            return;
        }

        Entity entity = Minecraft.getInstance().level.getEntity(msg.entityId());
        if (entity instanceof EntityMurasameSoul soul) {
            soul.setVisible(msg.visible());
        }
    }
}
