package cn.adwadg.murasame.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public final class KeyBindings {
    public static KeyMapping TOGGLE_KEY;

    public static void init() {
        TOGGLE_KEY = new KeyMapping(
                "key.murasame.toggle_soul",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_R,
                "category.murasame"
        );
    }

    private KeyBindings() {
    }
}
