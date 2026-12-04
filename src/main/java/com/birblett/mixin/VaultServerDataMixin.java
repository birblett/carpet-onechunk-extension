package com.birblett.mixin;

import com.birblett.CarpetOneChunkSettings;
import com.birblett.access.VaultCooldownAccess;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VaultServerData.class)
public abstract class VaultServerDataMixin implements VaultCooldownAccess {
    @Unique
    private long onechunk$cooldownEnd = 0L;

    @Override
    public long onechunk$getCooldownEnd() {
        return this.onechunk$cooldownEnd;
    }

    @Override
    public void onechunk$setCooldownEnd(long gameTime) {
        this.onechunk$cooldownEnd = gameTime;
    }

    @Inject(method = "hasRewardedPlayer", at = @At("HEAD"), cancellable = true)
    private void onechunk$ignoreRewardedPlayers(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (CarpetOneChunkSettings.vaultReworkEnabled)
            cir.setReturnValue(false);
    }

    @Inject(method = "addToRewardedPlayers", at = @At("HEAD"), cancellable = true)
    private void onechunk$dontRememberPlayers(Player player, CallbackInfo ci) {
        if (CarpetOneChunkSettings.vaultReworkEnabled)
            ci.cancel();
    }
}
