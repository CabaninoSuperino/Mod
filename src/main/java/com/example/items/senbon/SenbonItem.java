package com.example.items.senbon;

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

public class SenbonItem extends Item {

    private final SenbonProjectile.SenbonType type;

    public SenbonItem(Properties properties, SenbonProjectile.SenbonType type) {
        super(properties);
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            float speed = 2.0f;
            if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                if (!ChakraActionHelper.spendForAction(serverPlayer, 2.5f, 0.25f)) {
                    return InteractionResultHolder.fail(stack);
                }

                NinjaStats stats = ((NinjaStatsAttachment) serverPlayer).getNinjaStats();
                speed += NinjaCombatLogic.getThrowSpeedBonus(stats.getEffectiveStrength(), serverPlayer);
            }

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.5f, 1.8f);

            SenbonProjectile projectile = new SenbonProjectile(level, player, type);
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
