package com.fergusb.quickbelt.client;

import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltUse;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public final class BeltHud {
	private static final Identifier HOTBAR_SPRITE = Identifier.withDefaultNamespace("hud/hotbar");
	private static final Identifier SELECTION_SPRITE = Identifier.withDefaultNamespace("hud/hotbar_selection");
	private static final int SLOT_SPACING = 20;
	private static final int BAR_HEIGHT = 22;

	private BeltHud() {
	}

	public static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || player.isSpectator() || minecraft.gui.hud.isHidden()) {
			return;
		}

		BeltHolder holder = (BeltHolder) player;
		int active = holder.quickbelt$getActiveSlot();
		int size = holder.quickbelt$getBelt().getContainerSize();
		int totalWidth = size * SLOT_SPACING + 2;

		int center = graphics.guiWidth() / 2;
		HumanoidArm offhandArm = player.getMainArm().getOpposite();
		boolean rightSideUsed = (offhandArm == HumanoidArm.RIGHT && !BeltUse.realOffhand(player).isEmpty())
				|| (offhandArm == HumanoidArm.LEFT && minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR);
		int x = center + 91 + (rightSideUsed ? 34 : 6);
		x = Math.min(x, graphics.guiWidth() - totalWidth - 2);
		int y = graphics.guiHeight() - BAR_HEIGHT;

		ItemStack[] stacks = new ItemStack[size];
		for (int i = 0; i < size; i++) {
			// While a belt item is in use it's actually in the offhand
			stacks[i] = i == active ? player.getOffhandItem() : holder.quickbelt$getBelt().getItem(i);
		}

		int i = 0;
		while (i < size) {
			if (stacks[i].isEmpty()) {
				i++;
				continue;
			}
			int start = i;
			while (i < size && !stacks[i].isEmpty()) {
				i++;
			}
			int runX = x + start * SLOT_SPACING;
			int runWidth = (i - start) * SLOT_SPACING + 1; // left border + slots
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_SPRITE, 182, 22, 0, 0, runX, y, runWidth, BAR_HEIGHT);
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR_SPRITE, 182, 22, 181, 0, runX + runWidth, y, 1, BAR_HEIGHT);
		}

		for (int slot = 0; slot < size; slot++) {
			if (stacks[slot].isEmpty()) {
				continue;
			}
			int slotX = x + slot * SLOT_SPACING;
			if (slot == active) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SELECTION_SPRITE, slotX - 1, y - 1, 24, 23);
			}
			graphics.item(player, stacks[slot], slotX + 3, y + 3, 1000 + slot);
			graphics.itemDecorations(minecraft.font, stacks[slot], slotX + 3, y + 3);
		}
	}
}
