package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltReturn;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
	// Tag projectiles
	@Inject(method = "addFreshEntity", at = @At("HEAD"))
	private void quickbelt$tagBeltProjectiles(Entity entity, CallbackInfoReturnable<Boolean> cir) {
		if (entity instanceof AbstractArrow projectile) {
			BeltReturn.onProjectileSpawned(projectile);
		}
	}
}
