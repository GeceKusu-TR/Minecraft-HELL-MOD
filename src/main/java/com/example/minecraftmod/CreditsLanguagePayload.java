package com.example.minecraftmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record CreditsLanguagePayload(String language) implements CustomPacketPayload {
	public static final Type<CreditsLanguagePayload> TYPE = new Type<>(MinecraftMod.id("credits_language"));
	public static final StreamCodec<RegistryFriendlyByteBuf, CreditsLanguagePayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.STRING_UTF8,
		CreditsLanguagePayload::language,
		CreditsLanguagePayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
