package cn.adwadg.murasame.client;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.client.model.ModModelProvider;
import cn.adwadg.murasame.client.renderer.EmbeddedBladeStoneRenderer;
import cn.adwadg.murasame.client.renderer.MurasameSoulRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

public final class ClientRegistration {
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientRegistration::registerKeys);
        modEventBus.addListener(ClientRegistration::registerLayers);
        modEventBus.addListener(ClientRegistration::registerRenderers);
    }

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        KeyBindings.init();
        event.register(KeyBindings.TOGGLE_KEY);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ModModelProvider.registerLayers(event);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.MURASAME_SOUL.get(), MurasameSoulRenderer::new);
        event.registerBlockEntityRenderer(
                ModEntities.EMBEDDED_STONE_ENTITY.get(),
                EmbeddedBladeStoneRenderer::new
        );
    }

    private ClientRegistration() {
    }
}
