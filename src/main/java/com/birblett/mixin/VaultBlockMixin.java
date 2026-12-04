package com.birblett.mixin;

import com.birblett.CarpetOneChunkSettings;
import com.birblett.access.VaultCooldownAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VaultBlock.class)
public abstract class VaultBlockMixin {

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void onechunk$noInteractionOnCooldown(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir) {
        if (!CarpetOneChunkSettings.vaultReworkEnabled || !(level instanceof ServerLevel serverLevel))
            return;
        if (!(serverLevel.getBlockEntity(pos) instanceof VaultBlockEntity vault))
            return;
        if (!ItemStack.isSameItemSameComponents(stack, vault.getConfig().keyItem()))
            return;

        long remaining = ((VaultCooldownAccess) vault.getServerData()).onechunk$getCooldownEnd()
                - serverLevel.getGameTime();
        if (remaining <= 0)
            return;

        serverLevel.playSound(null, pos, SoundEvents.VAULT_INSERT_ITEM_FAIL, SoundSource.BLOCKS, 1.0F, 1.0F);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(
                    Component.literal("Vault on cooldown: " + ((remaining + 19) / 20) + "s remaining"), true);
        }
        cir.setReturnValue(InteractionResult.FAIL); // not a "consuming" result, so no advancement
    }
}
