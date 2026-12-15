package com.example.minecraftmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClientLanguagePayload(String language) implements CustomPacketPayload {
	public static final Type<ClientLanguagePayload> TYPE = new Type<>(MinecraftMod.id("client_language"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ClientLanguagePayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.STRING_UTF8,
		ClientLanguagePayload::language,
		ClientLanguagePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
