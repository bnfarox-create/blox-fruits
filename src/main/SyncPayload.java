package com.nexusai.blox_fruits;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Sunucu -> istemci: yenen meyve, seviye, xp, gereken xp, cuzdan. */
public record SyncPayload(String fruitId, int level, int xp, int need, int wallet) implements CustomPayload {
    public static final CustomPayload.Id<SyncPayload> ID = new CustomPayload.Id<>(BloxFruitsMod.id("sync"));
    public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, SyncPayload::fruitId,
            PacketCodecs.VAR_INT, SyncPayload::level,
            PacketCodecs.VAR_INT, SyncPayload::xp,
            PacketCodecs.VAR_INT, SyncPayload::need,
            PacketCodecs.VAR_INT, SyncPayload::wallet,
            SyncPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
