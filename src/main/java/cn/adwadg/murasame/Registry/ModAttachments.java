package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Murasame.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> SHOW_MURASAME_SOUL =
            ATTACHMENT_TYPES.register(
                    "show_murasame_soul",
                    () -> AttachmentType.builder(() -> true)
                            .serialize(Codec.BOOL)
                            .copyOnDeath()
                            .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> BLESSING_CRIT_READY_TICK =
            ATTACHMENT_TYPES.register(
                    "blessing_crit_ready_tick",
                    () -> AttachmentType.builder(() -> 0L)
                            .serialize(Codec.LONG)
                            .copyOnDeath()
                            .build()
            );

    private ModAttachments() {
    }
}
