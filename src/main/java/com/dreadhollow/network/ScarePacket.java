package com.dreadhollow.network;

import com.dreadhollow.client.ClientSanity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Servidor -> cliente: dispara o susto na tela por N ticks. */
public class ScarePacket {
    private final int ticks;

    public ScarePacket(int ticks) {
        this.ticks = ticks;
    }

    public static void encode(ScarePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.ticks);
    }

    public static ScarePacket decode(FriendlyByteBuf buf) {
        return new ScarePacket(Math.min(buf.readVarInt(), 100));
    }

    public static void handle(ScarePacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSanity.startScare(msg.ticks)));
        ctx.get().setPacketHandled(true);
    }
}
