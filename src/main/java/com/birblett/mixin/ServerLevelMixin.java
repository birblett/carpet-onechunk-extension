package com.birblett.mixin;

import carpet.CarpetSettings;
import com.birblett.CarpetOneChunkSettings;
import com.birblett.entity_tracker.EntityTrackerState;
import com.birblett.entity_tracker.TrackedEntity;
import com.birblett.spearless.SpearCheck;
import com.birblett.util.TextUtils;
import com.birblett.util.WebhookUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void entitySpawnHook(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        /**
         * Every new entity in a loaded world goes through here: natural spawns,
         * spawners,
         * trial spawners, reinforcements, jockey riders, spawn eggs, /summon and
         * conversions.
         * (Entities loaded from disk and dimension travel use a different path and are
         * untouched.)
         */
        if (!CarpetOneChunkSettings.spearSpawnOverride.equals("off"))
            SpearCheck.stripRolledSpears(entity);

        // entity tracker stuff
        if (entity != null && entity.level() instanceof ServerLevel level &&
                ((TrackedEntity) entity).carpet_onechunk_extension$getSpawnReason() instanceof EntitySpawnReason reason
                &&
                reason != EntitySpawnReason.LOAD &&
                reason != EntitySpawnReason.DIMENSION_TRAVEL &&
                EntityTrackerState.getOrCreate(level.getServer())
                        .getMatchMessage(entity) instanceof MutableComponent message) {
            CommandSourceStack source = level.getServer().createCommandSourceStack();
            source.getServer().getPlayerList().broadcastSystemMessage(message, false);
            String s = TextUtils.deformatted(message);
            CarpetSettings.LOG.info(s);
            if (!CarpetOneChunkSettings.entityTrackerWebhook.equals("none")) {
                WebhookUtils.sendDiscordMessage(CarpetOneChunkSettings.entityTrackerWebhook, s);
            }
        }
    }
}
