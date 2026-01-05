package fr.bdw.gwad.object;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TickScheduler {

    private static final List<Task> TASKS = new ArrayList<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
    }

    public static void schedule(Runnable task, int delayTicks) {
        TASKS.add(new Task(task, delayTicks));
    }

    private static void tick() {
        Iterator<Task> it = TASKS.iterator();
        while (it.hasNext()) {
            Task task = it.next();
            task.ticks--;

            if (task.ticks <= 0) {
                task.task.run();
                it.remove();
            }
        }
    }

    private static class Task {
        Runnable task;
        int ticks;

        Task(Runnable task, int ticks) {
            this.task = task;
            this.ticks = ticks;
        }
    }

}
