package cn.adwadg.murasame;

import cn.adwadg.murasame.Registry.ComboStateRegistry;
import cn.adwadg.murasame.Registry.ModAttachments;
import cn.adwadg.murasame.Registry.ModBlocks;
import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.Registry.SERegistry;
import cn.adwadg.murasame.Registry.SlashArtsRegistry;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.client.ClientRegistration;
import cn.adwadg.murasame.data.ModAdvancementProvider;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import cn.adwadg.murasame.network.NetworkHandler;
import com.mojang.logging.LogUtils;
import mods.flammpfeil.slashblade.SlashBladeCreativeGroup;
import mods.flammpfeil.slashblade.capability.slashblade.BladeStateAccess;
import mods.flammpfeil.slashblade.registry.SlashBladeItems;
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
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.concurrent.CompletableFuture;

@Mod(Murasame.MOD_ID)
public class Murasame {
    public static final String MOD_ID = "murasame";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(BuiltInRegistries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MURASAME_TAB =
            CREATIVE_MODE_TABS.register(
                    "murasame_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.murasame_tab"))
                            .withTabsBefore(SlashBladeCreativeGroup.SLASHBLADE_GROUP.getId())
                            .icon(() -> {
                                ItemStack stack = new ItemStack(SlashBladeItems.SLASHBLADE.get());
                                BladeStateAccess.of(stack).ifPresent(state -> {
                                    state.setModel(prefix("models/murasame/murasamemaru_awakened.obj"));
                                    state.setTexture(prefix("models/murasame/murasamemaru_awakened.png"));
                                });
                                return stack;
                            })
                            .displayItems(Murasame::fillBlades)
                            .build()
            );

    public Murasame(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, cn.adwadg.murasame.config.ModConfig.SPEC);

        CREATIVE_MODE_TABS.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        SERegistry.SPECIAL_EFFECTS.register(modEventBus);
        ComboStateRegistry.COMBO_STATES.register(modEventBus);
        SlashArtsRegistry.SLASH_ARTS.register(modEventBus);
        SoundRegistry.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModBlocks.ITEMS.register(modEventBus);
        ModEntities.BLOCK_ENTITIES.register(modEventBus);

        ModEntities.registerAttributes(modEventBus);
        modEventBus.addListener(NetworkHandler::register);
        modEventBus.addListener(this::onGatherData);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientRegistration.register(modEventBus);
        }
    }

    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void fillBlades(
            CreativeModeTab.ItemDisplayParameters parameters,
            CreativeModeTab.Output output
    ) {
        MurasameBladeHelper.create(parameters.holders(), MurasameBladeHelper.MURASAMEMARU)
                .ifPresent(output::accept);
        MurasameBladeHelper.create(parameters.holders(), MurasameBladeHelper.MURASAMEMARU_AWAKENED)
                .ifPresent(output::accept);
        output.accept(ModBlocks.EMBEDDED_STONE_ITEM.get());
        output.accept(ModBlocks.EMPTY_STONE_ITEM.get());
    }

    private void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        if (event.includeServer()) {
            generator.addProvider(true, new ModAdvancementProvider(output, registries, existingFileHelper));
        }
    }

    public static void playSound(Player player, SoundEvent sound) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.serverLevel().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    sound,
                    player.getSoundSource(),
                    1.0F,
                    1.0F
            );
        }
    }

}
