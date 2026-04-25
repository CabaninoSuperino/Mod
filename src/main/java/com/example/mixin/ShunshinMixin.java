package com.example.mixin;

import com.example.items.ModEntities;
import com.example.network.StatsSyncPacket;
import com.example.server.ServerOptimizationConfig;
import com.example.server.ServerTechniqueGuards;
import com.example.stats.ChakraActionHelper;
import com.example.technique.clone.IllusionCloneEntity;
import com.example.technique.shunshin.ShunshinAttachment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerPlayer.class)
public class ShunshinMixin implements ShunshinAttachment {

    @Unique
    private UUID jitsufight$shunshinCloneUuid;

    @Unique
    private int jitsufight$shunshinActiveTicks;

    @Unique
    private int jitsufight$shunshinChargeTicks;

    @Unique
    private int jitsufight$shunshinDashRemainingTicks;

    @Unique
    private Vec3 jitsufight$shunshinDashVelocity = Vec3.ZERO;

    @Unique
    private static final int JITSUFIGHT$MAX_SHUNSHIN_CHARGE_TICKS = 60;

    @Unique
    private int jitsufight$shunshinCooldownTicks;

    @Override
    public void jitsufight$activateShunshin(UUID cloneUuid, int activeTicks) {
        this.jitsufight$shunshinCloneUuid = cloneUuid;
        this.jitsufight$shunshinActiveTicks = Math.max(1, activeTicks);
        this.jitsufight$shunshinChargeTicks = 0;
        this.jitsufight$shunshinDashRemainingTicks = 0;
        this.jitsufight$shunshinDashVelocity = Vec3.ZERO;
    }

    @Override
    public boolean jitsufight$isShunshinActive() {
        return jitsufight$shunshinActiveTicks > 0 || jitsufight$shunshinDashRemainingTicks > 0;
    }

    @Override
    public boolean jitsufight$isShunshinOnCooldown() {
        return jitsufight$shunshinCooldownTicks > 0;
    }

    @Override
    public void jitsufight$triggerShunshinDash() {
        if (jitsufight$shunshinActiveTicks <= 0 || jitsufight$shunshinDashRemainingTicks > 0 || jitsufight$shunshinCooldownTicks > 0) {
            return;
        }

        ServerPlayer player = (ServerPlayer) (Object) this;
        Vec3 origin = player.position();
        if (jitsufight$shunshinCloneUuid == null && ServerTechniqueGuards.canSpawnClone(player)) {
            IllusionCloneEntity clone = new IllusionCloneEntity(ModEntities.ILLUSION_CLONE, player.level());
            clone.setOwnerUuid(player.getUUID());
            clone.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
            clone.setYRot(player.getYRot());
            clone.setYBodyRot(player.getYRot());
            clone.setYHeadRot(player.getYRot());
            clone.setXRot(player.getXRot());
            player.level().addFreshEntity(clone);
            jitsufight$shunshinCloneUuid = clone.getUUID();
        }

        Vec3 look = player.getLookAngle().normalize();
        if (look.lengthSqr() < 1.0E-4) {
            return;
        }

        double chargeRatio = Math.min(1.0, jitsufight$shunshinChargeTicks / (double) JITSUFIGHT$MAX_SHUNSHIN_CHARGE_TICKS);
        float extraChakraCost = 1.0f + (float) chargeRatio * 6.0f;
        if (!ChakraActionHelper.spendForAction(player, extraChakraCost, 0.35f)) {
            jitsufight$clearShunshin();
            return;
        }
        StatsSyncPacket.sendToClient(player);

        double scaledCharge = Math.pow(chargeRatio, 2.4);
        double dashDistance = 2.0 + scaledCharge * 8.0;
        int dashTicks = 4;

        Vec3 clampedLook = new Vec3(look.x, Math.max(-0.22, Math.min(0.22, look.y)), look.z);
        if (clampedLook.lengthSqr() < 1.0E-4) {
            clampedLook = new Vec3(look.x, 0.0, look.z);
        }
        clampedLook = clampedLook.normalize();

        Vec3 start = player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
        Vec3 desiredEnd = start.add(clampedLook.scale(dashDistance));
        BlockHitResult hit = player.level().clip(new ClipContext(
                start,
                desiredEnd,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player
        ));

        Vec3 target = desiredEnd;
        if (hit.getType() == HitResult.Type.BLOCK) {
            target = hit.getLocation().subtract(clampedLook.scale(0.75));
        }

        Vec3 delta = target.subtract(player.position());
        double verticalDelta = Math.max(-1.5, Math.min(1.5, delta.y));
        delta = new Vec3(delta.x, verticalDelta, delta.z);
        if (delta.lengthSqr() < 0.04) {
            jitsufight$clearShunshin();
            return;
        }

        jitsufight$shunshinDashRemainingTicks = dashTicks;
        jitsufight$shunshinDashVelocity = delta.scale(1.0 / dashTicks);
        jitsufight$shunshinActiveTicks = 0;
        ServerOptimizationConfig config = ServerOptimizationConfig.get();
        int cloudParticles = config.scaleServerParticles(14);
        if (cloudParticles > 0) {
            player.serverLevel().sendParticles(ParticleTypes.CLOUD, origin.x, origin.y + 1.0, origin.z, cloudParticles, 0.35, 0.25, 0.35, 0.02);
        }
        if (config.secondaryServerParticles()) {
            int smokeParticles = config.scaleServerParticles(12);
            if (smokeParticles > 0) {
                player.serverLevel().sendParticles(ParticleTypes.LARGE_SMOKE, origin.x, origin.y + 1.0, origin.z, smokeParticles, 0.3, 0.2, 0.3, 0.01);
            }
        }
    }

    @Override
    public void jitsufight$clearShunshin() {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (jitsufight$shunshinCloneUuid != null) {
            for (IllusionCloneEntity clone : player.serverLevel().getEntitiesOfClass(
                    IllusionCloneEntity.class,
                    player.getBoundingBox().inflate(32.0),
                    entity -> jitsufight$shunshinCloneUuid.equals(entity.getUUID())
            )) {
                clone.discard();
            }
        }
        player.setNoGravity(false);
        jitsufight$shunshinCloneUuid = null;
        jitsufight$shunshinActiveTicks = 0;
        jitsufight$shunshinChargeTicks = 0;
        jitsufight$shunshinDashRemainingTicks = 0;
        jitsufight$shunshinDashVelocity = Vec3.ZERO;
    }

    @Unique
    private void jitsufight$applyRecovery(ServerPlayer player) {
        jitsufight$shunshinCooldownTicks = 50;
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 28, 1, false, false, true));
        Vec3 pos = player.position();
        int cloudParticles = ServerOptimizationConfig.get().scaleServerParticles(8);
        if (cloudParticles > 0) {
            player.serverLevel().sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 1.0, pos.z, cloudParticles, 0.25, 0.15, 0.25, 0.01);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickShunshin(CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!player.isAlive()) {
            jitsufight$clearShunshin();
            return;
        }

        if (jitsufight$shunshinCooldownTicks > 0) {
            jitsufight$shunshinCooldownTicks--;
        }

        if (jitsufight$shunshinDashRemainingTicks > 0) {
            Vec3 velocity = jitsufight$shunshinDashVelocity;
            player.setNoGravity(true);
            player.setDeltaMovement(velocity);
            player.move(MoverType.SELF, velocity);
            player.hurtMarked = true;
            player.hasImpulse = true;
            player.fallDistance = 0.0f;
            jitsufight$shunshinDashRemainingTicks--;
            if (jitsufight$shunshinDashRemainingTicks <= 0) {
                jitsufight$applyRecovery(player);
                jitsufight$clearShunshin();
            }
            return;
        }

        player.setNoGravity(false);
        if (jitsufight$shunshinActiveTicks <= 0) {
            return;
        }

        jitsufight$shunshinActiveTicks--;
        if (player.isCrouching()) {
            jitsufight$shunshinChargeTicks = Math.min(JITSUFIGHT$MAX_SHUNSHIN_CHARGE_TICKS, jitsufight$shunshinChargeTicks + 1);
        }

        if (jitsufight$shunshinActiveTicks <= 0) {
            jitsufight$clearShunshin();
        }
    }
}
