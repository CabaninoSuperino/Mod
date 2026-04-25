package com.example.technique.earth;

import com.example.items.ModEntities;
import com.example.technique.TechniqueClashEntity;
import com.example.technique.TechniqueClashProfile;
import com.example.technique.TechniqueClashResolver;
import com.example.technique.TechniqueElement;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class EarthWallTechniqueEntity extends Entity implements TechniqueClashEntity {

    private static final int DEFAULT_LIFE_TICKS = 100;
    private static final float BLOCK_CLASH_POWER = 3.2f;
    private static final float BARRIER_DEFENSE = 1.35f;

    private final Set<BlockPos> placedBlocks = new LinkedHashSet<>();
    private UUID ownerUuid;
    private int lifeTicks = DEFAULT_LIFE_TICKS;
    private BlockState wallBlock = Blocks.PACKED_MUD.defaultBlockState();
    private float baseTechniqueHealth = 0.01f;
    private float techniqueHealth = 0.01f;

    public EarthWallTechniqueEntity(EntityType<? extends EarthWallTechniqueEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static void spawnFor(ServerLevel level, Player player, BlockState wallBlock, int lifeTicks, float techniquePower) {
        EarthWallTechniqueEntity controller = new EarthWallTechniqueEntity(ModEntities.EARTH_WALL_TECHNIQUE, level);
        controller.ownerUuid = player.getUUID();
        controller.wallBlock = wallBlock;
        controller.lifeTicks = Math.max(20, lifeTicks);
        controller.setPos(player.getX(), player.getY(), player.getZ());
        controller.buildWall(player);

        if (controller.placedBlocks.isEmpty()) {
            controller.discard();
            return;
        }

        controller.baseTechniqueHealth = Math.max(0.01f, techniquePower);
        controller.techniqueHealth = controller.baseTechniqueHealth;
        controller.updateControllerBounds();
        level.addFreshEntity(controller);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }

        if (techniqueHealth > 0.0f && TechniqueClashResolver.resolveNearby(this.level(), this, 0.35)) {
            return;
        }

        lifeTicks--;
        if (lifeTicks <= 0) {
            removeWall();
            discard();
        }
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        lifeTicks = tag.getInt("LifeTicks");
        ownerUuid = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        if (tag.contains("WallBlock")) {
            ResourceLocation id = new ResourceLocation(tag.getString("WallBlock"));
            wallBlock = BuiltInRegistries.BLOCK.getOptional(id)
                    .orElse(Blocks.PACKED_MUD)
                    .defaultBlockState();
        } else {
            wallBlock = Blocks.PACKED_MUD.defaultBlockState();
        }

        placedBlocks.clear();
        ListTag list = tag.getList("PlacedBlocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag blockTag = list.getCompound(i);
            placedBlocks.add(new BlockPos(
                    blockTag.getInt("X"),
                    blockTag.getInt("Y"),
                    blockTag.getInt("Z")
            ));
        }
        baseTechniqueHealth = tag.contains("BaseTechniqueHealth") ? tag.getFloat("BaseTechniqueHealth") : Math.max(0.01f, placedBlocks.size() * BLOCK_CLASH_POWER);
        techniqueHealth = tag.contains("TechniqueHealth") ? tag.getFloat("TechniqueHealth") : baseTechniqueHealth;
        updateControllerBounds();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("LifeTicks", lifeTicks);
        if (ownerUuid != null) {
            tag.putUUID("Owner", ownerUuid);
        }
        tag.putString("WallBlock", BuiltInRegistries.BLOCK.getKey(wallBlock.getBlock()).toString());
        tag.putFloat("BaseTechniqueHealth", baseTechniqueHealth);
        tag.putFloat("TechniqueHealth", techniqueHealth);

        ListTag list = new ListTag();
        for (BlockPos pos : placedBlocks) {
            CompoundTag blockTag = new CompoundTag();
            blockTag.putInt("X", pos.getX());
            blockTag.putInt("Y", pos.getY());
            blockTag.putInt("Z", pos.getZ());
            list.add(blockTag);
        }
        tag.put("PlacedBlocks", list);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && reason.shouldDestroy()) {
            removeWall();
        }
        super.remove(reason);
    }

    private void buildWall(Player player) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Vec3 look = player.getLookAngle();
        Vec3 horizontal = new Vec3(look.x, 0.0, look.z);
        if (horizontal.lengthSqr() < 1.0E-4) {
            horizontal = new Vec3(0.0, 0.0, 1.0);
        } else {
            horizontal = horizontal.normalize();
        }

        Vec3 side = new Vec3(-horizontal.z, 0.0, horizontal.x);
        BlockPos center = BlockPos.containing(player.getX() + horizontal.x * 2.0, player.getY(), player.getZ() + horizontal.z * 2.0);

        for (int width = -1; width <= 1; width++) {
            for (int height = 0; height < 3; height++) {
                BlockPos pos = center.offset(
                        (int) Math.round(side.x * width),
                        height,
                        (int) Math.round(side.z * width)
                );

                if (!canPlace(serverLevel, pos)) {
                    continue;
                }

                serverLevel.setBlock(pos, wallBlock, 3);
                placedBlocks.add(pos.immutable());
            }
        }

        updateControllerBounds();
    }

    private boolean canPlace(ServerLevel level, BlockPos pos) {
        BlockState existing = level.getBlockState(pos);
        return existing.isAir() || existing.canBeReplaced();
    }

    private void removeWall() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        for (BlockPos pos : placedBlocks) {
            if (serverLevel.getBlockState(pos).is(wallBlock.getBlock())) {
                serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        placedBlocks.clear();
        techniqueHealth = 0.0f;
    }

    private void updateControllerBounds() {
        if (placedBlocks.isEmpty()) {
            return;
        }

        AABB bounds = null;
        for (BlockPos pos : placedBlocks) {
            AABB blockBox = new AABB(pos);
            bounds = bounds == null ? blockBox : bounds.minmax(blockBox);
        }

        if (bounds == null) {
            return;
        }

        bounds = bounds.inflate(0.08);
        Vec3 center = bounds.getCenter();
        this.setPos(center.x, center.y, center.z);
        this.setBoundingBox(bounds);
    }

    @Override
    public TechniqueElement jitsufight$getTechniqueElement() {
        return TechniqueElement.EARTH;
    }

    @Override
    public float jitsufight$getTechniqueHealth() {
        return techniqueHealth;
    }

    @Override
    public void jitsufight$setTechniqueHealth(float health) {
        this.techniqueHealth = Math.max(0.0f, health);
    }

    @Override
    public Entity jitsufight$asEntity() {
        return this;
    }

    @Override
    public TechniqueClashProfile jitsufight$getClashProfile() {
        return TechniqueClashProfile.BARRIER;
    }

    @Override
    public float jitsufight$getClashDefenseModifier() {
        return BARRIER_DEFENSE;
    }

    @Override
    public void jitsufight$onTechniqueClash(Vec3 clashPoint, boolean survived) {
        if (this.level() instanceof ServerLevel serverLevel) {
            int dust = survived ? 8 : 14;
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, wallBlock),
                    clashPoint.x, clashPoint.y, clashPoint.z, dust, 0.2, 0.2, 0.2, 0.02);
            if (!survived) {
                serverLevel.sendParticles(ParticleTypes.CLOUD, clashPoint.x, clashPoint.y, clashPoint.z,
                        8, 0.18, 0.18, 0.18, 0.01);
            }
        }

        if (!survived || techniqueHealth <= 0.05f) {
            removeWall();
            discard();
        }
    }
}
