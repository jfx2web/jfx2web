package javafx.application;

import javafx.scene.input.InputEvent;

import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;

/** A page has one thread, which is its application thread. */
public final class Platform {
    private Platform() {}

    /** Whether the page runs on an Apple device, whose shortcut key is Meta. */
    public static boolean web_isMac() { return InputEvent.web_mac(); }

    /** After the current event, in the order asked. */
    public static void runLater(Runnable action) { Window.setTimeout(() -> jfx2web.Waiting.run(action), 0); }

    /** False inside a thread of its own (a Task's call), true in events and the first run. */
    public static boolean isFxApplicationThread() { return "main".equals(Thread.currentThread().getName()); }

    /** The app ends: its stop() runs and its windows go. The page itself stays, empty, since only the user closes that. */
    public static void exit() { Application.web_quit(); }

    private static boolean implicitExit = true;
    /** Kept and without effect: closing the last window leaves an empty page either way. */
    public static void setImplicitExit(boolean value) { implicitExit = value; }
    public static boolean isImplicitExit() { return implicitExit; }

    public static boolean isSupported(ConditionalFeature feature) {
        return switch (feature) {
            case GRAPHICS, CONTROLS, MEDIA, EFFECT, SHAPE_CLIP, INPUT_METHOD, TRANSPARENT_WINDOW, VIRTUAL_KEYBOARD, INPUT_POINTER -> true;
            case INPUT_TOUCH, INPUT_MULTITOUCH -> touch();
            default -> false;
        };
    }

    @JSBody(script = "return navigator.maxTouchPoints > 0;")
    private static native boolean touch();
}
