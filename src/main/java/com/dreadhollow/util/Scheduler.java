package com.dreadhollow.util;

import com.dreadhollow.DreadHollow;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Agendador minusculo (so thread do servidor) para sequencias de sustos: passos, batidas, portas. */
@Mod.EventBusSubscriber(modid = DreadHollow.MODID)
public class Scheduler {
    private static final List<Entry> TASKS = new ArrayList<>();
    private static long now = 0L;

    private record Entry(long runAt, Runnable task) {}

    public static void later(int ticks, Runnable task) {
        TASKS.add(new Entry(now + Math.max(0, ticks), task));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) {
            return;
        }
        now++;
        if (TASKS.isEmpty()) {
            return;
        }
        List<Runnable> due = new ArrayList<>();
        Iterator<Entry> it = TASKS.iterator();
        while (it.hasNext()) {
            Entry en = it.next();
            if (en.runAt() <= now) {
                due.add(en.task());
                it.remove();
            }
        }
        for (Runnable r : due) {
            try {
                r.run();
            } catch (Exception ex) {
                // um susto que falha nao pode derrubar o servidor
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        TASKS.clear();
    }
}
