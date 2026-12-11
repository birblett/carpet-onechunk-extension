package com.birblett.mixin;

import com.birblett.spearless.SpearCheck;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mobs placed during chunk generation (initial chunk spawns, structures). */
@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {
	@Inject(method = "addFreshEntity", at = @At("HEAD"))
	private void spearless$stripSpears(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		SpearCheck.stripRolledSpears(entity);
	}
}
