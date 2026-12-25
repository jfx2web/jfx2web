package javafx.stage;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import jfx2web.Dom;
import jfx2web.Js;
import jfx2web.Scenes;
import jfx2web.StageState;
import jfx2web.StageWindow;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import jfx2web.Waiting;
import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/**
 * JavaFX's Stage. The one {@link Application#start} is given is the page: its title is the document's, its scene fills
 * it. A further stage is a window inside the page, since a browser page has one window. There is no showAndWait: a
 * browser cannot block.
 */
public class Stage extends StageState {
    private static int windows;
    private final boolean page;
    private JSObject host, box;

    public Stage() { this(StageStyle.DECORATED); }

    public Stage(StageStyle style) {
        super(style);
        page = false;
        follow();
    }

    private Stage(boolean page) {
        super(StageStyle.DECORATED);
        this.page = page;
        follow();
    }

    public static Stage web_ofPage() { return new Stage(true); }

    private void follow() {
        web_title.addListener((o, was, now) -> { if (isShowing()) showTitle(); });
        web_x.addListener(o -> place());
        web_y.addListener(o -> place());
        web_width.addListener(o -> size());
        web_height.addListener(o -> size());
        for (var limit : new DoubleProperty[] {web_minWidth, web_minHeight, web_maxWidth, web_maxHeight}) limit.addListener(o -> limits());
        web_iconified.addListener((o, was, now) -> { if (box != null) StageWindow.roll(box, now, web_decorated()); });
        web_resizable.addListener((o, was, now) -> { if (box != null) StageWindow.resizable(box, now && web_decorated()); });
        web_opacity.addListener(o -> fade());
        web_fullScreen.addListener((o, was, now) -> {
            var target = page ? Js.documentElement() : box;
            if (target != null && StageWindow.isFull(target) != now) StageWindow.fullScreen(target, now);
        });
        web_icons.addListener((ListChangeListener<Image>) c -> showIcon());
    }

    public void setScene(Scene value) {
        var shown = isShowing();
        if (shown) takeOut();
        if (web_scene != null) web_scene.web_window.set(null);
        web_scene = value;
        if (value != null) value.web_window.set(this);
        if (shown) web_shows(false);
        if (shown) show();
    }

    public void show() {
        if (isShowing() || web_scene == null) return;
        web_tell(WindowEvent.WINDOW_SHOWING);
        if (page) showPage();
        else showWindow();
        showTitle();
        showIcon();
        // asked for before there was a window
        if (box != null && web_fullScreen.get() && !StageWindow.isFull(box)) StageWindow.fullScreen(box, true);
        web_shows(true);
        observe();
        limits();
        web_tell(WindowEvent.WINDOW_SHOWN);
    }

    private void showPage() {
        if (host == null || web_scene.web_host != host) {
            if (web_scene.web_host == null) web_scene.web_show(newHost(web_scene.web_prefWidth, web_scene.web_prefHeight));
            host = web_scene.web_host;
        }
        attach(host);
    }

    private void showWindow() {
        if (box == null) {
            box = StageWindow.create(web_decorated(), web_style == StageStyle.TRANSPARENT, this::requestClose);
            StageWindow.resizable(box, isResizable() && web_decorated());
            var shown = box;
            StageWindow.onFullScreenChange(box, () -> {
                var full = StageWindow.isFull(shown);
                StageWindow.fill(shown, full);
                web_fullScreen.set(full);
            });
        }
        StageWindow.open(box, web_modality != Modality.NONE);
        if (web_scene.web_host == null) {
            var id = "jfx2web-window" + windows++;
            StageWindow.host(box, id);
            if (web_scene.web_prefWidth > 0 && web_scene.web_prefHeight > 0) StageWindow.size(box, web_scene.web_prefWidth, -1);
            web_scene.web_show(id);
            Scenes.size(web_scene.web_host, web_scene.web_prefWidth, web_scene.web_prefHeight);
        } else StageWindow.adopt(box, web_scene.web_host);
        host = web_scene.web_host;
        place();
        size();
        fade();
    }

    private void takeOut() {
        if (box != null) StageWindow.remove(box);
        if (page && host != null) Dom.remove(host);
    }

    private void limits() { if (box != null) StageWindow.limits(box, web_minWidth.get(), web_minHeight.get(), web_maxWidth.get(), web_maxHeight.get()); }

    /** Shows the stage and waits until it is closed, while the page lives on. */
    public void showAndWait() {
        if (!Waiting.possible()) throw new IllegalStateException("showAndWait waits only in an action, a runLater or start(): use show() and setOnHidden here");
        show();
        Waiting.begin();
        awaitClose();
        Waiting.end();
    }

    @Async private native void awaitClose();

    private void awaitClose(AsyncCallback<Void> done) {
        var gone = new javafx.beans.value.ChangeListener<Boolean>() {
            // resumed from a timer: a thread cannot be resumed from inside another one
            @Override public void changed(javafx.beans.value.ObservableValue<? extends Boolean> o, Boolean was, Boolean now) {
                showingProperty().removeListener(this);
                Waiting.later(() -> done.complete(null));
            }
        };
        showingProperty().addListener(gone);
    }

    private ReadOnlyDoubleWrapper seenWidth, seenHeight;

    private void measure() {
        if (seenWidth != null) return;
        seenWidth = new ReadOnlyDoubleWrapper(this, "width", getWidth());
        seenHeight = new ReadOnlyDoubleWrapper(this, "height", getHeight());
        if (isShowing()) observe();
    }

    private void observe() {
        if (seenWidth != null) Js.observeSize(box != null ? box : host, (w, h) -> {
            seenWidth.set(w);
            seenHeight.set(h);
        });
    }

    @Override public ReadOnlyDoubleProperty widthProperty() { measure(); return seenWidth.getReadOnlyProperty(); }
    @Override public ReadOnlyDoubleProperty heightProperty() { measure(); return seenHeight.getReadOnlyProperty(); }

    /** Takes the window, or the page's scene, out of the page; {@link #show} puts it back. */
    public void close() {
        if (!isShowing()) return;
        web_tell(WindowEvent.WINDOW_HIDING);
        takeOut();
        web_shows(false);
        web_tell(WindowEvent.WINDOW_HIDDEN);
    }

    @Override public void hide() { close(); }

    private void requestClose() { if (!web_tell(WindowEvent.WINDOW_CLOSE_REQUEST)) close(); }

    private void showTitle() {
        var text = getTitle();
        if (box != null) StageWindow.title(box, text);
        else if (page && text != null) documentTitle(text);
    }

    private void showIcon() { if (page && !web_icons.isEmpty()) StageWindow.icon(web_icons.get(0).getUrl()); }
    private void fade() { if (box != null) StageWindow.opacity(box, web_opacity.get()); }
    private void place() { if (box != null && !(Double.isNaN(web_x.get()) && Double.isNaN(web_y.get()))) StageWindow.move(box, web_x.get(), web_y.get()); }
    private void size() { if (box != null) StageWindow.size(box, web_width.get(), web_height.get()); }

    public void centerOnScreen() { if (box != null) StageWindow.center(box); }
    public void toFront() { if (box != null && isShowing()) StageWindow.open(box, web_modality != Modality.NONE); }
    /** The window takes the size its scene asks for again. */
    public void sizeToScene() { if (box != null) StageWindow.size(box, -1, -1); }

    @Override public final double getX() { return box != null && isShowing() ? StageWindow.measure(box, "left") : web_x.get(); }
    @Override public final double getY() { return box != null && isShowing() ? StageWindow.measure(box, "top") : web_y.get(); }
    @Override public final double getWidth() { return !isShowing() ? web_width.get() : StageWindow.measure(box != null ? box : host, "width"); }
    @Override public final double getHeight() { return !isShowing() ? web_height.get() : StageWindow.measure(box != null ? box : host, "height"); }

    @JSBody(params = {"w", "h"}, script = "var d = document.createElement('div'); var n = document.querySelectorAll('.jfx2web-stage').length; d.id = 'jfx2web-stage' + n; "
        + "d.className = 'jfx2web-stage'; d.style.display = 'grid'; d.style.minHeight = h > 0 ? 'max(100vh, ' + h + 'px)' : '100vh'; if (w > 0) d.style.minWidth = w + 'px'; "
        + "document.body.appendChild(d); return d.id;")
    private static native String newHost(double w, double h);

    @JSBody(params = {"el"}, script = "if (!el.isConnected) document.body.appendChild(el);")
    private static native void attach(JSObject el);

    @JSBody(params = {"t"}, script = "document.title = t;")
    private static native void documentTitle(String t);
}
