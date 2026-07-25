package cn.adwadg.murasame.Entities;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.client.utils.CombatTracker;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

import static net.minecraft.util.Mth.lerp;

public class EntityMurasameSoul extends PathfinderMob {

    private int aliveTicks = 0;
    private double lastX = 0;
    private double lastY = 0;


    // 閸氬本顒為弫鐗堝祦鐎规矮绠?
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(
            EntityMurasameSoul.class,
            EntityDataSerializers.OPTIONAL_UUID
    );

    public static final EntityDataAccessor<Boolean> VISIBLE = SynchedEntityData.defineId(
            EntityMurasameSoul.class,
            EntityDataSerializers.BOOLEAN
    );

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Nullable
    private Player cachedOwner;
    public int hideCooldown = 0;



    public EntityMurasameSoul(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setNoAi(true);
        this.setSilent(true);
        this.setInvisible(false);
        this.noPhysics = true; // 濞ｈ濮為悧鈺冩倞缁備胶鏁?
        this.setNoGravity(true);
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.murasame.soul"); // 閼奉亜鐣炬稊澶婃倳缁?
    }


    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(VISIBLE, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.entityData.get(OWNER_UUID).ifPresent(uuid ->
                tag.putUUID("OwnerUUID", uuid)
        );
        tag.putBoolean("Visible", this.entityData.get(VISIBLE));
        tag.putInt("HideCooldown", this.hideCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("OwnerUUID")) {
            this.entityData.set(OWNER_UUID, Optional.of(tag.getUUID("OwnerUUID")));
        }
        if (tag.contains("Visible")) {
            this.entityData.set(VISIBLE, tag.getBoolean("Visible"));
        }
        if (tag.contains("HideCooldown")) {
            this.hideCooldown = tag.getInt("HideCooldown");
        }
    }

    public void setVisible(boolean visibility){
        this.setInvisible(!visibility);
        this.entityData.set(VISIBLE, visibility);
    }

    public boolean isVisible() {
        return this.entityData.get(VISIBLE);
    }

    // 濞ｈ濮為幐浣风畽閸栨牔绻氶幎?
    @Override
    public boolean isPersistenceRequired() {
        return true; // 闂冨弶顒涚悮顐ュ殰閻掕埖绔婚梽?
    }

    // 娣囶喗鏁紅ick閺傝纭?
    @Override
    public void tick() {
        super.tick();

        aliveTicks++;

        // 閸欘亜婀張宥呭缁旑垰顦╅悶?
        if (!this.level().isClientSide) {
            // Owner濡偓閺屻儱顤冨铏瑰

            if (this.cachedOwner == null) {
                this.entityData.get(OWNER_UUID).ifPresent(uuid -> {
                    Entity entity = ((ServerLevel)this.level()).getEntity(uuid);
                    if (entity instanceof Player player) {
                        this.cachedOwner = player;
                        Murasame.LOGGER.debug("瀵搫鍩楃紒鎴濈暰Owner: {}", player);
                    } else {
                        Murasame.LOGGER.warn("Owner entity not found, discarding Murasame soul");
                        this.discard();
                    }
                });
            }
            if (aliveTicks > 20) {
                if (this.cachedOwner == null || !this.cachedOwner.isAlive()) {
                    this.discard();
                    return;
                }

                // 娑撱儲鐗哥捄婵堫瀲濡偓閺屻儻绱欓崝鐘插弳0.5閺嶇厧顔愬顕嗙礆
                if (this.distanceToSqr(this.cachedOwner) > 64.25) {
                    this.discard();
                    return;
                }
            }


            // 鐎涙ɑ妞垮Λ鈧弻?
            if (this.cachedOwner != null) {
                // 婵″倹鐏塐wner濮濊楠搁幋鏍獩缁傛槒绻冩潻?>64閺?
                if (!this.cachedOwner.isAlive() ||
                        this.distanceToSqr(this.cachedOwner) > 4096) {
                    this.discard();
                    return;
                }
                if(cachedOwner.getXRot()!=lastX || cachedOwner.getY()!=lastY){
                    updatePosition();
                }
            }
        }

        /*if (cachedOwner != null && !CombatTracker.isInCombat(cachedOwner)) {
            this.setVisible(false);
        }else{
            this.setVisible(true);
        }*/
        if(cachedOwner != null){
            lastX = cachedOwner.getXRot();
            lastY = cachedOwner.getYRot();
        }
    }

    // 娣囶喗鏁紆pdatePosition閺傝纭?
    private void updatePosition() {

        float distance = 3.5f;
        float horizontalOffset = -2.3f;

        // 鐠侊紕鐣绘担宥囩枂
        Vec3 position = null;
        if (cachedOwner != null) {
            position = calculateLeftFrontPosition(cachedOwner, distance, horizontalOffset);
        }

        // 閺囧瓨鏌婄€圭偘缍嬫担宥囩枂
        this.setPos(position.x, position.y, position.z);

        // 閸欘垶鈧绱扮拋鈺佺杽娴ｆ捇娼伴張婵堝负鐎?
        if (cachedOwner != null) {
            this.lookAt(EntityAnchorArgument.Anchor.EYES, cachedOwner.getEyePosition());
        }
        // 瀵搫鍩楁担宥囩枂閸氬本顒?
        this.hasImpulse = true;
    }

    public Vec3 calculateLeftFrontPosition(Player player, float distance, float horizontalOffset) {
        // 閼惧嘲褰囬悳鈺侇啀鐟欏棜顫楅崥鎴﹀櫤
        Vec3 lookVec = player.getLookAngle();

        // 鐠侊紕鐣诲锔芥煙閸氭垵鎮滈柌蹇ョ礄鐟欏棜顫楅崥鎴﹀櫤缂佹槡鏉炲瓨妫嗘潪?90鎼达讣绱?
        Vec3 leftVec = new Vec3(-lookVec.z, 0, lookVec.x).normalize();

        // 鐠侊紕鐣婚惄顔界垼娴ｅ秶鐤?
        Vec3 frontOffset = lookVec.scale(distance); // 閸撳秵鏌熼崑蹇曅?
        Vec3 leftOffset = leftVec.scale(horizontalOffset); // 瀹革缚鏅堕崑蹇曅?

        // 缂佸嫬鎮庢担宥囩枂
        return player.getEyePosition()
                .add(frontOffset)
                .add(leftOffset)
                .subtract(0, this.getBbHeight() / 2, 0); // 鐠嬪啯鏆ｆ妯哄娴ｅ灝鐤勬担鎾剁彲閸︺劌婀撮棃顫瑐
    }



    // 濞ｈ濮炵€瑰鍙忛弽锟犵崣
    @Override
    public void setYRot(float yRot) {
        if (Float.isFinite(yRot)) {
            super.setYRot(yRot);
        } else {
            Murasame.LOGGER.error("鐏忔繆鐦拋鍓х枂閺冪姵鏅Rot: {}", yRot);
        }
    }

    @Override
    public void setXRot(float xRot) {
        if (Float.isFinite(xRot)) {
            super.setXRot(xRot);
        } else {
            Murasame.LOGGER.error("鐏忔繆鐦拋鍓х枂閺冪姵鏅Rot: {}", xRot);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        Murasame.LOGGER.warn("鐎圭偘缍嬬悮顐ば╅梽?| 閸樼喎娲? {} | Tick: {} | 娴ｅ秶鐤? {},{},{}",
                reason, aliveTicks, getX(), getY(), getZ());
        super.remove(reason);
    }


    public void setOwner(Player player) {
        this.cachedOwner = player;
        UUID uuid = player.getUUID();
        this.entityData.set(OWNER_UUID, Optional.of(uuid));
    }


    public void hideTemporarily(int ticks) {
        this.hideCooldown = ticks;
    }

    @Override
    public boolean is(Entity entity) {
        // 绾喕绻氭稉宥勭窗鐞氼偉顕ょ拋銈勮礋閸忔湹绮€圭偘缍?
        return this == entity;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (OWNER_UUID.equals(key)) {
            this.cachedOwner = null; // 瀵搫鍩楅柌宥嗘煀閼惧嘲褰噊wner
        }
        if (VISIBLE.equals(key)) {
            // 瑜版挸褰茬憴浣光偓褎鏆熼幑顔芥纯閺傜増妞傞敍灞芥倱濮濄儱鍩岀€圭偘缍嬮悩鑸碘偓?
            this.setInvisible(!this.entityData.get(VISIBLE));
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        // 绾喕绻氭担璺ㄦ暏Forge閻ㄥ嫮缍夌紒婊呴兇缂?
        return super.getAddEntityPacket(serverEntity);
    }
    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        // 瀵搫鍩楅崥灞绢劄閸忔娊鏁弫鐗堝祦
        this.setInvisible(!this.entityData.get(VISIBLE));
    }

    @Override
    public boolean isPickable() {
        return false; // 娑撳秴褰茬悮顐︹偓澶夎厬
    }
    @Override
    public boolean isAttackable() {
        return false; // 娑撳秴褰茬悮顐ｆ暰閸?
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false; // 鐎瑰苯鍙忛崗宥囨焻娴笺倕顔?
    }
}
