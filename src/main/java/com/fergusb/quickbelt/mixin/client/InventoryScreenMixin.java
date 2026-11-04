package com.fergusb.quickbelt.mixin.client;

import com.fergusb.quickbelt.belt.BeltSlots;
import com.fergusb.quickbelt.client.BeltSlotBackgrounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void quickbelt$drawBeltSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
		BeltSlotBackgrounds.draw(graphics, screen.quickbelt$getLeftPos(), screen.quickbelt$getTopPos(),
				BeltSlots.SURVIVAL_X, BeltSlots.SURVIVAL_Y);
	}
}
