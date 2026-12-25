package javafx.application;

import javafx.stage.Stage;
import jfx2web.Js;

import java.util.function.Supplier;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * JavaFX's Application. {@code launch(args)} works as in JavaFX. {@code launch(Main::new, args)} is ours: it starts an application
 * without the theme and leaves the page as it is, for a page that is not only this application.
 */
public abstract class Application {
    private static Application running;

    public void init() throws Exception { }
    public abstract void start(Stage primaryStage) throws Exception;
    /** When the page is left. */
    public void stop() throws Exception { }

    public static void launch(Supplier<? extends Application> app, String... args) {
        if (running != null) throw new IllegalStateException("launch may be called once");
        running = app.get();
        try {
            running.init();
            running.start(Stage.web_ofPage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Js.listen(window(), "pagehide", false, e -> {
            try {
                running.stop();
            } catch (Exception failed) {
                throw new RuntimeException(failed);
            }
        });
    }

    /** The build puts the application that calls it in here (the artifact jfx2web, StartPlugin). Without that, say which one: {@code launch(Main::new, args)}. */
    public static void launch(String... args) {
        throw new UnsupportedOperationException("the build did not see which application this starts; say it: launch(Main::new, args)");
    }

    @JSBody(script = "return window;")
    private static native JSObject window();
}
