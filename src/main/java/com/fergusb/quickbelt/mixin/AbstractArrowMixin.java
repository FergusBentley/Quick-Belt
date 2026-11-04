package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltReturn;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {
	@WrapOperation(method = "tryPickup", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
	private boolean quickbelt$returnToBelt(Inventory inventory, ItemStack stack, Operation<Boolean> original) {
		return BeltReturn.tryReturnToBelt((AbstractArrow) (Object) this, inventory.player, stack)
				|| original.call(inventory, stack);
	}
}
