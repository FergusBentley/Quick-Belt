package com.fergusb.quickbelt.mixin;

import com.fergusb.quickbelt.belt.BeltContainer;
import com.fergusb.quickbelt.belt.BeltUse;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleSetCreativeModeSlot", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V"))
	private void quickbelt$allowBeltSlots(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
		int slotNum = packet.slotNum();
		if (slotNum < 0 || slotNum >= this.player.inventoryMenu.slots.size()) {
			return;
		}
		Slot slot = this.player.inventoryMenu.getSlot(slotNum);
		if (!(slot.container instanceof BeltContainer)) {
			return;
		}

		ci.cancel();
		if (!this.player.hasInfiniteMaterials()) {
			return;
		}
		ItemStack stack = packet.itemStack();
		boolean enabled = stack.isItemEnabled(this.player.level().enabledFeatures());
		boolean validData = stack.isEmpty() || stack.getCount() <= stack.getMaxStackSize();
		if (enabled && validData) {
			slot.setByPlayer(stack);
			this.player.inventoryMenu.setRemoteSlot(slotNum, stack);
			this.player.inventoryMenu.broadcastChanges();
		}
	}

	// If the server refused a belt use, ignore the right-click packets the client sends for it
	@Inject(method = "handleUseItemOn", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V"))
	private void quickbelt$ignoreRejectedUseOn(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
		if (BeltUse.isRejecting(this.player)) {
			((ServerGamePacketListenerImpl) (Object) this).ackBlockChangesUpTo(packet.sequence());
			ci.cancel();
		}
	}

	@Inject(method = "handleUseItem", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V"))
	private void quickbelt$ignoreRejectedUse(ServerboundUseItemPacket packet, CallbackInfo ci) {
		if (BeltUse.isRejecting(this.player)) {
			((ServerGamePacketListenerImpl) (Object) this).ackBlockChangesUpTo(packet.sequence());
			ci.cancel();
		}
	}

	@Inject(method = "handleInteract", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
			target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V"))
	private void quickbelt$ignoreRejectedInteract(ServerboundInteractPacket packet, CallbackInfo ci) {
		if (BeltUse.isRejecting(this.player)) {
			ci.cancel();
			return;
		}
		if (BeltUse.isMidBeltUse(this.player)) {
			Entity target = this.player.level().getEntity(packet.entityId());
			if (target != null && BeltUse.ignoresBeltInteraction(target, this.player.getOffhandItem())) {
				ci.cancel();
			}
		}
	}
}
