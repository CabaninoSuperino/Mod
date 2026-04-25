package com.example.items.shuriken;

import com.example.items.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.sounds.SoundEvents;

public class ShurikenProjectile extends AbstractArrow {

    public ShurikenProjectile(Level level, LivingEntity shooter) {
        super(ModEntities.SHURIKEN, shooter, level);
    }

    public ShurikenProjectile(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(com.example.items.ModItems.SHURIKEN);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        result.getEntity().hurt(
                damageSources().thrown(this, getOwner()), 2.0f
        );
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.4F);
        this.discard();
    }

}