package com.example.technique.earth;

import com.example.items.ModEntities;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

public class EarthCloneEntity extends PathfinderMob {

    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID =
            SynchedEntityData.defineId(EarthCloneEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> FORMATION =
            SynchedEntityData.defineId(EarthCloneEntity.class, EntityDataSerializers.INT);

    private static final double MAX_OWNER_DISTANCE_SQR = 100.0;
    private static final int OWNER_CHECK_INTERVAL = 2;
    private static final int TARGET_SCAN_INTERVAL = 8;
    private static final float BASE_HEALTH = 7.0f;
    private static final float STAT_SCALE = 0.3f;

    public EarthCloneEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.ARMOR, 0.0)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    public static EarthCloneEntity spawnFor(ServerPlayer owner, EarthCloneFormation formation) {
        EarthCloneEntity clone = new EarthCloneEntity(ModEntities.EARTH_CLONE, owner.level());
        clone.setOwnerUuid(owner.getUUID());
        clone.setFormation(formation);
        clone.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), owner.getXRot());
        clone.setYRot(owner.getYRot());
        clone.setYBodyRot(owner.getYRot());
        clone.setYHeadRot(owner.getYRot());
        clone.setXRot(owner.getXRot());
        clone.applyOwnerStats(owner);
        clone.copyVisualEquipment(owner);
        owner.level().addFreshEntity(clone);
        return clone;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05, true));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER_UUID, Optional.empty());
        this.entityData.define(FORMATION, EarthCloneFormation.FOLLOW.ordinal());
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(ownerUuid));
    }

    public UUID getOwnerUuid() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public EarthCloneFormation getFormation() {
        return EarthCloneFormation.fromOrdinal(this.entityData.get(FORMATION));
    }

    public void setFormation(EarthCloneFormation formation) {
        this.entityData.set(FORMATION, formation == null ? EarthCloneFormation.FOLLOW.ordinal() : formation.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        ServerPlayer owner = getOwnerPlayer();
        if (owner == null || !owner.isAlive()) {
            crumble();
            return;
        }

        if (this.tickCount % OWNER_CHECK_INTERVAL == 0) {
            copyVisualEquipment(owner);
            if (this.distanceToSqr(owner) > MAX_OWNER_DISTANCE_SQR) {
                crumble();
                return;
            }
            updateFormationMovement(owner);
        }

        if (this.tickCount % TARGET_SCAN_INTERVAL == 0) {
            updateTarget(owner);
        }

        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || !isValidTarget(owner, target))) {
            this.setTarget(null);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (!hurt) {
            return false;
        }

        Entity attacker = source.getEntity();
        ServerPlayer owner = getOwnerPlayer();
        if (owner != null && attacker instanceof LivingEntity living && isValidTarget(owner, living)) {
            this.setTarget(living);
        }

        if (this.getHealth() <= 0.0f && !this.level().isClientSide) {
            crumble();
        }
        return true;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide) {
            crumble();
        }
    }

    @Override
    public boolean shouldShowName() {
        return false;
    }

    @Override
    protected void dropAllDeathLoot(DamageSource damageSource) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
        tag.putInt("Formation", getFormation().ordinal());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwnerUuid(tag.getUUID("Owner"));
        }
        setFormation(EarthCloneFormation.fromOrdinal(tag.getInt("Formation")));
    }

    private void applyOwnerStats(ServerPlayer owner) {
        NinjaStats stats = ((NinjaStatsAttachment) owner).getNinjaStats();
        int scaledStrength = Math.max(1, Math.round(stats.getEffectiveStrength() * STAT_SCALE));
        int scaledSpeed = Math.max(1, Math.round(stats.getEffectiveSpeed() * STAT_SCALE));
        int scaledDurability = Math.max(1, Math.round(stats.getEffectiveDurability() * STAT_SCALE));

        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(BASE_HEALTH);
        }
        if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.4 + Math.max(0, scaledStrength - 1) * 0.45);
        }
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(Math.min(0.34, 0.22 + Math.max(0, scaledSpeed - 1) * 0.012));
        }
        if (this.getAttribute(Attributes.ARMOR) != null) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(Math.min(6.0, Math.max(0, scaledDurability - 1) * 0.55));
        }
        this.setHealth(BASE_HEALTH);
    }

    private void updateFormationMovement(ServerPlayer owner) {
        if (this.getTarget() != null) {
            this.setSprinting(true);
            return;
        }

        EarthCloneFormation formation = getFormation();
        Vec3 desiredPosition = switch (formation) {
            case FOLLOW -> owner.position().add(getFollowOffset(owner));
            case ATTACK -> owner.position().add(getAttackIdleOffset(owner));
            case DEFEND -> owner.position().add(getDefendOffset(owner));
        };

        double distanceToDesired = this.position().distanceToSqr(desiredPosition);
        if (distanceToDesired > 2.25) {
            boolean shouldSprint = formation == EarthCloneFormation.ATTACK
                    || owner.isSprinting()
                    || distanceToDesired > 9.0;
            double speed = shouldSprint ? 1.25 : (formation == EarthCloneFormation.ATTACK ? 1.08 : 0.95);
            this.setSprinting(shouldSprint);
            this.getNavigation().moveTo(desiredPosition.x, desiredPosition.y, desiredPosition.z, speed);
        } else {
            this.setSprinting(false);
            this.getNavigation().stop();
        }
    }

    private void updateTarget(ServerPlayer owner) {
        LivingEntity preferredTarget = switch (getFormation()) {
            case FOLLOW -> findImmediateThreat(owner, 4.0);
            case ATTACK -> findAttackTarget(owner, 10.0);
            case DEFEND -> findDefendTarget(owner, 6.0);
        };

        if (preferredTarget != null) {
            this.setTarget(preferredTarget);
        } else if (getFormation() != EarthCloneFormation.ATTACK) {
            this.setTarget(null);
        }
    }

    private LivingEntity findImmediateThreat(ServerPlayer owner, double radius) {
        LivingEntity attacker = owner.getLastHurtByMob();
        if (attacker != null && isValidTarget(owner, attacker) && this.distanceToSqr(attacker) <= radius * radius) {
            return attacker;
        }
        return findNearestValidTarget(owner, radius);
    }

    private LivingEntity findAttackTarget(ServerPlayer owner, double radius) {
        LivingEntity ownerTarget = owner.getLastHurtMob();
        if (ownerTarget != null && isValidTarget(owner, ownerTarget) && this.distanceToSqr(ownerTarget) <= radius * radius) {
            return ownerTarget;
        }

        LivingEntity attacker = owner.getLastHurtByMob();
        if (attacker != null && isValidTarget(owner, attacker) && this.distanceToSqr(attacker) <= radius * radius) {
            return attacker;
        }
        return findNearestValidTarget(owner, radius);
    }

    private LivingEntity findDefendTarget(ServerPlayer owner, double radius) {
        LivingEntity attacker = owner.getLastHurtByMob();
        if (attacker != null && isValidTarget(owner, attacker) && owner.distanceToSqr(attacker) <= radius * radius) {
            return attacker;
        }

        LivingEntity ownerTarget = owner.getLastHurtMob();
        if (ownerTarget != null && isValidTarget(owner, ownerTarget) && owner.distanceToSqr(ownerTarget) <= radius * radius) {
            return ownerTarget;
        }
        return findNearestValidTarget(owner, radius);
    }

    private LivingEntity findNearestValidTarget(ServerPlayer owner, double radius) {
        AABB searchBox = this.getBoundingBox().inflate(radius);
        return this.level().getEntitiesOfClass(LivingEntity.class, searchBox,
                        entity -> isValidTarget(owner, entity))
                .stream()
                .min(Comparator.comparingDouble(this::distanceToSqr))
                .orElse(null);
    }

    private boolean isValidTarget(ServerPlayer owner, LivingEntity entity) {
        if (entity == null || entity == this || entity == owner || !entity.isAlive()) {
            return false;
        }
        if (entity instanceof EarthCloneEntity earthClone && owner.getUUID().equals(earthClone.getOwnerUuid())) {
            return false;
        }
        if (entity instanceof com.example.technique.clone.IllusionCloneEntity illusionClone && owner.getUUID().equals(illusionClone.getOwnerUuid())) {
            return false;
        }
        if (entity instanceof Player player) {
            return !owner.getUUID().equals(player.getUUID());
        }
        return entity instanceof Enemy;
    }

    private Vec3 getFollowOffset(ServerPlayer owner) {
        Vec3 ownerMotion = owner.getDeltaMovement();
        if (ownerMotion.horizontalDistanceSqr() > 1.0E-4) {
            Vec3 moveDir = new Vec3(ownerMotion.x, 0.0, ownerMotion.z).normalize();
            Vec3 side = new Vec3(-moveDir.z, 0.0, moveDir.x);
            return side.scale(1.5);
        }

        Vec3 look = owner.getLookAngle();
        Vec3 behind = new Vec3(-look.x, 0.0, -look.z);
        if (behind.lengthSqr() < 1.0E-4) {
            behind = new Vec3(0.0, 0.0, -1.0);
        } else {
            behind = behind.normalize();
        }
        return behind.scale(1.4);
    }

    private Vec3 getAttackIdleOffset(ServerPlayer owner) {
        Vec3 look = owner.getLookAngle().normalize();
        if (look.lengthSqr() < 1.0E-4) {
            look = new Vec3(0.0, 0.0, 1.0);
        }
        return look.scale(2.5);
    }

    private Vec3 getDefendOffset(ServerPlayer owner) {
        Vec3 look = owner.getLookAngle();
        Vec3 side = new Vec3(look.z, 0.0, -look.x).normalize();
        if (side.lengthSqr() < 1.0E-4) {
            side = new Vec3(-1.0, 0.0, 0.0);
        }
        return side.scale(1.5);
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

    private ServerPlayer getOwnerPlayer() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        UUID ownerUuid = getOwnerUuid();
        if (ownerUuid == null) {
            return null;
        }
        Player owner = serverLevel.getPlayerByUUID(ownerUuid);
        return owner instanceof ServerPlayer serverPlayer ? serverPlayer : null;
    }

    private void crumble() {
        if (this.level() instanceof ServerLevel serverLevel) {
            BlockPos pos = this.blockPosition();
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()),
                    this.getX(), this.getY() + 0.9, this.getZ(), 14, 0.24, 0.45, 0.24, 0.02);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, serverLevel.getBlockState(pos)),
                    this.getX(), this.getY() + 0.8, this.getZ(), 8, 0.22, 0.35, 0.22, 0.015);
            this.playSound(SoundEvents.MUD_BREAK, 0.55f, 0.95f);
        }
        this.discard();
    }
}
