package com.fergusb.quickbelt.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class BeltSlotBackgrounds {
	private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

	private BeltSlotBackgrounds() {
	}

	public static void draw(GuiGraphicsExtractor graphics, int left, int top, int[] xs, int y) {
		for (int x : xs) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, left + x - 1, top + y - 1, 18, 18);
		}
	}
}
