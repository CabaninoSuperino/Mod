package com.example.mixin;

import com.example.technique.ModTechniques;
import com.example.technique.TechniqueCastAttachment;
import com.example.technique.TechniqueContext;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class TechniqueCastMixin implements TechniqueCastAttachment {

    @Unique
    private TechniqueContext jitsufight$techniqueContext;

    @Unique
    private int jitsufight$remainingCastTicks;

    @Override
    public boolean jitsufight$isCastingTechnique() {
        return jitsufight$techniqueContext != null;
    }

    @Override
    public TechniqueContext jitsufight$getTechniqueContext() {
        return jitsufight$techniqueContext;
    }

    @Override
    public void jitsufight$startTechniqueCast(TechniqueContext context) {
        this.jitsufight$techniqueContext = context;
        this.jitsufight$remainingCastTicks = context.finalCastTimeTicks();
    }

    @Override
    public void jitsufight$clearTechniqueCast() {
        this.jitsufight$techniqueContext = null;
        this.jitsufight$remainingCastTicks = 0;
    }

    @Override
    public int jitsufight$getRemainingCastTicks() {
        return jitsufight$remainingCastTicks;
    }

    @Override
    public void jitsufight$setRemainingCastTicks(int ticks) {
        this.jitsufight$remainingCastTicks = ticks;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickTechniqueCast(CallbackInfo ci) {
        if (!jitsufight$isCastingTechnique()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) (Object) this;
        if (!player.isAlive()) {
            jitsufight$clearTechniqueCast();
            return;
        }

        if (jitsufight$remainingCastTicks > 0) {
            jitsufight$remainingCastTicks--;
        }

        if (jitsufight$remainingCastTicks <= 0 && jitsufight$techniqueContext != null) {
            TechniqueContext context = jitsufight$techniqueContext;
            jitsufight$clearTechniqueCast();
            ModTechniques.finishCast(player, context);
        }
    }
}
