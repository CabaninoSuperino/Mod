package com.example.mixin;

import com.example.items.technique.TechniqueHeldItemMarker;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public class TechniqueHeldItemEntityMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void jitsufight$discardTechniqueMarkerItems(CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        ItemStack stack = itemEntity.getItem();
        if (!stack.isEmpty() && stack.getItem() instanceof TechniqueHeldItemMarker) {
            itemEntity.discard();
        }
    }
}
