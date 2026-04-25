package com.example.items.kunai;

import com.example.items.ModEntities;
import com.example.items.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;

public class KunaiProjectile extends AbstractArrow {

    public KunaiProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.KUNAI, shooter, level);
    }

    public KunaiProjectile(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.KUNAI);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        target.hurt(this.damageSources().thrown(this, this.getOwner()), 6.0f);

        if (!this.level().isClientSide) {
            this.setDeltaMovement(0, -0.1, 0);
            this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.2F);
            this.setPierceLevel((byte)0);
            this.setCritArrow(false);
        }
    }

    @Override
    public net.minecraft.sounds.SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }
}