package com.verticamigos.companion.gouge;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record WallkickSprintPayload(int ticks) implements CustomPayload {
    public static final CustomPayload.Id<WallkickSprintPayload> ID =
            new CustomPayload.Id<>(Identifier.of("verticamigoscompanion", "wallkick_sprint"));
    public static final PacketCodec<RegistryByteBuf, WallkickSprintPayload> CODEC = PacketCodec.ofStatic(
            (buf, payload) -> buf.writeVarInt(payload.ticks()),
            buf -> new WallkickSprintPayload(buf.readVarInt()));

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
