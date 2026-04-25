package com.example.items.shuriken;

import com.example.stats.ChakraActionHelper;
import com.example.stats.NinjaCombatLogic;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ShurikenItem extends Item {

    public ShurikenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            float speed = 1.5f;
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                if (!ChakraActionHelper.spendForAction(serverPlayer, 2.0f, 0.25f)) {
                    return InteractionResultHolder.fail(stack);
                }

                NinjaStats stats = ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
                speed += NinjaCombatLogic.getThrowSpeedBonus(stats.getEffectiveStrength(), serverPlayer);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.8f, 1.4f);

            ShurikenProjectile projectile = new ShurikenProjectile(level, player);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(),
                    0.0f, speed, 1.0f);
            level.addFreshEntity(projectile);

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.consume(stack);
    }
}
