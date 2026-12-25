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
import javafx.event.EventHandler;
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
        web_scene = value;
        web_showing.set(false);
        if (shown) show();
    }

    public void show() {
        if (isShowing() || web_scene == null) return;
        if (page) showPage();
        else showWindow();
        showTitle();
        showIcon();
        // asked for before there was a window
        if (box != null && web_fullScreen.get() && !StageWindow.isFull(box)) StageWindow.fullScreen(box, true);
        web_showing.set(true);
        send(web_onShown, WindowEvent.WINDOW_SHOWN);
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

    /** Takes the window, or the page's scene, out of the page; {@link #show} puts it back. */
    public void close() {
        if (!isShowing()) return;
        send(web_onHiding, WindowEvent.WINDOW_HIDING);
        takeOut();
        web_showing.set(false);
        send(web_onHidden, WindowEvent.WINDOW_HIDDEN);
    }

    public void hide() { close(); }

    private void requestClose() {
        var event = send(web_onCloseRequest, WindowEvent.WINDOW_CLOSE_REQUEST);
        if (!event.isConsumed()) close();
    }

    private WindowEvent send(EventHandler<WindowEvent> handler, javafx.event.EventType<WindowEvent> type) {
        var event = new WindowEvent(type);
        if (handler != null) handler.handle(event);
        return event;
    }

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

    public final double getX() { return box != null && isShowing() ? StageWindow.measure(box, "left") : web_x.get(); }
    public final double getY() { return box != null && isShowing() ? StageWindow.measure(box, "top") : web_y.get(); }
    public final double getWidth() { return !isShowing() ? web_width.get() : StageWindow.measure(box != null ? box : host, "width"); }
    public final double getHeight() { return !isShowing() ? web_height.get() : StageWindow.measure(box != null ? box : host, "height"); }

    @JSBody(params = {"w", "h"}, script = "var d = document.createElement('div'); var n = document.querySelectorAll('.jfx2web-stage').length; d.id = 'jfx2web-stage' + n; "
        + "d.className = 'jfx2web-stage'; d.style.display = 'grid'; d.style.minHeight = h > 0 ? 'max(100vh, ' + h + 'px)' : '100vh'; if (w > 0) d.style.minWidth = w + 'px'; "
        + "document.body.appendChild(d); return d.id;")
    private static native String newHost(double w, double h);

    @JSBody(params = {"el"}, script = "if (!el.isConnected) document.body.appendChild(el);")
    private static native void attach(JSObject el);

    @JSBody(params = {"t"}, script = "document.title = t;")
    private static native void documentTitle(String t);
}
