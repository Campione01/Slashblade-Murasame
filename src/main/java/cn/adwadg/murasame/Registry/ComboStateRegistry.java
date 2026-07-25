package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Slasharts.SpatialSlash;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.ability.StunManager;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ComboStateRegistry {
    public static final DeferredRegister<ComboState> COMBO_STATES =
            DeferredRegister.create(ComboState.REGISTRY_KEY, Murasame.MOD_ID);

    public static final DeferredHolder<ComboState, ComboState> SPATIAL_SLASH = COMBO_STATES.register("spatial_slash",
            ComboState.Builder.newInstance()
                    .startAndEnd(0, 60)  // 缂╃煭涓?0甯э紝鏇寸揣鍑?
                    .priority(60)
                    .speed(1.5F)  // 杩涗竴姝ュ姞蹇姩鐢婚€熷害
                    .next(entity -> SlashBlade.prefix("none"))
                    .nextOfTimeout(entity -> SlashBlade.prefix("none"))

                    // 绔嬪嵆寮€濮嬬┖闂村浐瀹氬拰绗竴杞柀鍑?
                    .addTickAction(ComboState.TimeLineTickAction.getBuilder()
                            .put(0, SpatialSlash::doSpatialSlash) // 绔嬪嵆绌洪棿鍥哄畾
                            .put(0, (entityIn) -> entityIn.setDeltaMovement(Vec3.ZERO)) // 瀹屽叏鍋滄绉诲姩
                            .put(0, (entity) -> SpatialSlash.executeSingleSlash(entity, 0, 1.0F)) // 绔嬪嵆绗?閬撴柀鍑?
                            .build())

                    // 杩炵画鏂╁嚮搴忓垪 - 浠庣0甯х珛鍗冲紑濮?
                    .addTickAction(ComboState.TimeLineTickAction.getBuilder()
                            // 绗竴杞揩閫熸柀鍑?(0-10甯?
                            .put(2, (entity) -> SpatialSlash.executeSingleSlash(entity, 72, 1.1F))
                            .put(4, (entity) -> SpatialSlash.executeSingleSlash(entity, 144, 1.2F))
                            .put(6, (entity) -> SpatialSlash.executeSingleSlash(entity, 216, 1.1F))
                            .put(8, (entity) -> SpatialSlash.executeSingleSlash(entity, 288, 1.0F))

                            // 绗簩杞己鍔涙柀鍑?(10-20甯?
                            .put(10, (entity) -> SpatialSlash.executeSingleSlash(entity, 36, 1.3F))
                            .put(12, (entity) -> SpatialSlash.executeSingleSlash(entity, 108, 1.4F))
                            .put(14, (entity) -> SpatialSlash.executeSingleSlash(entity, 180, 1.5F))
                            .put(16, (entity) -> SpatialSlash.executeSingleSlash(entity, 252, 1.4F))
                            .put(18, (entity) -> SpatialSlash.executeSingleSlash(entity, 324, 1.3F))
                            .build())

                    // 鏀舵嫑鍜屾仮澶?- 鏂╁嚮缁撴潫鍚庣珛鍗冲紑濮?
                    .addTickAction(ComboState.TimeLineTickAction.getBuilder()
                            .put(25, SpatialSlash::releaseSpatialHold) // 鎻愬墠閲婃斁绌洪棿鍥哄畾
                            .put(40, (entityIn) -> {
                                // 蹇€熸仮澶嶇Щ鍔ㄨ兘鍔?
                                Vec3 current = entityIn.getDeltaMovement();
                                entityIn.setDeltaMovement(current.scale(2.0));
                            })
                            .build())

                    // 鍛戒腑鏁堟灉
                    .addHitEffect((target, attacker) -> {
                        float distance = target.distanceTo(attacker);
                        int stunTime = distance < 3 ? 40 : 25;
                        StunManager.setStun(target, stunTime);
                    })
                    ::build);

}
