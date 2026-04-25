package com.example.items.kunai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import com.example.items.ModEntities;
import com.example.items.ModItems;

public class ExplosiveKunaiProjectile extends AbstractArrow {

    private int fuseTimer = -1; // -1 = не активирован

    public ExplosiveKunaiProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.EXPLOSIVE_KUNAI, shooter, level);
    }

    public ExplosiveKunaiProjectile(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();

        // Если фитиль активирован — отсчитываем
        if (fuseTimer > 0) {
            fuseTimer--;
            if (fuseTimer == 0) {
                explode();
            }
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.EXPLOSIVE_KUNAI);
    }

    private void explode() {
        Level level = this.level();
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();

        if (!level.isClientSide) {
            // Взрыв как у TNT но слабее — разрушает блоки
            level.explode(this, x, y, z, 1.7f, Level.ExplosionInteraction.TNT);

            // Активируем TNT блоки в радиусе 3 блоков
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -3; dy <= 3; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        BlockPos pos = BlockPos.containing(x + dx, y + dy, z + dz);
                        if (level.getBlockState(pos).is(Blocks.TNT)) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                            PrimedTnt tnt = new PrimedTnt(level, pos.getX() + 0.5,
                                    pos.getY(), pos.getZ() + 0.5,
                                    this.getOwner() instanceof LivingEntity le ? le : null);
                            level.addFreshEntity(tnt);
                        }
                    }
                }
            }
        }

        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        result.getEntity().hurt(
                damageSources().explosion(this, this.getOwner()), 6.0f
        );
        // Останавливаемся
        this.setDeltaMovement(0, 0, 0);
        this.setNoGravity(true);
        fuseTimer = 1; // 2 тика задержки перед взрывом
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        // При попадании в блок — ждём 2 секунды (40 тиков)
        super.onHitBlock(result);
        fuseTimer = 35;
    }
}