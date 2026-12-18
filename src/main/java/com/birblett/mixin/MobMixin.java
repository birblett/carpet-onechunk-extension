package com.birblett.mixin;

import com.birblett.spearless.SpearCheck;
import com.birblett.spearless.SpawnTracked;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin implements SpawnTracked {
	@Unique
	private boolean spearless$finalized;

	// Every subclass override (Zombie, Piglin, ...) calls super, so this always
	// runs.
	@Inject(method = "finalizeSpawn", at = @At("HEAD"))
	private void spearless$markFinalized(ServerLevelAccessor level, DifficultyInstance difficulty,
			EntitySpawnReason reason, SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
		this.spearless$finalized = true;
	}

	@Inject(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;", at = @At("HEAD"))
	private void spearless$beginConversion(EntityType<?> type, ConversionParams params, EntitySpawnReason reason,
			ConversionParams.AfterConversion<?> after, CallbackInfoReturnable<Mob> cir) {
		SpearCheck.CONVERSION_SOURCE_HAD_SPEAR.set(SpearCheck.holdsSpear((Mob) (Object) this));
	}

	@Inject(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;", at = @At("RETURN"))
	private void spearless$endConversion(EntityType<?> type, ConversionParams params, EntitySpawnReason reason,
			ConversionParams.AfterConversion<?> after, CallbackInfoReturnable<Mob> cir) {
		SpearCheck.CONVERSION_SOURCE_HAD_SPEAR.remove();
	}

	@Override
	public boolean spearless$wasFinalized() {
		return this.spearless$finalized;
	}
}
