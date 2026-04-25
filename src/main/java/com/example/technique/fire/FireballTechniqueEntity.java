package com.example.technique.fire;

import com.example.items.ModEntities;
import com.example.server.ServerOptimizationConfig;
import com.example.server.ServerTechniqueGuards;
import com.example.technique.TechniqueClashEntity;
import com.example.technique.TechniqueClashProfile;
import com.example.technique.TechniqueClashResolver;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueLogic;
import com.example.technique.TechniqueVfxBudget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FireballTechniqueEntity extends AbstractHurtingProjectile implements TechniqueClashEntity, GeoEntity {

    private static final RawAnimation ROTATION_ANIM = RawAnimation.begin().thenLoop("animation");

    private static final EntityDataAccessor<Float> VISUAL_SCALE =
            SynchedEntityData.defineId(FireballTechniqueEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> CHARGING_VISUAL =
            SynchedEntityData.defineId(FireballTechniqueEntity.class, EntityDataSerializers.BOOLEAN);

    private float impactDamage = 4.0f;
    private int burnTicks = 60;
    private int lifeTicks = 60;
    private float baseTechniqueHealth = 18.0f;
    private float techniqueHealth = 18.0f;
    private boolean extinguishedByClash = false;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public FireballTechniqueEntity(EntityType<? extends FireballTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public FireballTechniqueEntity(Level level, LivingEntity owner, float impactDamage, int burnTicks, float visualScale) {
        this(level, owner, 0.0, 0.0, 0.0, impactDamage, burnTicks, visualScale, 18.0f);
    }

    public FireballTechniqueEntity(Level level, LivingEntity owner, double xPower, double yPower, double zPower,
                                   float impactDamage, int burnTicks, float visualScale, float techniqueHealth) {
        super(ModEntities.FIREBALL_TECHNIQUE, owner, xPower, yPower, zPower, level);
        this.impactDamage = impactDamage;
        this.burnTicks = burnTicks;
        this.lifeTicks = 60 + Math.round(visualScale * 30.0f);
        this.baseTechniqueHealth = Math.max(0.01f, techniqueHealth);
        this.techniqueHealth = techniqueHealth;
        this.setVisualScale(visualScale);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(VISUAL_SCALE, 0.5f);
        this.entityData.define(CHARGING_VISUAL, false);
    }

    @Override
    public void tick() {
        if (this.isChargingVisual()) {
            tickChargingVisual();
            return;
        }

        super.tick();

        updateVisualRotationFromMotion();

        if (extinguishedByClash) {
            this.discard();
            return;
        }

        if (!this.level().isClientSide
                && ServerTechniqueGuards.shouldCheckTechniqueClash(this)
                && TechniqueClashResolver.resolveNearby(this.level(), this, 0.35)) {
            return;
        }

        if (this.level().isClientSide && this.tickCount % 3 == 0) {
            spawnTrailParticles(false);
        }

        lifeTicks--;
        if (lifeTicks <= 0) {
            this.discard();
        }
    }

    private void tickChargingVisual() {
        LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
        if (owner == null || !owner.isAlive()) {
            this.discard();
            return;
        }

        Vec3 look = owner.getLookAngle().normalize();
        Vec3 anchor = owner.getEyePosition().add(look.scale(0.95));
        this.setPos(anchor.x, anchor.y - 0.15, anchor.z);
        this.setYRot(owner.getYRot());
        this.setXRot(owner.getXRot());
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.setVisualScale(Math.min(1.15f, 0.28f + this.tickCount * 0.022f));

        if (this.level().isClientSide) {
            spawnTrailParticles(true);
        }
    }

    private void spawnTrailParticles(boolean chargingVisual) {
        Vec3 facing = chargingVisual
                ? this.getLookAngle()
                : this.getDeltaMovement();
        if (facing.lengthSqr() <= 1.0E-5) {
            facing = new Vec3(0.0, 0.0, 1.0);
        } else {
            facing = facing.normalize();
        }

        double backOffset = chargingVisual ? 0.18 : 0.28;
        Vec3 spawnPos = this.position().subtract(facing.scale(backOffset));
        double flameSpread = chargingVisual ? 0.015 : 0.025;
        double smokeSpread = chargingVisual ? 0.008 : 0.015;
        double flameDrift = chargingVisual ? 0.004 : 0.01;

        if (TechniqueVfxBudget.shouldEmit(this.tickCount, chargingVisual ? 2 : 3)) {
            this.level().addParticle(ParticleTypes.FLAME,
                    spawnPos.x, spawnPos.y, spawnPos.z,
                    -facing.x * flameDrift, -facing.y * flameDrift, -facing.z * flameDrift);
        }

        if (TechniqueVfxBudget.shouldEmit(this.tickCount, chargingVisual ? 4 : 6)) {
            this.level().addParticle(ParticleTypes.SMOKE,
                    spawnPos.x + (this.random.nextDouble() - 0.5) * smokeSpread,
                    spawnPos.y + (this.random.nextDouble() - 0.5) * smokeSpread,
                    spawnPos.z + (this.random.nextDouble() - 0.5) * smokeSpread,
                    -facing.x * (flameDrift * 0.45),
                    -facing.y * (flameDrift * 0.45),
                    -facing.z * (flameDrift * 0.45));
        }
    }

    private void updateVisualRotationFromMotion() {
        Vec3 velocity = this.getDeltaMovement();
        if (velocity.lengthSqr() <= 1.0E-5) {
            return;
        }

        Vec3 normalized = velocity.normalize();
        float targetYaw = (float)(Mth.atan2(normalized.x, normalized.z) * (180.0 / Math.PI));
        float targetPitch = (float)(Mth.atan2(normalized.y, normalized.horizontalDistance()) * (180.0 / Math.PI));
        this.setYRot(targetYaw);
        this.setXRot(targetPitch);
        this.yRotO = targetYaw;
        this.xRotO = targetPitch;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.isChargingVisual()) {
            return;
        }
        if (result.getEntity() == this.getOwner()) {
            return;
        }

        float strengthScale = getStrengthScale();
        float elementalMultiplier = TechniqueLogic.getTargetElementMultiplier(TechniqueElement.FIRE, result.getEntity());
        result.getEntity().hurt(this.damageSources().indirectMagic(this, this.getOwner()), impactDamage * strengthScale * elementalMultiplier);
        result.getEntity().setSecondsOnFire(Math.max(1, Math.round((burnTicks / 20.0f) * strengthScale)));
        explodeAt(result.getLocation(), null);
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.isChargingVisual()) {
            return;
        }
        if (result.getType() == HitResult.Type.ENTITY) {
            onHitEntity((EntityHitResult) result);
        } else if (result.getType() == HitResult.Type.BLOCK) {
            onHitBlock((BlockHitResult) result);
        } else {
            this.discard();
        }
    }

    protected void onHitBlock(BlockHitResult result) {
        if (!(this.level() instanceof ServerLevel)) {
            this.discard();
            return;
        }
        explodeAt(result.getLocation(), result);
    }

    private void explodeAt(Vec3 hitLocation, BlockHitResult blockResult) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            this.discard();
            return;
        }
        ServerOptimizationConfig config = ServerOptimizationConfig.get();

        float strengthScale = getStrengthScale();
        if (config.fireballBlockDamage()) {
            float explosionPower = Math.min(2.4f, (1.1f + this.getVisualScale() * 0.75f) * Math.max(0.35f, strengthScale));
            serverLevel.explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    explosionPower,
                    true,
                    Level.ExplosionInteraction.TNT
            );

            if (blockResult != null && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) {
                BlockPos impactPos = blockResult.getBlockPos();
                Direction face = blockResult.getDirection();
                igniteIfPossible(serverLevel, impactPos.relative(face), face);
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    igniteIfPossible(serverLevel, impactPos.relative(direction), direction);
                }
                igniteIfPossible(serverLevel, impactPos.above(), Direction.UP);
            }
        }

        int flameParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(24));
        if (flameParticles > 0) {
            serverLevel.sendParticles(ParticleTypes.FLAME, hitLocation.x, hitLocation.y, hitLocation.z,
                    flameParticles, 0.3, 0.3, 0.3, 0.03);
        }
        if (config.secondaryServerParticles()) {
            int smokeParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(12));
            if (smokeParticles > 0) {
                serverLevel.sendParticles(ParticleTypes.SMOKE, hitLocation.x, hitLocation.y, hitLocation.z,
                        smokeParticles, 0.34, 0.34, 0.34, 0.01);
            }
        }
        this.discard();
    }

    private void igniteIfPossible(ServerLevel level, BlockPos pos, Direction face) {
        if (!level.isEmptyBlock(pos)) {
            return;
        }

        BlockState fireState = BaseFireBlock.getState(level, pos);
        if (fireState.canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, fireState);
        }
    }

    public float getVisualScale() {
        return this.entityData.get(VISUAL_SCALE);
    }

    public void setVisualScale(float scale) {
        this.entityData.set(VISUAL_SCALE, scale);
    }

    public boolean isChargingVisual() {
        return this.entityData.get(CHARGING_VISUAL);
    }

    public void setChargingVisual(boolean chargingVisual) {
        this.entityData.set(CHARGING_VISUAL, chargingVisual);
        this.noPhysics = chargingVisual;
        if (chargingVisual) {
            this.setNoGravity(true);
        }
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected net.minecraft.core.particles.ParticleOptions getTrailParticle() {
        return ParticleTypes.FLAME;
    }

    @Override
    protected float getInertia() {
        return 0.98f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("ImpactDamage", impactDamage);
        tag.putInt("BurnTicks", burnTicks);
        tag.putInt("LifeTicks", lifeTicks);
        tag.putFloat("BaseTechniqueHealth", baseTechniqueHealth);
        tag.putFloat("TechniqueHealth", techniqueHealth);
        tag.putBoolean("ExtinguishedByClash", extinguishedByClash);
        tag.putFloat("VisualScale", getVisualScale());
        tag.putBoolean("ChargingVisual", isChargingVisual());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        impactDamage = tag.getFloat("ImpactDamage");
        burnTicks = tag.getInt("BurnTicks");
        lifeTicks = tag.getInt("LifeTicks");
        baseTechniqueHealth = tag.getFloat("BaseTechniqueHealth");
        techniqueHealth = tag.getFloat("TechniqueHealth");
        extinguishedByClash = tag.getBoolean("ExtinguishedByClash");
        setVisualScale(tag.getFloat("VisualScale"));
        setChargingVisual(tag.getBoolean("ChargingVisual"));
    }

    @Override
    public TechniqueElement jitsufight$getTechniqueElement() {
        return TechniqueElement.FIRE;
    }

    @Override
    public float jitsufight$getTechniqueHealth() {
        return techniqueHealth;
    }

    @Override
    public void jitsufight$setTechniqueHealth(float health) {
        this.techniqueHealth = Math.max(0.0f, health);
    }

    public float getPowerScale() {
        return getStrengthScale();
    }

    @Override
    public net.minecraft.world.entity.Entity jitsufight$asEntity() {
        return this;
    }

    @Override
    public TechniqueClashProfile jitsufight$getClashProfile() {
        return this.isChargingVisual() ? TechniqueClashProfile.FIELD : TechniqueClashProfile.PROJECTILE;
    }

    @Override
    public void jitsufight$onTechniqueClash(Vec3 clashPoint, boolean survived) {
        if (this.level() instanceof ServerLevel serverLevel) {
            ServerOptimizationConfig config = ServerOptimizationConfig.get();
            if (survived) {
                if (config.secondaryServerParticles()) {
                    int smokeParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(10));
                    if (smokeParticles > 0) {
                        serverLevel.sendParticles(ParticleTypes.SMOKE, clashPoint.x, clashPoint.y, clashPoint.z,
                                smokeParticles, 0.18, 0.18, 0.18, 0.02);
                    }
                }
                int flameParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(8));
                if (flameParticles > 0) {
                    serverLevel.sendParticles(ParticleTypes.FLAME, clashPoint.x, clashPoint.y, clashPoint.z,
                            flameParticles, 0.14, 0.14, 0.14, 0.01);
                }
            } else {
                int cloudParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(12));
                if (cloudParticles > 0) {
                    serverLevel.sendParticles(ParticleTypes.CLOUD, clashPoint.x, clashPoint.y, clashPoint.z,
                            cloudParticles, 0.16, 0.16, 0.16, 0.03);
                }
                if (config.secondaryServerParticles()) {
                    int smokeParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(10));
                    if (smokeParticles > 0) {
                        serverLevel.sendParticles(ParticleTypes.SMOKE, clashPoint.x, clashPoint.y, clashPoint.z,
                                smokeParticles, 0.18, 0.18, 0.18, 0.015);
                    }
                    int splashParticles = config.scaleServerParticles(TechniqueVfxBudget.scaleParticles(10));
                    if (splashParticles > 0) {
                        serverLevel.sendParticles(ParticleTypes.SPLASH, clashPoint.x, clashPoint.y, clashPoint.z,
                                splashParticles, 0.14, 0.14, 0.14, 0.02);
                    }
                }
            }
        }

        if (!survived) {
            extinguishedByClash = true;
            this.discard();
        }
    }

    private float getStrengthScale() {
        return Math.max(0.15f, techniqueHealth / Math.max(0.01f, baseTechniqueHealth));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "rotation_controller", 0,
                state -> state.setAndContinue(ROTATION_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
