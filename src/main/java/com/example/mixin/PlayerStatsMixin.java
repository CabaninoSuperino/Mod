package com.example.mixin;

import com.example.stats.NinjaStats;
import com.example.stats.NinjaStatsAttachment;
import com.example.technique.weapon.TechniqueHeldItemAttachment;
import com.example.technique.weapon.TechniqueHeldItemState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class PlayerStatsMixin implements NinjaStatsAttachment, TechniqueHeldItemAttachment {

    @Unique
    private final NinjaStats ninjaStats = new NinjaStats();
    @Unique
    private final TechniqueHeldItemState heldTechniqueState = new TechniqueHeldItemState();

    @Override
    public NinjaStats getNinjaStats() {
        return ninjaStats;
    }

    @Override
    public TechniqueHeldItemState jitsufight$getHeldTechniqueState() {
        return heldTechniqueState;
    }

    // Сохраняем статы при сохранении игрока
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveStats(CompoundTag tag, CallbackInfo ci) {
        tag.put("NinjaStats", ninjaStats.save());
        if (heldTechniqueState.isActive()) {
            CompoundTag heldTag = new CompoundTag();
            heldTag.putString("TechniqueId", heldTechniqueState.techniqueId());
            heldTag.putInt("Slot", heldTechniqueState.slot());
            if (!heldTechniqueState.previousMainHand().isEmpty()) {
                heldTag.put("PreviousMainHand", heldTechniqueState.previousMainHand().save(new CompoundTag()));
            }
            if (!heldTechniqueState.activeMainHand().isEmpty()) {
                heldTag.put("ActiveMainHand", heldTechniqueState.activeMainHand().save(new CompoundTag()));
            }
            tag.put("HeldTechniqueState", heldTag);
        }
    }

    // Загружаем статы при загрузке игрока
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadStats(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("NinjaStats")) {
            ninjaStats.load(tag.getCompound("NinjaStats"));
        }

        heldTechniqueState.clear();
        if (tag.contains("HeldTechniqueState")) {
            CompoundTag heldTag = tag.getCompound("HeldTechniqueState");
            int slot = heldTag.getInt("Slot");
            if (slot >= 0 && slot < ((ServerPlayer) (Object) this).getInventory().getContainerSize()) {
                ItemStack previous = heldTag.contains("PreviousMainHand")
                        ? ItemStack.of(heldTag.getCompound("PreviousMainHand"))
                        : ItemStack.EMPTY;
                ((ServerPlayer) (Object) this).getInventory().setItem(slot, previous);
            }
        }
    }
}
