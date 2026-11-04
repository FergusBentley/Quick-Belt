package com.fergusb.quickbelt.belt;

import com.fergusb.quickbelt.QuickBelt;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BeltContainer extends SimpleContainer {
	private static final String SAVE_KEY = "QuickBelt";

	public BeltContainer() {
		super(QuickBelt.BELT_SIZE);
	}

	public void save(ValueOutput output) {
		ValueOutput.TypedOutputList<ItemStackWithSlot> list = output.list(SAVE_KEY, ItemStackWithSlot.CODEC);
		for (int i = 0; i < getContainerSize(); i++) {
			ItemStack stack = getItem(i);
			if (!stack.isEmpty()) {
				list.add(new ItemStackWithSlot(i, stack));
			}
		}
	}

	public void load(ValueInput input) {
		clearContent();
		for (ItemStackWithSlot entry : input.listOrEmpty(SAVE_KEY, ItemStackWithSlot.CODEC)) {
			if (entry.isValidInContainer(getContainerSize())) {
				setItem(entry.slot(), entry.stack());
			}
		}
	}

	public void copyFrom(BeltContainer other) {
		for (int i = 0; i < getContainerSize(); i++) {
			setItem(i, other.getItem(i).copy());
		}
	}
}
