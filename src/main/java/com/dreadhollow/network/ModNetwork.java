package com.dreadhollow.network;

import com.dreadhollow.DreadHollow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DreadHollow.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(id++, SanityPacket.class, SanityPacket::encode, SanityPacket::decode, SanityPacket::handle);
        CHANNEL.registerMessage(id++, ScarePacket.class, ScarePacket::encode, ScarePacket::decode, ScarePacket::handle);
    }

    public static void sendSanity(ServerPlayer player, float value) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SanityPacket(value));
    }

    public static void sendScare(ServerPlayer player, int ticks) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ScarePacket(ticks));
    }
}
