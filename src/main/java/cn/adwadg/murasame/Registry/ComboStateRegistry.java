package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Slasharts.SpatialSlash;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ComboStateRegistry {
    public static final DeferredRegister<ComboState> COMBO_STATES =
            DeferredRegister.create(ComboState.REGISTRY_KEY, Murasame.MOD_ID);

    public static final DeferredHolder<ComboState, ComboState> SPATIAL_SLASH = COMBO_STATES.register(
            "spatial_slash",
            ComboState.Builder.newInstance()
                    .startAndEnd(0, 60)
                    .priority(60)
                    .speed(1.5F)
                    .next(entity -> SlashBlade.prefix("none"))
                    .nextOfTimeout(entity -> SlashBlade.prefix("none"))

                    // The heartbeat lets the server release an interrupted cast promptly.
                    .addTickAction(SpatialSlash::tickSpatialSlash)

                    .addTickAction(ComboState.TimeLineTickAction.getBuilder()
                            .put(0, entity -> {
                                SpatialSlash.doSpatialSlash(entity);
                                SpatialSlash.executeSingleSlash(entity, 0, 1.0F);
                            })
                            .put(2, entity -> SpatialSlash.executeSingleSlash(entity, 72, 1.1F))
                            .put(4, entity -> SpatialSlash.executeSingleSlash(entity, 144, 1.2F))
                            .put(6, entity -> SpatialSlash.executeSingleSlash(entity, 216, 1.1F))
                            .put(8, entity -> SpatialSlash.executeSingleSlash(entity, 288, 1.0F))
                            .put(10, entity -> SpatialSlash.executeSingleSlash(entity, 36, 1.3F))
                            .put(12, entity -> SpatialSlash.executeSingleSlash(entity, 108, 1.4F))
                            .put(14, entity -> SpatialSlash.executeSingleSlash(entity, 180, 1.5F))
                            .put(16, entity -> SpatialSlash.executeSingleSlash(entity, 252, 1.4F))
                            .put(18, entity -> SpatialSlash.executeSingleSlash(entity, 324, 1.3F))
                            .put(25, SpatialSlash::releaseSpatialHold)
                            .build())

                    .addHitEffect((target, attacker) -> {
                        float distance = target.distanceTo(attacker);
                        int stunTime = distance < 3 ? 40 : 25;
                        StunManager.setStun(target, stunTime);
                    })
                    ::build
    );
}
