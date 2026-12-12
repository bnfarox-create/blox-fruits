package com.nexusai.blox_fruits;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Istemci -> sunucu: Z/X/C/V skill kullan (0..3). */
public record CastPayload(int slot) implements CustomPayload {
    public static final CustomPayload.Id<CastPayload> ID = new CustomPayload.Id<>(BloxFruitsMod.id("cast"));
    public static final PacketCodec<RegistryByteBuf, CastPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, CastPayload::slot,
            CastPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
