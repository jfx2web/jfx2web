package javafx.application;

import org.teavm.jso.JSBody;

/** The browser, asked for a page. */
public final class HostServices {
    HostServices() {}

    /** In a tab of its own. The browser allows it from a click or key press. */
    public void showDocument(String uri) { open(uri); }
    public String getDocumentBase() { return base(); }
    public String getCodeBase() { return base(); }
    public String resolveURI(String base, String relative) { return resolve(base, relative); }

    @JSBody(params = "uri", script = "window.open(uri, '_blank', 'noopener');")
    private static native void open(String uri);
    @JSBody(script = "return document.baseURI;")
    private static native String base();
    @JSBody(params = {"base", "relative"}, script = "return new URL(relative, base).href;")
    private static native String resolve(String base, String relative);
}
