package javafx.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javafx.stage.Stage;
import javafx.stage.Window;
import jfx2web.AppParameters;
import jfx2web.Js;
import jfx2web.Theme;

import java.util.function.Supplier;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * JavaFX's Application. {@code launch(args)} works as in JavaFX. {@code launch(Main::new, args)} is ours: it starts an application
 * without the theme and leaves the page as it is, for a page that is not only this application.
 */
public abstract class Application {
    public static final String STYLESHEET_CASPIAN = "CASPIAN";
    public static final String STYLESHEET_MODENA = "MODENA";
    private static Application running;
    private static String sheet;

    /**
     * The theme of the whole page, instead of modena; null brings modena back. The build converts the stylesheets that an app names, its own
     * and those in its libraries, and puts them beside the page. Caspian is not here: it is modena too.
     */
    public static void setUserAgentStylesheet(String url) {
        sheet = url;
        if (url == null || url.equals(STYLESHEET_MODENA) || url.equals(STYLESHEET_CASPIAN)) Theme.modena();
        else Theme.sheet(url.startsWith("/") ? url.substring(1) : url);
    }

    public static String getUserAgentStylesheet() { return sheet; }

    public void init() throws Exception { }
    public abstract void start(Stage primaryStage) throws Exception;
    /** When the page is left. */
    public void stop() throws Exception { }

    public static void launch(Supplier<? extends Application> app, String... args) {
        if (running != null) throw new IllegalStateException("launch may be called once");
        running = app.get();
        running.parameters = new AppParameters(args);
        try {
            running.init();
            running.start(Stage.web_ofPage());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Js.listen(window(), "pagehide", false, e -> end());
    }

    private static void end() {
        if (running == null || running.stopped) return;
        running.stopped = true;
        try {
            running.stop();
        } catch (Exception failed) {
            throw new RuntimeException(failed);
        }
    }

    static void web_quit() {
        end();
        for (var window : new ArrayList<>(Window.getWindows())) window.hide();
    }

    /** What launch was given. */
    public abstract static class Parameters {
        public abstract List<String> getRaw();
        public abstract List<String> getUnnamed();
        public abstract Map<String, String> getNamed();
    }

    private Parameters parameters;
    private boolean stopped;
    private HostServices host;

    public final Parameters getParameters() { return parameters; }
    public final HostServices getHostServices() { return host == null ? host = new HostServices() : host; }

    /** The build puts the application that calls it in here (the artifact jfx2web, StartPlugin). Without that, say which one: {@code launch(Main::new, args)}. */
    public static void launch(String... args) {
        throw new UnsupportedOperationException("the build did not see which application this starts; say it: launch(Main::new, args)");
    }

    /** As {@code launch(args)}: the build puts the application named there in. */
    public static void launch(Class<? extends Application> app, String... args) { launch(args); }

    @JSBody(script = "return window;")
    private static native JSObject window();
}
