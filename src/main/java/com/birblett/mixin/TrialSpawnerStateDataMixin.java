package com.birblett.mixin;

import com.birblett.CarpetOneChunkSettings;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

@Mixin(TrialSpawnerStateData.class)
public abstract class TrialSpawnerStateDataMixin {
    @Shadow
    @Final
    protected Set<UUID> detectedPlayers;

    @ModifyReturnValue(method = "countAdditionalPlayers", at = @At("RETURN"))
    private int onechunk$noExtraPlayers(int original) {
        return CarpetOneChunkSettings.vaultReworkEnabled ? 0 : original;
    }

    @ModifyReturnValue(method = "isReadyToEjectItems", at = @At("RETURN"))
    private boolean onechunk$singleReward(boolean original) {
        if (CarpetOneChunkSettings.vaultReworkEnabled && this.detectedPlayers.size() > 1) {
            Iterator<UUID> it = this.detectedPlayers.iterator();
            it.next();
            while (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        return original;
    }
}
