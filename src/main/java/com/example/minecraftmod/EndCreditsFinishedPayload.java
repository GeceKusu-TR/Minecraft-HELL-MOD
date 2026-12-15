package com.example.minecraftmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EndCreditsFinishedPayload(boolean preview) implements CustomPacketPayload {
	public static final Type<EndCreditsFinishedPayload> TYPE = new Type<>(MinecraftMod.id("end_credits_finished"));
	public static final StreamCodec<RegistryFriendlyByteBuf, EndCreditsFinishedPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL,
		EndCreditsFinishedPayload::preview,
		EndCreditsFinishedPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
