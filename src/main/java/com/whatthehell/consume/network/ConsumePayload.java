package com.whatthehell.consume.network;
import com.whatthehell.consume.ConsumeMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
public record ConsumePayload() implements CustomPayload {
 public static final Id<ConsumePayload> ID = new Id<>(ConsumeMod.id("consume"));
 public static final PacketCodec<RegistryByteBuf, ConsumePayload> CODEC = PacketCodec.unit(new ConsumePayload());
 @Override public Id<? extends CustomPayload> getId(){ return ID; }
}
