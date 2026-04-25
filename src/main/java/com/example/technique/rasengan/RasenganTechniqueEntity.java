package com.example.technique.rasengan;

import com.example.items.ModEntities;
import com.example.network.StatsSyncPacket;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public class RasenganTechniqueEntity extends Entity {

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(RasenganTechniqueEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final int HOLD_REFRESH_TICKS = 8;
    private static final int UPKEEP_INTERVAL_TICKS = 5;

    private int holdTicksRemaining = HOLD_REFRESH_TICKS;

    public RasenganTechniqueEntity(EntityType<? extends RasenganTechniqueEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public RasenganTechniqueEntity(Level level, LivingEntity owner) {
        this(ModEntities.RASENGAN_TECHNIQUE, level);
        this.setOwnerUuid(owner.getUUID());
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(OWNER_UUID, Optional.empty());
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerUuid));
    }

    public UUID getOwnerUuid() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public void refreshHold() {
        this.holdTicksRemaining = HOLD_REFRESH_TICKS;
    }

    @Override
    public void tick() {
        super.tick();

        LivingEntity owner = getOwnerEntity();
        if (owner == null || !owner.isAlive()) {
            this.discard();
            return;
        }

        Vec3 look = owner.getLookAngle().normalize();
        Vec3 side = new Vec3(-look.z, 0.0, look.x);
        if (side.lengthSqr() > 1.0E-4) {
            side = side.normalize();
        }

        Vec3 handPos = owner.getEyePosition()
                .add(look.scale(0.55))
                .add(side.scale(0.24))
                .add(0.0, -0.28, 0.0);

        this.setPos(handPos.x, handPos.y, handPos.z);
        this.setYRot(owner.getYRot());
        this.setXRot(owner.getXRot());
        this.setDeltaMovement(Vec3.ZERO);

        if (this.level().isClientSide) {
            tickClientParticles();
        }

        if (!this.level().isClientSide) {
            this.holdTicksRemaining--;
            if (this.holdTicksRemaining <= 0) {
                this.discard();
                return;
            }

            if (this.tickCount % UPKEEP_INTERVAL_TICKS == 0 && owner instanceof ServerPlayer serverPlayer) {
                NinjaStats stats = ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
                float upkeepCost = RasenganTechnique.getUpkeepCost(serverPlayer);
                if (!stats.useChakra(upkeepCost)) {
                    this.discard();
                    return;
                }
                StatsSyncPacket.sendIfDirty(serverPlayer, 2);
            }
        }
    }

    private void tickClientParticles() {
        if (this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.01, 0.0);
        }
        if (this.tickCount % 3 == 0) {
            this.level().addParticle(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 0.0, 0.02, 0.0);
        }
        if (this.tickCount % 4 == 0) {
            this.level().addParticle(ParticleTypes.PORTAL, this.getX(), this.getY(), this.getZ(), 0.0, 0.02, 0.0);
        }
    }

    public void performStrike(ServerPlayer owner) {
        Vec3 look = owner.getLookAngle().normalize();
        Vec3 center = this.position().add(look.scale(0.55));
        AABB hitBox = new AABB(center.x - 0.8, center.y - 0.8, center.z - 0.8, center.x + 0.8, center.y + 0.8, center.z + 0.8);

        for (LivingEntity target : owner.serverLevel().getEntitiesOfClass(LivingEntity.class, hitBox,
                entity -> entity.isAlive() && entity != owner)) {
            target.hurt(owner.damageSources().mobAttack(owner), 6.5f);
            target.push(look.x * 0.75, 0.15, look.z * 0.75);
            target.hurtMarked = true;
        }

        HitResult hit = owner.pick(2.8, 0.0f, false);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = BlockPos.containing(hit.getLocation());
            breakBlock(owner.serverLevel(), owner, blockPos);
        }
    }

    private void breakBlock(ServerLevel level, ServerPlayer owner, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return;
        }

        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0f || hardness > 5.0f) {
            return;
        }

        level.destroyBlock(pos, false, owner);
        level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.25, 0.25, 0.25, 0.02);
        level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.05);
    }

    private LivingEntity getOwnerEntity() {
        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid == null) {
            return null;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            Entity entity = this.level().getPlayerByUUID(ownerUuid);
            return entity instanceof LivingEntity living ? living : null;
        }

        Entity entity = serverLevel.getEntity(ownerUuid);
        if (entity instanceof LivingEntity living) {
            return living;
        }
        return serverLevel.getPlayerByUUID(ownerUuid);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            setOwnerUuid(tag.getUUID("Owner"));
        }
        if (tag.contains("HoldTicksRemaining")) {
            holdTicksRemaining = tag.getInt("HoldTicksRemaining");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
        tag.putInt("HoldTicksRemaining", holdTicksRemaining);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
