package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import cn.adwadg.murasame.client.renderer.EmbeddedBladeStoneRenderer;
import cn.adwadg.murasame.client.renderer.MurasameSoulRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, Murasame.MOD_ID);

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Murasame.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EmbeddedBladeStoneEntity>> EMBEDDED_STONE_ENTITY = BLOCK_ENTITIES.register("embedded_stone",
            () -> BlockEntityType.Builder.of(EmbeddedBladeStoneEntity::new, ModBlocks.EMBEDDED_STONE.get()).build(null));

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMurasameSoul>> MURASAME_SOUL =
            ENTITIES.register("murasame_soul", () ->
                    EntityType.Builder.of(EntityMurasameSoul::new, MobCategory.MISC)
                            .sized(0.5f, 1.8f) // 鏇村悎閫傜殑纰版挒绠?
                            .clientTrackingRange(16)
                            .updateInterval(2)
                            .noSummon()
                            .fireImmune()
                            .build("murasame_soul"));
    // 鍦ㄤ富绫诲垵濮嬪寲鏃惰皟鐢?
    public static void registerAttributes(IEventBus eventBus) {
        eventBus.addListener(EventPriority.NORMAL, false, EntityAttributeCreationEvent.class,
                event -> event.put(MURASAME_SOUL.get(), EntityMurasameSoul.createAttributes().build()));
    }

}
