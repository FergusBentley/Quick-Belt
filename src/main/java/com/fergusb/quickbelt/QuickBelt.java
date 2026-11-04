package com.fergusb.quickbelt;

import com.fergusb.quickbelt.belt.BeltReturn;
import com.fergusb.quickbelt.belt.BeltUse;
import com.fergusb.quickbelt.network.BeltVisualPayload;
import com.fergusb.quickbelt.network.UseBeltSlotPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QuickBelt implements ModInitializer {
	public static final String MOD_ID = "quickbelt";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final int BELT_SIZE = 2;

	@Override
	public void onInitialize() {
		BeltReturn.init();
		PayloadTypeRegistry.serverboundPlay().register(UseBeltSlotPayload.TYPE, UseBeltSlotPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BeltVisualPayload.TYPE, BeltVisualPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(UseBeltSlotPayload.TYPE,
				(payload, context) -> BeltUse.handleServerUse(context.player(), payload));

		// Put belt item back after action
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				BeltUse.tick(player);
				BeltUse.syncVisuals(player);
			}
		});

		// Get other players' belt items.
		EntityTrackingEvents.START_TRACKING.register((tracked, watcher) -> {
			if (tracked instanceof ServerPlayer player && ServerPlayNetworking.canSend(watcher, BeltVisualPayload.TYPE)) {
				ServerPlayNetworking.send(watcher, BeltVisualPayload.of(player));
			}
		});

		LOGGER.info("QuickBelt loaded");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
