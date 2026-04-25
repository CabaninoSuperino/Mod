package com.example.items.kunai;

import com.example.stats.ChakraActionHelper;
import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class KunaiItem extends Item {

    private InteractionHand lastHand = InteractionHand.MAIN_HAND;

    public KunaiItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        lastHand = hand;
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }

        int chargeTime = getUseDuration(stack) - timeLeft;
        if (chargeTime < 5) {
            return;
        }

        float charge = Math.min(1.0f, chargeTime / 20.0f);
        float speed = 1.2f * charge;

        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            if (!ChakraActionHelper.spendForAction(serverPlayer, 5.0f, 0.35f)) {
                return;
            }

            NinjaStats stats = ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
            speed += NinjaCombatLogic.getThrowSpeedBonus(stats.getEffectiveStrength(), serverPlayer);
        }

        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0f, 1.0f);

            KunaiProjectile projectile = new KunaiProjectile(level, player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                    0.0f, speed, 1.0f);
            level.addFreshEntity(projectile);

            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(lastHand));
                if (stack.getDamageValue() >= stack.getMaxDamage()) {
                    stack.shrink(1);
                }
            }
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.hurt(target.damageSources().mobAttack(attacker), 4.0f);
        return true;
    }
}
