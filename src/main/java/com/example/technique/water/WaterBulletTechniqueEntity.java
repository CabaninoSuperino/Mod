package com.example.technique.water;

import com.example.items.ModEntities;
import com.example.server.ServerOptimizationConfig;
import com.example.server.ServerTechniqueGuards;
import com.example.technique.TechniqueClashEntity;
import com.example.technique.TechniqueClashProfile;
import com.example.technique.TechniqueClashResolver;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueLogic;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class WaterBulletTechniqueEntity extends AbstractHurtingProjectile implements TechniqueClashEntity {

    private float impactDamage = 5.0f;
    private int lifeTicks = 50;
    private float baseTechniqueHealth = 12.0f;
    private float techniqueHealth = 12.0f;

    public WaterBulletTechniqueEntity(EntityType<? extends WaterBulletTechniqueEntity> type, Level level) {
        super(type, level);
    }

    public WaterBulletTechniqueEntity(Level level, LivingEntity owner, float impactDamage, float techniqueHealth) {
        super(ModEntities.WATER_BULLET_TECHNIQUE, owner, 0.0, 0.0, 0.0, level);
        this.impactDamage = impactDamage;
        this.baseTechniqueHealth = Math.max(0.01f, techniqueHealth);
        this.techniqueHealth = techniqueHealth;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide
                && ServerTechniqueGuards.shouldCheckTechniqueClash(this)
                && TechniqueClashResolver.resolveNearby(this.level(), this, 0.3)) {
            return;
        }

        if (this.level().isClientSide) {
            this.level().addParticle(ParticleTypes.SPLASH, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }

        if (--lifeTicks <= 0) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (result.getEntity() == this.getOwner()) {
            return;
        }

        float strengthScale = getStrengthScale();
        float elementalMultiplier = TechniqueLogic.getTargetElementMultiplier(TechniqueElement.WATER, result.getEntity());
        result.getEntity().hurt(this.damageSources().indirectMagic(this, this.getOwner()), impactDamage * strengthScale * elementalMultiplier);
        if (result.getEntity() instanceof LivingEntity livingEntity) {
            livingEntity.clearFire();
        }
        burst(result.getLocation().x, result.getLocation().y, result.getLocation().z);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.ENTITY) {
            onHitEntity((EntityHitResult) result);
        } else if (result.getType() == HitResult.Type.BLOCK) {
            onHitBlock((BlockHitResult) result);
        } else {
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        burst(result.getLocation().x, result.getLocation().y, result.getLocation().z);
    }

    private void burst(double x, double y, double z) {
        if (this.level() instanceof ServerLevel serverLevel) {
            ServerOptimizationConfig config = ServerOptimizationConfig.get();
            int splashParticles = config.scaleServerParticles(14);
            if (splashParticles > 0) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, splashParticles, 0.18, 0.18, 0.18, 0.06);
            }
            if (config.secondaryServerParticles()) {
                int bubbleParticles = config.scaleServerParticles(8);
                if (bubbleParticles > 0) {
                    serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y, z, bubbleParticles, 0.12, 0.12, 0.12, 0.02);
                }
            }
        }
        this.discard();
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected net.minecraft.core.particles.ParticleOptions getTrailParticle() {
        return ParticleTypes.SPLASH;
    }

    @Override
    protected float getInertia() {
        return 0.96f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("ImpactDamage", impactDamage);
        tag.putInt("LifeTicks", lifeTicks);
        tag.putFloat("BaseTechniqueHealth", baseTechniqueHealth);
        tag.putFloat("TechniqueHealth", techniqueHealth);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        impactDamage = tag.getFloat("ImpactDamage");
        lifeTicks = tag.getInt("LifeTicks");
        baseTechniqueHealth = tag.getFloat("BaseTechniqueHealth");
        techniqueHealth = tag.getFloat("TechniqueHealth");
    }

    @Override
    public TechniqueElement jitsufight$getTechniqueElement() {
        return TechniqueElement.WATER;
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
        return TechniqueClashProfile.PROJECTILE;
    }

    @Override
    public void jitsufight$onTechniqueClash(net.minecraft.world.phys.Vec3 clashPoint, boolean survived) {
        if (!survived) {
            burst(clashPoint.x, clashPoint.y, clashPoint.z);
        } else if (this.level() instanceof ServerLevel serverLevel) {
            int splashParticles = ServerOptimizationConfig.get().scaleServerParticles(8);
            if (splashParticles > 0) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, clashPoint.x, clashPoint.y, clashPoint.z, splashParticles, 0.12, 0.12, 0.12, 0.04);
            }
        }
    }

    private float getStrengthScale() {
        return Math.max(0.15f, techniqueHealth / Math.max(0.01f, baseTechniqueHealth));
    }
}
