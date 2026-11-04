package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltUse;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
	@WrapOperation(method = "useItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/inventory/InventoryMenu;sendAllDataToRemote()V"))
	private void quickbelt$deferResync(InventoryMenu menu, Operation<Void> original,
			ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand) {
		if (!BeltUse.isMidBeltUse(player)) {
			original.call(menu);
		}
	}
}
