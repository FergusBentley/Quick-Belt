package com.fergusb.quickbelt.network;

import com.fergusb.quickbelt.QuickBelt;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record UseBeltSlotPayload(int slot, boolean begin) implements CustomPacketPayload {
	public static final Type<UseBeltSlotPayload> TYPE = new Type<>(QuickBelt.id("use_belt_slot"));

	public static final StreamCodec<RegistryFriendlyByteBuf, UseBeltSlotPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, UseBeltSlotPayload::slot,
			ByteBufCodecs.BOOL, UseBeltSlotPayload::begin,
			UseBeltSlotPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
