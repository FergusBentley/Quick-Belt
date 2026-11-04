package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltUse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
	@Inject(method = "restoreFrom", at = @At("HEAD"))
	private void quickbelt$finishOldUse(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
		BeltUse.end(oldPlayer);
	}

	// Runs whenever the main inventory is carried over
	@Inject(method = "transferInventoryXpAndScore", at = @At("TAIL"))
	private void quickbelt$copyBelt(Player oldPlayer, CallbackInfo ci) {
		((BeltHolder) (Object) this).quickbelt$getBelt().copyFrom(((BeltHolder) oldPlayer).quickbelt$getBelt());
	}

	@Inject(method = "openHorseInventory", at = @At("HEAD"), cancellable = true)
	private void quickbelt$noHorseInventoryFromBelt(AbstractHorse horse, Container container, CallbackInfo ci) {
		if (BeltUse.isMidBeltUse((ServerPlayer) (Object) this)) {
			ci.cancel();
		}
	}
}
