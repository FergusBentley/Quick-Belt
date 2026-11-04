package com.fergusb.quickbelt.mixin.client;

import com.fergusb.quickbelt.client.QuickBeltClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@WrapOperation(method = "handleKeybinds",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"))
	private boolean quickbelt$beltKeyCountsAsUse(KeyMapping key, Operation<Boolean> original) {
		boolean down = original.call(key);
		if (!down && key == ((Minecraft) (Object) this).options.keyUse) {
			return QuickBeltClient.isHoldingBeltUse();
		}
		return down;
	}
}
