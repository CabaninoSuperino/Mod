package com.example.technique.rasengan;

import com.example.items.ModItems;
import com.example.items.tool.DrillToolHelper;
import com.example.network.StatsSyncPacket;
import com.example.stats.ChakraActionHelper;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.SealSequence;
import com.example.technique.TechniqueCastFamily;
import com.example.technique.TechniqueCategory;
import com.example.technique.TechniqueContext;
import com.example.technique.TechniqueDefinition;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueInputMode;
import com.example.technique.TechniqueLogic;
import com.example.technique.TechniqueRuntimeType;
import com.example.technique.TechniqueUseType;
import com.example.technique.TechniqueWorkflowType;
import com.example.technique.runtime.TemporaryItemTechniqueBehavior;
import com.example.technique.runtime.TemporaryItemTechniqueBehaviors;
import com.example.technique.weapon.TechniqueHeldItemAttachment;
import com.example.technique.weapon.TechniqueHeldItemController;
import com.example.technique.weapon.TechniqueHeldItemState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;

public final class RasenganTechnique {
    public static final int HOLD_REFRESH_TICKS = 12;
    private static final int UPKEEP_INTERVAL_TICKS = 5;
    private static final int BLOCK_BREAKER_ID_OFFSET = 1_000_000;

    public static final TechniqueDefinition DEFINITION = new TechniqueDefinition(
            "rasengan",
            "Rasengan",
            "A",
            TechniqueCategory.NINJUTSU,
            TechniqueCastFamily.SEAL_SEQUENCE,
            TechniqueInputMode.HOLD_TO_CHANNEL,
            TechniqueRuntimeType.TEMPORARY_ITEM,
            TechniqueWorkflowType.CHANNEL,
            TechniqueUseType.HOLD_TO_MAINTAIN,
            TechniqueElement.CHAKRA,
            null,
            null,
            16.0f,
            0.0f,
            6,
            6,
            0.5f,
            0.05f,
            0.55f,
            SealSequence.of(1, 4, 3, 5),
            "prepare",
            RasenganTechnique::execute
    );

    private RasenganTechnique() {
    }

    private static void execute(ServerPlayer player, TechniqueContext context) {
        // Rasengan is driven through explicit hold/strike actions, not normal cast release.
    }

    public static void startHolding(ServerPlayer player) {
        if (isActive(player)) {
            maintainHolding(player);
            return;
        }

        if (!ChakraActionHelper.spendForAction(player, DEFINITION.baseCost(), 0.5f)) {
            return;
        }

        TemporaryItemTechniqueBehavior behavior = TemporaryItemTechniqueBehaviors.get(DEFINITION);
        if (behavior != null) {
            behavior.grantTemporaryItem(player, DEFINITION);
        }
        StatsSyncPacket.sendIfDirty(player, 1);
    }

    public static void maintainHolding(ServerPlayer player) {
        if (isActive(player)) {
            TechniqueHeldItemController.refresh(player, "rasengan", HOLD_REFRESH_TICKS);
        }
    }

    public static void stopHolding(ServerPlayer player) {
        if (isActive(player)) {
            TechniqueHeldItemState state = ((TechniqueHeldItemAttachment) player).jitsufight$getHeldTechniqueState();
            clearBlockBreaking(player.serverLevel(), player, state);
            TechniqueHeldItemController.stop(player);
            StatsSyncPacket.sendIfDirty(player, 1);
        }
    }

    public static float getUpkeepCost(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        int control = Math.max(1, stats.getEffectiveControl());
        return Math.max(0.45f, 0.9f - Math.max(0, control - 1) * 0.04f);
    }

    public static boolean isActive(ServerPlayer player) {
        return TechniqueHeldItemController.isActive(player, "rasengan");
    }

    public static void tickActive(ServerPlayer player, TechniqueHeldItemState state) {
        state.decrementPrimaryActionCooldown();
        state.decrementContactActionCooldown();

        if (state.decrementHoldTicks() <= 0) {
            stopHolding(player);
            return;
        }

        if (state.incrementUpkeepTicks() >= UPKEEP_INTERVAL_TICKS) {
            state.resetUpkeepTicks();
            NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
            float upkeepCost = getUpkeepCost(player);
            if (!stats.useChakra(upkeepCost)) {
                stopHolding(player);
                return;
            }
            StatsSyncPacket.sendIfDirty(player, 2);
        }
    }

    public static void performStrike(ServerPlayer owner) {
        if (!isActive(owner)) {
            return;
        }

        TechniqueHeldItemState state = ((TechniqueHeldItemAttachment) owner).jitsufight$getHeldTechniqueState();
        Vec3 look = owner.getLookAngle().normalize();
        TechniqueHeldItemController.refresh(owner, "rasengan", HOLD_REFRESH_TICKS);

        Vec3 handPos = getHandPosition(owner);
        if (drillBlock(owner, state, handPos, look)) {
            return;
        }

        Vec3 strikeEnd = handPos.add(look.scale(1.15));
        AABB hitBox = new AABB(handPos, strikeEnd).inflate(0.26, 0.26, 0.26);
        LivingEntity hitTarget = null;
        double bestDistance = Double.MAX_VALUE;

        for (LivingEntity target : owner.serverLevel().getEntitiesOfClass(LivingEntity.class, hitBox,
                entity -> entity.isAlive() && entity != owner)) {
            double distance = owner.distanceToSqr(target);
            if (distance < bestDistance) {
                bestDistance = distance;
                hitTarget = target;
            }
        }

        if (hitTarget != null) {
            if (state.contactActionCooldownTicks() > 0) {
                return;
            }
            state.setContactActionCooldownTicks(4);
            state.setPrimaryActionCooldownTicks(getAttackCooldownTicks(owner));
            float elementalMultiplier = TechniqueLogic.getTargetElementMultiplier(TechniqueElement.CHAKRA, hitTarget);
            hitTarget.hurt(owner.damageSources().mobAttack(owner), getStrikeDamage(owner) * elementalMultiplier);
            hitTarget.push(look.x * 0.42, 0.08, look.z * 0.42);
            hitTarget.hurtMarked = true;
        }
    }

    private static boolean drillBlock(ServerPlayer owner, TechniqueHeldItemState state, Vec3 start, Vec3 look) {
        ServerLevel level = owner.serverLevel();
        Vec3 end = start.add(look.scale(1.30));
        BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, owner));
        if (hit.getType() != HitResult.Type.BLOCK) {
            clearBlockBreaking(level, owner, state);
            return false;
        }

        BlockPos pos = hit.getBlockPos();
        if (!pos.equals(state.breakingBlockPos())) {
            clearBlockBreaking(level, owner, state);
            state.beginBreakingBlock(pos.immutable());
        }

        var blockState = level.getBlockState(pos);
        float progress = DrillToolHelper.getVanillaLikeDestroyProgress(blockState, level, pos, getToolTierMultiplier(owner));
        if (progress <= 0.0f) {
            clearBlockBreaking(level, owner, state);
            return false;
        }

        float totalProgress = state.addBreakingBlockProgress(progress);
        int stage = Math.min(9, Math.max(0, (int) (totalProgress * 10.0f) - 1));
        if (stage != state.breakingBlockStage()) {
            state.setBreakingBlockStage(stage);
            level.destroyBlockProgress(getBlockBreakerId(owner), pos, stage);
        }

        if (totalProgress < 1.0f) {
            return true;
        }

        clearBlockBreaking(level, owner, state);
        return DrillToolHelper.breakBlockWithDrops(level, owner, pos);
    }

    private static void clearBlockBreaking(ServerLevel level, ServerPlayer owner, TechniqueHeldItemState state) {
        if (state.breakingBlockPos() != null) {
            level.destroyBlockProgress(getBlockBreakerId(owner), state.breakingBlockPos(), -1);
            state.clearBreakingBlock();
        }
    }

    private static int getBlockBreakerId(ServerPlayer owner) {
        return BLOCK_BREAKER_ID_OFFSET + owner.getId();
    }

    private static int getAttackCooldownTicks(ServerPlayer player) {
        float finalPower = getTechniquePower(player);
        if (finalPower >= 24.0f) {
            return 5;
        }
        if (finalPower >= 20.0f) {
            return 6;
        }
        if (finalPower >= 16.0f) {
            return 7;
        }
        return 8;
    }

    private static float getStrikeDamage(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        float finalPower = getTechniquePower(player);
        return TechniqueLogic.getContactDamage(finalPower, stats.getEffectiveStrength(), 2.4f, 0.16f, 0.16f);
    }

    private static float getToolTierMultiplier(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        float finalPower = getTechniquePower(player);
        return 0.52f
                + TechniqueLogic.getTechniquePowerRatio(DEFINITION, finalPower) * 0.24f
                + Math.max(0, stats.getChakraControl() - 1) * 0.015f;
    }

    private static float getTechniquePower(ServerPlayer player) {
        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        return TechniqueLogic.getFinalTechniquePower(DEFINITION, stats);
    }

    private static Vec3 getHandPosition(ServerPlayer owner) {
        Vec3 look = owner.getLookAngle().normalize();
        Vec3 side = new Vec3(-look.z, 0.0, look.x);
        if (side.lengthSqr() > 1.0E-4) {
            side = side.normalize();
        }

        return owner.getEyePosition()
                .add(look.scale(0.38))
                .add(side.scale(0.12))
                .add(0.0, -0.22, 0.0);
    }
}
