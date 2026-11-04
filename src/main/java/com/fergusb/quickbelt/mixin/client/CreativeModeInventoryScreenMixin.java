package com.fergusb.quickbelt.mixin.client;

import com.fergusb.quickbelt.belt.BeltContainer;
import com.fergusb.quickbelt.belt.BeltSlots;
import com.fergusb.quickbelt.client.BeltSlotBackgrounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
	@ModifyArg(method = "selectTab", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"), index = 2)
	private int quickbelt$beltSlotX(Slot target, int index, int x, int y) {
		return target.container instanceof BeltContainer ? BeltSlots.CREATIVE_X[target.getContainerSlot()] : x;
	}

	@ModifyArg(method = "selectTab", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"), index = 3)
	private int quickbelt$beltSlotY(Slot target, int index, int x, int y) {
		return target.container instanceof BeltContainer ? BeltSlots.CREATIVE_Y : y;
	}

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void quickbelt$drawBeltSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		if (((CreativeModeInventoryScreen) (Object) this).isInventoryOpen()) {
			AbstractContainerScreenAccessor screen = (AbstractContainerScreenAccessor) this;
			BeltSlotBackgrounds.draw(graphics, screen.quickbelt$getLeftPos(), screen.quickbelt$getTopPos(),
					BeltSlots.CREATIVE_X, BeltSlots.CREATIVE_Y);
		}
	}
}
