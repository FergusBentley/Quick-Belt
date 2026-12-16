package com.fergusb.quickbelt.belt;

import com.fergusb.quickbelt.QuickBelt;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

public class BeltSlot extends Slot {
	public static final Identifier EMPTY_ICON = QuickBelt.id("container/slot/belt");

	public BeltSlot(BeltContainer belt, int index, int x, int y) {
		super(belt, index, x, y, Slot.Section.EQUIPMENT);
	}

	@Override
	public Identifier getNoItemIcon() {
		return EMPTY_ICON;
	}
}
