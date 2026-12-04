package com.birblett.mixin;

import com.birblett.CarpetOneChunkSettings;
import com.birblett.access.VaultCooldownAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.entity.vault.VaultSharedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VaultBlockEntity.Server.class)
public abstract class VaultServerMixin {
    @Inject(method = "tryInsertKey", at = @At("HEAD"), cancellable = true)
    private static void onechunk$checkGlobalCooldown(ServerLevel level, BlockPos pos, BlockState state,
            VaultConfig config, VaultServerData serverData,
            VaultSharedData sharedData, Player player,
            ItemStack stack, CallbackInfo ci) {
        if (!CarpetOneChunkSettings.vaultReworkEnabled)
            return;
        if (((VaultCooldownAccess) serverData).onechunk$getCooldownEnd() > level.getGameTime())
            ci.cancel();
    }

    @WrapOperation(method = "tryInsertKey", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/vault/VaultServerData;addToRewardedPlayers(Lnet/minecraft/world/entity/player/Player;)V"))
    private static void onechunk$startGlobalCooldown(VaultServerData serverData, Player player,
            Operation<Void> original,
            @Local(argsOnly = true) ServerLevel level) {
        original.call(serverData, player);
        if (CarpetOneChunkSettings.vaultReworkEnabled) {
            ((VaultCooldownAccess) serverData).onechunk$setCooldownEnd(
                    level.getGameTime() + Math.max(0, CarpetOneChunkSettings.vaultGlobalCooldown));
        }
    }
}
