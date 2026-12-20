package com.dreadhollow.network;

import com.dreadhollow.client.ClientSanity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: valor atual de sanidade (0..100). */
public class SanityPacket {
    private final float value;

    public SanityPacket(float value) {
        this.value = value;
    }

    public static void encode(SanityPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.value);
    }

    public static SanityPacket decode(FriendlyByteBuf buf) {
        return new SanityPacket(buf.readFloat());
    }

    public static void handle(SanityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSanity.setSanity(msg.value)));
        ctx.get().setPacketHandled(true);
    }
}
