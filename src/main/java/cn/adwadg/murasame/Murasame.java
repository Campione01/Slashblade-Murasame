package cn.adwadg.murasame;

import cn.adwadg.murasame.Registry.ComboStateRegistry;
import cn.adwadg.murasame.Registry.KeyBindings;
import cn.adwadg.murasame.Registry.ModBlocks;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.Registry.ModItems;
import cn.adwadg.murasame.Registry.SERegistry;
import cn.adwadg.murasame.Registry.SlashArtsRegistry;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.client.model.ModModelProvider;
import cn.adwadg.murasame.client.renderer.EmbeddedBladeStoneRenderer;
import cn.adwadg.murasame.client.renderer.MurasameSoulRenderer;
import cn.adwadg.murasame.data.ModAdvancementProvider;
import cn.adwadg.murasame.data.ModWorldGenProvider;
import cn.adwadg.murasame.network.NetworkHandler;
import cn.adwadg.murasame.playerdata.PlayerSoulDataManager;
import com.mojang.logging.LogUtils;
import mods.flammpfeil.slashblade.SlashBladeCreativeGroup;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Mod(Murasame.MOD_ID)
public class Murasame {
    public static final String MOD_ID = "murasame";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MURASAME_TAB = CREATIVE_MODE_TABS.register("murasame_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.murasame_tab"))
                    .withTabsBefore(SlashBladeCreativeGroup.SLASHBLADE_GROUP.getId())
                    .icon(() -> {
                        ItemStack stack = new ItemStack(SlashBladeItems.SLASHBLADE.get());
                        BladeStateAccess.of(stack).ifPresent(s -> {
                            s.setModel(prefix("models/murasame/murasamemaru_awakened.obj"));
                            s.setTexture(prefix("models/murasame/murasamemaru_awakened.png"));
                        });
                        return stack;
                    })
                    .displayItems((parameters, output) -> {
                        fillBlades(parameters, output);
                        output.accept(ModBlocks.EMBEDDED_STONE_ITEM.get());
                        output.accept(ModBlocks.EMPTY_STONE_ITEM.get());
                    })
                    .build());

    public Murasame(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, cn.adwadg.murasame.config.ModConfig.SPEC);

        CREATIVE_MODE_TABS.register(modEventBus);
        SERegistry.REGISTRY_KEY2.register(modEventBus);
        ComboStateRegistry.COMBO_STATES.register(modEventBus);
        SlashArtsRegistry.SLASH_ARTS.register(modEventBus);
        SoundRegistry.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModBlocks.ITEMS.register(modEventBus);
        ModEntities.BLOCK_ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);

        ModEntities.registerAttributes(modEventBus);
        modEventBus.addListener(ModModelProvider::registerLayers);
        modEventBus.addListener(NetworkHandler::register);
        modEventBus.addListener(this::onClientSetup);
        modEventBus.addListener(this::onGatherData);
        modEventBus.addListener(this::onCommonSetup);

        NeoForge.EVENT_BUS.register(PlayerSoulDataManager.class);
    }

    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void fillBlades(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        if (Minecraft.getInstance().getConnection() == null) {
            return;
        }

        BladeModelManager.getClientSlashBladeRegistry()
                .entrySet().stream()
                .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                .filter(entry -> {
                    ResourceLocation loc = ResourceLocation.tryParse(entry.getKey().location().toString());
                    return loc != null && loc.getNamespace().equals(MOD_ID);
                })
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    LOGGER.info("Registering Murasame Slashblade: {}", entry.getKey());
                    output.accept(entry.getValue().getBlade(parameters.holders()));
                });
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(SoundRegistry::logRegistration);
    }

    private void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        if (event.includeServer()) {
            generator.addProvider(true, new ModAdvancementProvider(output, registries, existingFileHelper));
            generator.addProvider(true, new ModWorldGenProvider(output, registries, existingFileHelper));
        }
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.info("Client setup started");

        event.enqueueWork(() -> {
            EntityRenderers.register(ModEntities.MURASAME_SOUL.get(), MurasameSoulRenderer::new);
            BlockEntityRenderers.register(ModEntities.EMBEDDED_STONE_ENTITY.get(), EmbeddedBladeStoneRenderer::new);
        });
    }

    public static void playSound(Player player, SoundEvent sound) {
        if (!player.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.serverLevel().playSound(
                    null,
                    player.getX(), player.getY(), player.getZ(),
                    sound,
                    player.getSoundSource(),
                    1.0F, 1.0F
            );
        }
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class KeyRegistration {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            KeyBindings.init();
            event.register(KeyBindings.TOGGLE_KEY);
        }
    }
}
