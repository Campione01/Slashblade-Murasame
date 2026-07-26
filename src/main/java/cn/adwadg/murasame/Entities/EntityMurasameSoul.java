package cn.adwadg.murasame.Entities;

import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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

public class EntityMurasameSoul extends PathfinderMob {
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(
            EntityMurasameSoul.class,
            EntityDataSerializers.OPTIONAL_UUID
    );
    @Nullable
    private Player cachedOwner;
    private float lastOwnerYaw = Float.NaN;
    private float lastOwnerPitch = Float.NaN;

    public EntityMurasameSoul(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setInvulnerable(true);
        this.setNoAi(true);
        this.setSilent(true);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.murasame.soul");
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_UUID, Optional.empty());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Player owner = resolveOwner(serverLevel);
        if (owner == null || !owner.isAlive() || owner.isRemoved()) {
            this.discard();
            return;
        }

        Vec3 desiredPosition = calculateLeftFrontPosition(owner, 3.5F, -2.3F);
        boolean moved = this.position().distanceToSqr(desiredPosition) > 0.0025D;
        boolean rotated = !Float.isFinite(this.lastOwnerYaw)
                || Math.abs(owner.getYRot() - this.lastOwnerYaw) > 0.5F
                || Math.abs(owner.getXRot() - this.lastOwnerPitch) > 0.5F;

        if (moved) {
            this.setPos(desiredPosition.x, desiredPosition.y, desiredPosition.z);
        }
        if (moved || rotated) {
            this.lookAt(EntityAnchorArgument.Anchor.EYES, owner.getEyePosition());
            this.lastOwnerYaw = owner.getYRot();
            this.lastOwnerPitch = owner.getXRot();
        }
    }

    @Nullable
    private Player resolveOwner(ServerLevel level) {
        if (this.cachedOwner != null
                && this.cachedOwner.isAlive()
                && this.cachedOwner.level() == level
                && isOwnedBy(this.cachedOwner)) {
            return this.cachedOwner;
        }

        this.cachedOwner = getOwnerUuid()
                .map(level::getPlayerByUUID)
                .orElse(null);
        return this.cachedOwner;
    }

    public void setOwner(Player player) {
        this.cachedOwner = player;
        this.entityData.set(OWNER_UUID, Optional.of(player.getUUID()));
    }

    public Optional<UUID> getOwnerUuid() {
        return this.entityData.get(OWNER_UUID);
    }

    public boolean isOwnedBy(Player player) {
        return getOwnerUuid().map(player.getUUID()::equals).orElse(false);
    }

    public Vec3 calculateLeftFrontPosition(Player player, float distance, float horizontalOffset) {
        Vec3 look = player.getLookAngle();
        Vec3 horizontalLook = new Vec3(look.x, 0.0D, look.z);
        if (horizontalLook.lengthSqr() < 1.0E-6D) {
            horizontalLook = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        horizontalLook = horizontalLook.normalize();
        Vec3 left = new Vec3(-horizontalLook.z, 0.0D, horizontalLook.x);
        return player.position()
                .add(0.0D, player.getEyeHeight() - this.getBbHeight() * 0.5D, 0.0D)
                .add(horizontalLook.scale(distance))
                .add(left.scale(horizontalOffset));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (OWNER_UUID.equals(key)) {
            this.cachedOwner = null;
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity;
    }
}
