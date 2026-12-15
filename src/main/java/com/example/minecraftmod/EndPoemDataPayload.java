package com.example.minecraftmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EndPoemDataPayload(long playTimeTicks, int deaths, boolean preview) implements CustomPacketPayload {
	public static final Type<EndPoemDataPayload> TYPE = new Type<>(MinecraftMod.id("end_poem_data"));
	public static final StreamCodec<RegistryFriendlyByteBuf, EndPoemDataPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_LONG,
		EndPoemDataPayload::playTimeTicks,
		ByteBufCodecs.VAR_INT,
		EndPoemDataPayload::deaths,
		ByteBufCodecs.BOOL,
		EndPoemDataPayload::preview,
		EndPoemDataPayload::new
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
