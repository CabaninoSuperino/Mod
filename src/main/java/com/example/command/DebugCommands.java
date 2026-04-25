package com.example.command;

import com.example.network.StatsSyncPacket;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.TechniqueElement;
import com.example.technique.TechniqueLogic;
import com.example.technique.fire.FireballTechnique;
import com.example.technique.fire.FireballTechniqueEntity;
import com.example.technique.water.WaterBulletTechnique;
import com.example.technique.water.WaterBulletTechniqueEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class DebugCommands {

    private DebugCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        dispatcher.register(
                Commands.literal("jftest")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("clash")
                                .executes(ctx -> spawnScaledFireWaterClash(ctx.getSource()))
                                .then(Commands.literal("firestrong")
                                        .executes(ctx -> spawnFireWaterClash(ctx.getSource(), 30.0f, 12.0f)))
                                .then(Commands.literal("waterstrong")
                                        .executes(ctx -> spawnFireWaterClash(ctx.getSource(), 18.0f, 24.0f))))
                        .then(Commands.literal("shoot")
                                .then(Commands.literal("water")
                                        .then(Commands.argument("health", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.1f))
                                                .executes(ctx -> shootWaterAtSelf(
                                                        ctx.getSource(),
                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(ctx, "health")))))
                                .then(Commands.literal("fire")
                                        .then(Commands.argument("health", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0.1f))
                                                .executes(ctx -> shootFireAtSelf(
                                                        ctx.getSource(),
                                                        com.mojang.brigadier.arguments.FloatArgumentType.getFloat(ctx, "health"))))))
                        .then(Commands.literal("resetcatalog")
                                .executes(ctx -> resetTechniqueCatalog(ctx.getSource())))
                        .then(Commands.literal("lifeforce")
                                .then(Commands.argument("value", IntegerArgumentType.integer(1))
                                        .executes(ctx -> setLifeForce(
                                                ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "value")))))
                        .then(Commands.literal("unlockelement")
                                .then(Commands.argument("element", StringArgumentType.word())
                                        .executes(ctx -> unlockElement(
                                                ctx.getSource(),
                                                StringArgumentType.getString(ctx, "element")))))
                        .then(Commands.literal("clearelements")
                                .executes(ctx -> clearElements(ctx.getSource())))
                        .then(Commands.literal("unlocktrait")
                                .then(Commands.argument("trait", StringArgumentType.word())
                                        .executes(ctx -> unlockTrait(
                                                ctx.getSource(),
                                                StringArgumentType.getString(ctx, "trait")))))
                        .then(Commands.literal("cleartraits")
                                .executes(ctx -> clearTraits(ctx.getSource())))
        );
    }

    private static int spawnFireWaterClash(CommandSourceStack source, float fireHealth, float waterHealth) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 side = new Vec3(-look.z, 0.0, look.x).normalize();
        if (side.lengthSqr() < 1.0E-4) {
            side = new Vec3(1.0, 0.0, 0.0);
        }

        Vec3 center = player.getEyePosition().add(look.scale(6.0));
        Vec3 firePos = center.add(side.scale(-1.6));
        Vec3 waterPos = center.add(side.scale(1.6));
        Vec3 target = center.add(look.scale(0.3));

        FireballTechniqueEntity fireball = new FireballTechniqueEntity(level, player, 0.0, 0.0, 0.0, 0.0f, 0, 0.9f, fireHealth);
        fireball.setPos(firePos.x, firePos.y, firePos.z);
        Vec3 fireDir = target.subtract(firePos).normalize();
        fireball.shoot(fireDir.x, fireDir.y, fireDir.z, 0.85f, 0.0f);
        level.addFreshEntity(fireball);

        WaterBulletTechniqueEntity waterBullet = new WaterBulletTechniqueEntity(level, player, 5.5f, waterHealth);
        waterBullet.setPos(waterPos.x, waterPos.y, waterPos.z);
        Vec3 waterDir = target.subtract(waterPos).normalize();
        waterBullet.shoot(waterDir.x, waterDir.y, waterDir.z, 1.0f, 0.0f);
        level.addFreshEntity(waterBullet);

        source.sendSuccess(() -> Component.literal(
                "Spawned clash test: fire=" + fireHealth + ", water=" + waterHealth
        ), false);
        return 1;
    }

    private static int spawnScaledFireWaterClash(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        float fireBasePower = TechniqueLogic.getFinalTechniquePower(FireballTechnique.DEFINITION, stats);
        float waterBasePower = TechniqueLogic.getFinalTechniquePower(WaterBulletTechnique.DEFINITION, stats);
        float fireHealth = fireBasePower;
        float waterHealth = waterBasePower * 0.9f;

        int result = spawnFireWaterClash(source, fireHealth, waterHealth);
        if (result == 0) {
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
                "Scaled clash from current stats: firePower=" + round1(fireBasePower)
                        + ", fireHealth=" + round1(fireHealth)
                        + ", waterPower=" + round1(waterBasePower)
                        + ", waterHealth=" + round1(waterHealth)
        ), false);
        return 1;
    }

    private static int shootWaterAtSelf(CommandSourceStack source, float waterHealth) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        Vec3 spawnPos = player.getEyePosition().add(0.0, 0.0, 6.0);
        Vec3 target = player.getEyePosition();
        Vec3 dir = target.subtract(spawnPos).normalize();

        WaterBulletTechniqueEntity waterBullet = new WaterBulletTechniqueEntity(com.example.items.ModEntities.WATER_BULLET_TECHNIQUE, level);
        waterBullet.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        waterBullet.setNoGravity(true);
        waterBullet.setOwner((Entity) null);
        setWaterBulletDebugStats(waterBullet, 5.5f, waterHealth);
        waterBullet.shoot(dir.x, dir.y, dir.z, 1.05f, 0.0f);
        level.addFreshEntity(waterBullet);

        source.sendSuccess(() -> Component.literal("Shot water bullet at self with health=" + waterHealth), false);
        return 1;
    }

    private static int shootFireAtSelf(CommandSourceStack source, float fireHealth) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        Vec3 spawnPos = player.getEyePosition().add(0.0, 0.0, 6.0);
        Vec3 target = player.getEyePosition();
        Vec3 dir = target.subtract(spawnPos).normalize();

        FireballTechniqueEntity fireball = new FireballTechniqueEntity(com.example.items.ModEntities.FIREBALL_TECHNIQUE, level);
        fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        fireball.setNoGravity(true);
        fireball.setOwner((Entity) null);
        setFireballDebugStats(fireball, 4.5f, 50, 0.7f, fireHealth);
        fireball.shoot(dir.x, dir.y, dir.z, 0.8f, 0.0f);
        level.addFreshEntity(fireball);

        source.sendSuccess(() -> Component.literal("Shot fireball at self with health=" + fireHealth), false);
        return 1;
    }

    private static void setWaterBulletDebugStats(WaterBulletTechniqueEntity waterBullet, float damage, float health) {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putFloat("ImpactDamage", damage);
        tag.putInt("LifeTicks", 50);
        tag.putFloat("BaseTechniqueHealth", health);
        tag.putFloat("TechniqueHealth", health);
        waterBullet.readAdditionalSaveData(tag);
    }

    private static void setFireballDebugStats(FireballTechniqueEntity fireball, float damage, int burnTicks, float visualScale, float health) {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putFloat("ImpactDamage", damage);
        tag.putInt("BurnTicks", burnTicks);
        tag.putInt("LifeTicks", 60 + Math.round(visualScale * 30.0f));
        tag.putFloat("BaseTechniqueHealth", health);
        tag.putFloat("TechniqueHealth", health);
        tag.putFloat("VisualScale", visualScale);
        tag.putBoolean("ChargingVisual", false);
        tag.putBoolean("ExtinguishedByClash", false);
        fireball.readAdditionalSaveData(tag);
    }

    private static float round1(float value) {
        return Math.round(value * 10.0f) / 10.0f;
    }

    private static int resetTechniqueCatalog(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.clearTechniqueCatalog();
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Technique catalog reset for " + player.getName().getString()), false);
        return 1;
    }

    private static int setLifeForce(CommandSourceStack source, int value) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.setLifeForce(value);
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Life Force set to " + stats.getLifeForce()), false);
        return 1;
    }

    private static int unlockElement(CommandSourceStack source, String rawElement) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        TechniqueElement element;
        try {
            element = TechniqueElement.valueOf(rawElement.toUpperCase());
        } catch (IllegalArgumentException ex) {
            source.sendFailure(Component.literal("Unknown element: " + rawElement));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.unlockElement(element);
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Unlocked element: " + element.name()), false);
        return 1;
    }

    private static int clearElements(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.clearUnlockedElements();
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Unlocked elements cleared"), false);
        return 1;
    }

    private static int unlockTrait(CommandSourceStack source, String traitId) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.unlockTrait(traitId.toUpperCase());
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Unlocked trait: " + traitId.toUpperCase()), false);
        return 1;
    }

    private static int clearTraits(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Only players can run this command."));
            return 0;
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        stats.clearUnlockedTraits();
        StatsSyncPacket.sendToClient(player);
        source.sendSuccess(() -> Component.literal("Unlocked traits cleared"), false);
        return 1;
    }
}
