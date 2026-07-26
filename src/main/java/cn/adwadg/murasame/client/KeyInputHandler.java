package cn.adwadg.murasame.client;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.network.ToggleKeyPacket;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Murasame.MOD_ID, value = Dist.CLIENT)
public final class KeyInputHandler {
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (Minecraft.getInstance().player != null && KeyBindings.TOGGLE_KEY.consumeClick()) {
            PacketDistributor.sendToServer(new ToggleKeyPacket());
        }
    }

    private KeyInputHandler() {
    }
}
