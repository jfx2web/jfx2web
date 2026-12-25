package jfx2web;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.browser.Window;

/** One requestAnimationFrame loop for everything that moves; it runs only while something does, and holds it strongly. */
public final class Pulse {
    public interface Tick {
        /** Milliseconds, never running backwards. */
        void tick(double now);
    }

    private static final List<Tick> RUNNING = new ArrayList<>();
    private static boolean asked;

    private Pulse() {}

    public static void add(Tick tick) {
        if (!RUNNING.contains(tick)) RUNNING.add(tick);
        ask();
    }

    public static void remove(Tick tick) { RUNNING.remove(tick); }

    private static void ask() {
        if (asked || RUNNING.isEmpty()) return;
        asked = true;
        Window.requestAnimationFrame(now -> {
            asked = false;
            for (var tick : RUNNING.toArray(Tick[]::new)) if (RUNNING.contains(tick)) tick.tick(now);
            ask();
        });
    }
}
