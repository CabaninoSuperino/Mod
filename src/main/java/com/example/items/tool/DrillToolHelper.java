package com.example.items.tool;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class DrillToolHelper {

    private static final ItemStack DIAMOND_PICKAXE = new ItemStack(Items.DIAMOND_PICKAXE);
    private static final ItemStack DIAMOND_AXE = new ItemStack(Items.DIAMOND_AXE);
    private static final ItemStack DIAMOND_SHOVEL = new ItemStack(Items.DIAMOND_SHOVEL);
    private static final ItemStack SHEARS = new ItemStack(Items.SHEARS);

    private DrillToolHelper() {
    }

    public static float getBestDestroySpeed(BlockState state) {
        float pickaxe = DIAMOND_PICKAXE.getDestroySpeed(state);
        float axe = DIAMOND_AXE.getDestroySpeed(state);
        float shovel = DIAMOND_SHOVEL.getDestroySpeed(state);
        float shears = SHEARS.getDestroySpeed(state);
        return Math.max(pickaxe, Math.max(axe, Math.max(shovel, shears)));
    }

    public static boolean breakBlockNoDrops(ServerLevel level, ServerPlayer player, BlockPos pos, float speedMultiplier) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }

        float destroySpeed = getBestDestroySpeed(state) * Math.max(0.1f, speedMultiplier);
        if (destroySpeed <= 1.0f) {
            return false;
        }

        boolean destroyed = level.destroyBlock(pos, false, player);
        if (destroyed) {
            level.levelEvent(2001, pos, Block.getId(state));
        }
        return destroyed;
    }

    public static float getVanillaLikeDestroyProgress(BlockState state, Level level, BlockPos pos, float speedMultiplier) {
        if (state.isAir()) {
            return 0.0f;
        }

        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0f) {
            return 0.0f;
        }

        float destroySpeed = getBestDestroySpeed(state) * Math.max(0.1f, speedMultiplier);
        return destroySpeed / Math.max(0.001f, hardness) / 30.0f;
    }

    public static boolean breakBlockWithDrops(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }

        boolean destroyed = level.destroyBlock(pos, true, player);
        if (destroyed) {
            level.levelEvent(2001, pos, Block.getId(state));
        }
        return destroyed;
    }
}
