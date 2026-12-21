package com.verticamigos.companion.sprint;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record TemporarySprintPayload(int ticks) implements CustomPayload {
    public static final CustomPayload.Id<TemporarySprintPayload> ID =
            new CustomPayload.Id<>(Identifier.of("verticamigoscompanion", "temporary_sprint"));
    public static final PacketCodec<RegistryByteBuf, TemporarySprintPayload> CODEC = PacketCodec.ofStatic(
            (buf, payload) -> buf.writeVarInt(payload.ticks()),
            buf -> new TemporarySprintPayload(buf.readVarInt()));

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
