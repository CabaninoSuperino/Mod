package com.example.items.scroll;

import com.example.network.StatsSyncPacket;
import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.ModTechniques;
import com.example.technique.TechniqueDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class TechniqueScrollItem extends Item {

    private final String techniqueId;

    public TechniqueScrollItem(String techniqueId, Properties properties) {
        super(properties);
        this.techniqueId = techniqueId;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.jitsufight." + techniqueId + "_scroll");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        TechniqueDefinition definition = ModTechniques.get(techniqueId);
        if (definition == null) {
            return InteractionResultHolder.pass(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        NinjaStats stats = ((NinjaStatsAttachment) player).getNinjaStats();
        if (stats.knowsTechnique(techniqueId)) {
            player.displayClientMessage(
                    Component.translatable("message.jitsufight.technique_known", definition.displayName()).withStyle(ChatFormatting.YELLOW),
                    true
            );
            return InteractionResultHolder.fail(stack);
        }

        if (!ModTechniques.meetsRequirements(stats, definition)) {
            player.displayClientMessage(
                    ModTechniques.getMissingRequirementMessage(definition).copy().withStyle(ChatFormatting.RED),
                    true
            );
            return InteractionResultHolder.fail(stack);
        }

        stats.learnTechnique(techniqueId);
        StatsSyncPacket.sendToClient((ServerPlayer) player);
        player.displayClientMessage(
                Component.translatable("message.jitsufight.technique_learned", definition.displayName()).withStyle(ChatFormatting.GREEN),
                true
        );
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        TechniqueDefinition definition = ModTechniques.get(techniqueId);
        if (definition == null) {
            return;
        }

        tooltip.add(Component.translatable("tooltip.jitsufight.technique_type", definition.category().name()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.jitsufight.technique_element", definition.element().name()).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.jitsufight.technique_rank", definition.rank()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.jitsufight.technique_cost", Math.round(definition.baseCost())).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.jitsufight.technique_control", definition.baseRequiredControl()).withStyle(ChatFormatting.BLUE));
        if (ModTechniques.hasExplicitRequirements(definition)) {
            tooltip.add(Component.literal("Requires: " + ModTechniques.getMissingRequirementLabel(definition)).withStyle(ChatFormatting.RED));
        }
        if (definition.sealSequence() != null) {
            tooltip.add(Component.translatable("tooltip.jitsufight.technique_cast", definition.sealSequence().toDisplayString()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
