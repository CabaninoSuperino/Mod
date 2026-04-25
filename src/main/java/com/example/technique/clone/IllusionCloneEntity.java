package com.example.technique.clone;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.UUID;

public class IllusionCloneEntity extends PathfinderMob {

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(IllusionCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private int lifeTicks = 20 * 20;

    public IllusionCloneEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = false;
        this.setNoAi(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER_UUID, Optional.empty());
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerUuid));
    }

    public UUID getOwnerUuid() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    @Override
    public void tick() {
        super.tick();
        updateClonePose();

        if (this.level().isClientSide) {
            return;
        }

        if (--lifeTicks <= 0) {
            vanish();
            return;
        }

        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(0.08),
                target -> target instanceof LivingEntity && target.isAlive() && target != this)) {
            UUID ownerUuid = getOwnerUuid();
            if (ownerUuid != null && ownerUuid.equals(entity.getUUID())) {
                continue;
            }
            vanish();
            return;
        }
    }

    private void updateClonePose() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid == null) {
            return;
        }

        Player owner = serverLevel.getPlayerByUUID(ownerUuid);
        if (owner == null || !owner.isAlive()) {
            return;
        }

        copyVisualEquipment(owner);

        Player lookTarget = serverLevel.getNearestPlayer(this, 8.0);
        if (lookTarget != null) {
            double dx = lookTarget.getX() - this.getX();
            double dy = lookTarget.getEyeY() - this.getEyeY();
            double dz = lookTarget.getZ() - this.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);

            float headYaw = (float) (net.minecraft.util.Mth.atan2(dz, dx) * (180.0F / Math.PI)) - 90.0f;
            float headPitch = (float) (-(net.minecraft.util.Mth.atan2(dy, horizontal) * (180.0F / Math.PI)));
            float maxHeadYaw = 55.0f;
            float clampedHeadYaw = net.minecraft.util.Mth.clamp(
                    net.minecraft.util.Mth.wrapDegrees(headYaw - this.yBodyRot),
                    -maxHeadYaw,
                    maxHeadYaw
            ) + this.yBodyRot;

            this.yHeadRotO = this.yHeadRot;
            this.xRotO = this.getXRot();
            this.setYHeadRot(net.minecraft.util.Mth.approachDegrees(this.yHeadRot, clampedHeadYaw, 4.0f));
            this.setXRot(net.minecraft.util.Mth.approachDegrees(this.getXRot(), headPitch, 3.0f));
        } else {
            this.yHeadRotO = this.yHeadRot;
            this.xRotO = this.getXRot();
            this.setYHeadRot(net.minecraft.util.Mth.approachDegrees(this.yHeadRot, this.yBodyRot, 3.0f));
            this.setXRot(net.minecraft.util.Mth.approachDegrees(this.getXRot(), 0.0f, 2.0f));
        }
    }

    private void copyVisualEquipment(Player owner) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack ownerStack = owner.getItemBySlot(slot);
            ItemStack cloneStack = this.getItemBySlot(slot);
            if (!ItemStack.matches(cloneStack, ownerStack)) {
                this.setItemSlot(slot, ownerStack.copy());
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            vanish();
        }
        return true;
    }

    private void vanish() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.9, this.getZ(), 10, 0.18, 0.4, 0.18, 0.01);
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                    this.getX(), this.getY() + 0.9, this.getZ(), 8, 0.18, 0.35, 0.18, 0.01);
            this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.45f, 1.45f);
        }
        this.discard();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
        tag.putInt("LifeTicks", lifeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwnerUuid(tag.getUUID("Owner"));
        }
        if (tag.contains("LifeTicks")) {
            lifeTicks = tag.getInt("LifeTicks");
        }
    }
}
