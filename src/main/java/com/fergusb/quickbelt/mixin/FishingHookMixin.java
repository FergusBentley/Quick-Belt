package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltHolder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
	// Count a rod in a belt slot as held to keep the hook out
	@WrapOperation(method = "shouldStopFishing", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack quickbelt$beltRodCounts(Player owner, Operation<ItemStack> original) {
		ItemStack offhand = original.call(owner);
		if (offhand.is(Items.FISHING_ROD)) {
			return offhand;
		}
		BeltHolder holder = (BeltHolder) owner;
		for (int i = 0; i < holder.quickbelt$getBelt().getContainerSize(); i++) {
			ItemStack stack = holder.quickbelt$getBelt().getItem(i);
			if (stack.is(Items.FISHING_ROD)) {
				return stack;
			}
		}
		for (ItemStack stack : holder.quickbelt$getVisibleBelt()) {
			if (stack.is(Items.FISHING_ROD)) {
				return stack;
			}
		}
		return offhand;
	}
}
