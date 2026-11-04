package com.fergusb.quickbelt.belt;

import com.fergusb.quickbelt.network.BeltVisualPayload;
import com.fergusb.quickbelt.network.UseBeltSlotPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.entity.vehicle.minecart.MinecartFurnace;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class BeltUse {
	private static final int PENDING_TIMEOUT = 40;

	private BeltUse() {
	}

	public static BeltHolder holder(Player player) {
		return (BeltHolder) player;
	}

	public static boolean canStart(Player player, int slot) {
		BeltHolder holder = holder(player);
		return slot >= 0 && slot < holder.quickbelt$getBelt().getContainerSize()
				&& !player.isSpectator()
				&& player.isAlive()
				&& !player.isUsingItem()
				&& holder.quickbelt$getActiveSlot() < 0
				&& player.containerMenu == player.inventoryMenu
				&& !holder.quickbelt$getBelt().getItem(slot).isEmpty();
	}

	// The player's real offhand item
	public static ItemStack realOffhand(Player player) {
		BeltHolder holder = holder(player);
		int active = holder.quickbelt$getActiveSlot();
		return active >= 0 ? holder.quickbelt$getBelt().getItem(active) : player.getOffhandItem();
	}

	// What a belt slot holds right now (slot being used counts as empty)
	public static ItemStack visibleStack(Player player, int slot) {
		BeltHolder holder = holder(player);
		return slot == holder.quickbelt$getActiveSlot() ? ItemStack.EMPTY : holder.quickbelt$getBelt().getItem(slot);
	}

	public static void syncVisuals(ServerPlayer player) {
		ItemStack[] last = holder(player).quickbelt$getVisibleBelt();
		boolean changed = false;
		for (int i = 0; i < last.length; i++) {
			ItemStack now = visibleStack(player, i);
			if (!ItemStack.matches(now, last[i])) {
				last[i] = now.copy();
				changed = true;
			}
		}
		if (changed) {
			BeltVisualPayload payload = BeltVisualPayload.of(player);
			for (ServerPlayer watcher : PlayerLookup.tracking(player)) {
				if (watcher != player && ServerPlayNetworking.canSend(watcher, BeltVisualPayload.TYPE)) {
					ServerPlayNetworking.send(watcher, payload);
				}
			}
		}
	}

	// Swaps the offhand with a belt slot
	public static void exchange(Player player, int slot) {
		Inventory inventory = player.getInventory();
		BeltContainer belt = holder(player).quickbelt$getBelt();
		ItemStack offhand = inventory.getItem(Inventory.SLOT_OFFHAND);
		inventory.setItem(Inventory.SLOT_OFFHAND, belt.getItem(slot));
		belt.setItem(slot, offhand);
	}

	public static void begin(Player player, int slot) {
		BeltHolder holder = holder(player);
		holder.quickbelt$setUsedItem(holder.quickbelt$getBelt().getItem(slot).copy());
		holder.quickbelt$setSwappedOutOffhand(player.getInventory().getItem(Inventory.SLOT_OFFHAND).copy());
		exchange(player, slot);
		holder.quickbelt$setActiveSlot(slot);
	}

	public static void end(Player player) {
		BeltHolder holder = holder(player);
		int slot = holder.quickbelt$getActiveSlot();
		if (slot < 0) {
			return;
		}
		holder.quickbelt$setActiveSlot(-1);
		holder.quickbelt$setUsedItem(ItemStack.EMPTY);
		ItemStack originalOffhand = holder.quickbelt$getSwappedOutOffhand();
		holder.quickbelt$setSwappedOutOffhand(ItemStack.EMPTY);

		// Stop ghost items
		if (player.level().isClientSide()) {
			ItemStack offhand = player.getInventory().getItem(Inventory.SLOT_OFFHAND);
			ItemStack inBelt = holder.quickbelt$getBelt().getItem(slot);
			if (ItemStack.matches(offhand, originalOffhand) && !ItemStack.matches(inBelt, originalOffhand)) {
				return;
			}
		}
		exchange(player, slot);
	}

	public static void tick(Player player) {
		BeltHolder holder = holder(player);
		int pending = holder.quickbelt$getPendingTicks();
		if (pending > 0) {
			holder.quickbelt$setPendingTicks(pending - 1);
			if (pending > 1) {
				return;
			}
		}
		if (holder.quickbelt$getActiveSlot() >= 0 && !player.isUsingItem()) {
			end(player);
		}
	}

	
	public static boolean ignoresBeltInteraction(Entity entity, ItemStack beltItem) {
		if (entity instanceof MinecartFurnace) {
			return !beltItem.is(ItemTags.FURNACE_MINECART_FUEL);
		}
		if (entity instanceof AbstractVillager) {
			return !(beltItem.is(Items.NAME_TAG) && beltItem.has(DataComponents.CUSTOM_NAME));
		}
		return entity instanceof VehicleEntity;
	}

	public static boolean isMidBeltUse(Player player) {
		BeltHolder holder = holder(player);
		return holder.quickbelt$getPendingTicks() > 0 && holder.quickbelt$getActiveSlot() >= 0;
	}

	public static boolean isRejecting(Player player) {
		BeltHolder holder = holder(player);
		return holder.quickbelt$getPendingTicks() > 0 && holder.quickbelt$getActiveSlot() < 0;
	}

	// Between "begin" and "finish" the client sends the ordinary vanilla right-click packets for the offhand.
	public static void handleServerUse(ServerPlayer player, UseBeltSlotPayload payload) {
		BeltHolder holder = holder(player);
		if (payload.begin()) {
			if (holder.quickbelt$getPendingTicks() > 0) {
				return;
			}
			holder.quickbelt$setPendingTicks(PENDING_TIMEOUT);
			if (!canStart(player, payload.slot())) {
				player.inventoryMenu.sendAllDataToRemote();
				return;
			}
			player.resetLastActionTime();
			begin(player, payload.slot());
		} else {
			holder.quickbelt$setPendingTicks(0);
			if (holder.quickbelt$getActiveSlot() >= 0 && !player.isUsingItem()) {
				end(player);
				player.inventoryMenu.sendAllDataToRemote();
			}
		}
	}
}
