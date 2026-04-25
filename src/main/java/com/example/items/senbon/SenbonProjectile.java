package com.example.items.senbon;

import com.example.items.ModEntities;
import com.example.items.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.sounds.SoundEvents;

public class SenbonProjectile extends AbstractArrow {

    private SenbonType type = SenbonType.NORMAL;

    public SenbonProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.SENBON, shooter, level);
    }

    public SenbonProjectile(Level level, LivingEntity shooter, SenbonType type) {
        super(ModEntities.SENBON, shooter, level);
        this.type = type;
    }

    public SenbonProjectile(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.SENBON);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(result.getEntity() instanceof LivingEntity target)) {
            this.discard();
            return;
        }

        target.hurt(damageSources().thrown(this, getOwner()), 1.0f);

        switch (type) {
            case POISON -> target.addEffect(
                    new MobEffectInstance(MobEffects.POISON, 100, 0));
            case SLOWNESS -> target.addEffect(
                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            case WEAKNESS -> target.addEffect(
                    new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            default -> {}
        }

        this.playSound(SoundEvents.ARROW_HIT, 0.5F, 1.8F);
        this.discard();
    }

    public enum SenbonType {
        NORMAL, POISON, SLOWNESS, WEAKNESS
    }
}