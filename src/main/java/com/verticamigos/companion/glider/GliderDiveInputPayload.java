package com.verticamigos.companion.glider;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record GliderDiveInputPayload(boolean sprintHeld) implements CustomPayload {
    public static final CustomPayload.Id<GliderDiveInputPayload> ID =
            new CustomPayload.Id<>(Identifier.of("verticamigoscompanion", "glider_dive_input"));
    public static final PacketCodec<RegistryByteBuf, GliderDiveInputPayload> CODEC = PacketCodec.ofStatic(
            (buf, payload) -> buf.writeBoolean(payload.sprintHeld()),
            buf -> new GliderDiveInputPayload(buf.readBoolean()));

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
