package com.fergusb.quickbelt.network;

import com.fergusb.quickbelt.QuickBelt;
import com.fergusb.quickbelt.belt.BeltUse;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public record BeltVisualPayload(int entityId, ItemStack left, ItemStack right) implements CustomPacketPayload {
	public static final Type<BeltVisualPayload> TYPE = new Type<>(QuickBelt.id("belt_visual"));

	public static final StreamCodec<RegistryFriendlyByteBuf, BeltVisualPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, BeltVisualPayload::entityId,
			ItemStack.OPTIONAL_STREAM_CODEC, BeltVisualPayload::left,
			ItemStack.OPTIONAL_STREAM_CODEC, BeltVisualPayload::right,
			BeltVisualPayload::new);

	public static BeltVisualPayload of(Player player) {
		return new BeltVisualPayload(player.getId(),
				BeltUse.visibleStack(player, 0).copy(), BeltUse.visibleStack(player, 1).copy());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
