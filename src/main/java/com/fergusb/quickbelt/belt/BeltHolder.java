package com.fergusb.quickbelt.belt;

import net.minecraft.world.item.ItemStack;

public interface BeltHolder {
	BeltContainer quickbelt$getBelt();

	// The belt slot whose item is currently swapped into the offhand, or -1 if none
	int quickbelt$getActiveSlot();

	void quickbelt$setActiveSlot(int slot);

	// ticks left to wait for the client's "right-click finished" message
	int quickbelt$getPendingTicks();

	// The belt item being used, or empty
	ItemStack quickbelt$getUsedItem();

	void quickbelt$setUsedItem(ItemStack stack);

	// What was in the offhand when the belt item was swapped in, or empty
	ItemStack quickbelt$getSwappedOutOffhand();

	void quickbelt$setSwappedOutOffhand(ItemStack stack);

	void quickbelt$setPendingTicks(int ticks);

	ItemStack[] quickbelt$getVisibleBelt();
}
