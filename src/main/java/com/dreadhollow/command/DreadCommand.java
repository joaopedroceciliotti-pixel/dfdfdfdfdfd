package com.dreadhollow.command;

import com.dreadhollow.DreadHollow;
import com.dreadhollow.network.ModNetwork;
import com.dreadhollow.sanity.Hallucinations;
import com.dreadhollow.sanity.Sanity;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * /dread sanity get | set <0-100>
 * /dread scare            (dispara o susto de tela)
 * /dread event            (forca uma alucinacao aleatoria)
 * /dread stalker          (invoca o Espreitador)
 * /dread watcher          (invoca o Observador)
 */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID)
public class DreadCommand {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("dread")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("sanity")
                        .then(Commands.literal("get").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            float v = Sanity.get(p);
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.dreadhollow.sanity.get", Math.round(v)), false);
                            return Math.round(v);
                        }))
                        .then(Commands.literal("set")
                                .then(Commands.argument("value", FloatArgumentType.floatArg(0.0F, 100.0F)).executes(ctx -> {
                                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                                    float v = FloatArgumentType.getFloat(ctx, "value");
                                    Sanity.set(p, v);
                                    ctx.getSource().sendSuccess(() -> Component.translatable("command.dreadhollow.sanity.set", Math.round(v)), true);
                                    return 1;
                                }))))
                .then(Commands.literal("scare").executes(ctx -> {
                    ModNetwork.sendScare(ctx.getSource().getPlayerOrException(), 28);
                    return 1;
                }))
                .then(Commands.literal("event").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    Hallucinations.trigger(p, Sanity.get(p), true);
                    return 1;
                }))
                .then(Commands.literal("stalker").executes(ctx -> {
                    Hallucinations.spawnStalker(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("watcher").executes(ctx -> {
                    Hallucinations.spawnWatcher(ctx.getSource().getPlayerOrException());
                    return 1;
                })));
    }
}
