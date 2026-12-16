package com.fergusb.quickbelt.client;

import com.fergusb.quickbelt.QuickBelt;
import com.fergusb.quickbelt.belt.BeltHolder;
import com.fergusb.quickbelt.belt.BeltUse;
import com.fergusb.quickbelt.network.BeltVisualPayload;
import com.fergusb.quickbelt.network.UseBeltSlotPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class QuickBeltClient implements ClientModInitializer {
	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(QuickBelt.id("quickbelt"));
	public static final KeyMapping[] KEYS = new KeyMapping[QuickBelt.BELT_SIZE];

	private static final int REPEAT_DELAY = 4;
	private static int repeatDelay;
	private static final boolean[] wasDown = new boolean[QuickBelt.BELT_SIZE]; // Key was pressed last tick

	@Override
	public void onInitializeClient() {
		QuickBeltConfig.load();
		ClientLifecycleEvents.CLIENT_STARTED.register(QuickBeltConfig::onClientStarted);
		KEYS[0] = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.quickbelt.slot_1", InputConstants.KEY_R, CATEGORY), KeyMappingContext.IN_GAME);
		KEYS[1] = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.quickbelt.slot_2", InputConstants.KEY_V, CATEGORY), KeyMappingContext.IN_GAME);

		ClientTickEvents.END_CLIENT_TICK.register(QuickBeltClient::tick);
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, QuickBelt.id("belt"), BeltHud::extract);

		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatarRenderer) {
				helper.register(new BeltHipLayer(avatarRenderer));
			}
		});
		ClientPlayNetworking.registerGlobalReceiver(BeltVisualPayload.TYPE, (payload, context) -> {
			if (context.client().level != null
					&& context.client().level.getEntity(payload.entityId()) instanceof Player player) {
				ItemStack[] visible = ((BeltHolder) player).quickbelt$getVisibleBelt();
				visible[0] = payload.left();
				visible[1] = payload.right();
			}
		});
	}

	private static void tick(Minecraft minecraft) {
		QuickBeltConfig.tick(minecraft);
		LocalPlayer player = minecraft.player;
		if (player == null) {
			repeatDelay = 0;
			Arrays.fill(wasDown, false);
			return;
		}

		BeltUse.tick(player);
		if (repeatDelay > 0) {
			repeatDelay--;
		}

		for (int i = 0; i < KEYS.length; i++) {
			boolean freshPress = false;
			while (KEYS[i].consumeClick()) {
				freshPress |= !wasDown[i];
			}
			if (freshPress) {
				tryUse(minecraft, player, i);
			}
		}

		// Holding key repeats use
		if (repeatDelay == 0 && BeltUse.holder(player).quickbelt$getActiveSlot() < 0) {
			for (int i = 0; i < KEYS.length; i++) {
				if (KEYS[i].isDown() && !BeltUse.holder(player).quickbelt$getBelt().getItem(i).is(Items.FISHING_ROD)) {
					tryUse(minecraft, player, i);
					break;
				}
			}
		}
		for (int i = 0; i < KEYS.length; i++) {
			wasDown[i] = KEYS[i].isDown();
		}
	}

	// Client uses item
	private static void tryUse(Minecraft minecraft, LocalPlayer player, int slot) {
		if (minecraft.gui.screen() != null || minecraft.gameMode == null || minecraft.level == null
				|| minecraft.gameMode.isSpectator()
				|| minecraft.gameMode.isDestroying()
				|| player.isHandsBusy()
				|| !ClientPlayNetworking.canSend(UseBeltSlotPayload.TYPE)
				|| !BeltUse.canStart(player, slot)) {
			return;
		}

		repeatDelay = REPEAT_DELAY;
		ClientPlayNetworking.send(new UseBeltSlotPayload(slot, true));
		BeltUse.begin(player, slot);
		try {
			rightClickWithOffhand(minecraft, player);
		} finally {
			ClientPlayNetworking.send(new UseBeltSlotPayload(slot, false));
		}

		if (!player.isUsingItem()) {
			BeltUse.end(player);
		}
	}

	private static void rightClickWithOffhand(Minecraft minecraft, LocalPlayer player) {
		InteractionHand hand = InteractionHand.OFF_HAND;
		ItemStack heldItem = player.getItemInHand(hand);
		if (!heldItem.isItemEnabled(minecraft.level.enabledFeatures())) {
			return;
		}
		SwingAnimation swingAnimation = heldItem.getInteractAnimation();
		HitResult hitResult = minecraft.hitResult;

		if (hitResult instanceof EntityHitResult entityHit && hitResult.getType() == HitResult.Type.ENTITY
				&& !BeltUse.ignoresBeltInteraction(entityHit.getEntity(), heldItem)) {
			Entity entity = entityHit.getEntity();
			if (!minecraft.level.getWorldBorder().isWithinBounds(entity.blockPosition())) {
				return;
			}
			if (player.isWithinEntityInteractionRange(entity, 0.0)
					&& minecraft.gameMode.interact(player, entity, entityHit, hand) instanceof InteractionResult.Success success) {
				if (success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
					player.swing(hand, swingAnimation, false);
				}
				return;
			}
		} else if (hitResult instanceof BlockHitResult blockHit && hitResult.getType() == HitResult.Type.BLOCK) {
			int oldCount = heldItem.getCount();
			InteractionResult result = minecraft.gameMode.useItemOn(player, hand, blockHit);
			if (result instanceof InteractionResult.Success success) {
				if (success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
					player.swing(hand, swingAnimation, false);
					if (!heldItem.isEmpty() && (heldItem.getCount() != oldCount || player.hasInfiniteMaterials())) {
						player.itemUsed(hand);
					}
				}
				return;
			}
			if (result instanceof InteractionResult.Fail) {
				return;
			}
		}

		if (!heldItem.isEmpty() && minecraft.gameMode.useItem(player, hand) instanceof InteractionResult.Success success) {
			if (success.swingSource() == InteractionResult.SwingSource.PREDICTED) {
				player.swing(hand, swingAnimation, false);
			}
			player.itemUsed(hand);
		}
	}

	// True while belt item is being used and its key is still held down
	public static boolean isHoldingBeltUse() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		int active = BeltUse.holder(player).quickbelt$getActiveSlot();
		return active >= 0 && player.isUsingItem() && KEYS[active].isDown();
	}
}
