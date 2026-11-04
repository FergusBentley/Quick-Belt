package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltContainer;
import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltSlot;
import com.fergusb.quickbelt.belt.BeltSlots;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
	protected InventoryMenuMixin(MenuType<?> menuType, int containerId) {
		super(menuType, containerId);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void quickbelt$addBeltSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
		BeltContainer belt = ((BeltHolder) owner).quickbelt$getBelt();
		for (int i = 0; i < belt.getContainerSize(); i++) {
			this.addSlot(new BeltSlot(belt, i, BeltSlots.SURVIVAL_X[i], BeltSlots.SURVIVAL_Y));
		}
	}
}
