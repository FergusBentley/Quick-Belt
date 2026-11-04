package com.fergusb.quickbelt.mixin.client;

import com.fergusb.quickbelt.client.QuickBeltConfig;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public abstract class OptionsMixin {
	// Rebinding a belt key in game also updates config
	@Inject(method = "save", at = @At("TAIL"))
	private void quickbelt$syncConfigKeys(CallbackInfo ci) {
		QuickBeltConfig.onOptionsSaved();
	}
}
