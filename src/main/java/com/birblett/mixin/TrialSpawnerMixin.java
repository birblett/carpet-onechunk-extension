package com.birblett.mixin;

import com.birblett.CarpetOneChunkSettings;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerMixin {
    @ModifyReturnValue(method = "getTargetCooldownLength", at = @At("RETURN"))
    private int onechunk$overrideCooldown(int original) {
        return CarpetOneChunkSettings.vaultReworkEnabled
                ? Math.max(0, CarpetOneChunkSettings.trialSpawnerGlobalCooldown)
                : original;
    }
}
