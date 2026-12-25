package javafx.scene;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.stage.Window;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import jfx2web.Dispatcher;
import jfx2web.Dom;
import jfx2web.Handlers;
import jfx2web.Js;
import jfx2web.JsEvent;
import jfx2web.Live;
import jfx2web.NodeEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.event.EventDispatchChain;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * A root node with what belongs to the whole window: accelerators, stylesheets (URLs or CSS text, web CSS), the focus
 * owner, the size and handlers. Shown by a {@link Stage}, or inside an element with {@link Live#mount(String, Scene)}.
 * Its key handlers hear every key of the page.
 */
public class Scene implements NodeEvents {
    private final ObjectProperty<Parent> root = new SimpleObjectProperty<>(this, "root");
    public final ReadOnlyObjectWrapper<Window> web_window = new ReadOnlyObjectWrapper<>(this, "window");
    private final ObservableList<String> stylesheets = FXCollections.observableArrayList();
    private final ObservableMap<KeyCombination, Runnable> accelerators = FXCollections.observableMap(new HashMap<>());
    public final double web_prefWidth, web_prefHeight;
    public JSObject web_host;
    private Handlers handlers;
    private List<Consumer<JSObject>> pending = new ArrayList<>();
    private ReadOnlyDoubleWrapper width, height;
    private ReadOnlyObjectWrapper<Node> focusOwner;

    public Scene(Parent root) { this(root, -1, -1); }

    public Scene(Parent root, Paint fill) {
        this(root, -1, -1);
        setFill(fill);
    }

    public Scene(Parent root, double width, double height, Paint fill) {
        this(root, width, height);
        setFill(fill);
    }

    /** depthBuffer is accepted and without effect: there is no 3D here. */
    public Scene(Parent root, double width, double height, boolean depthBuffer) { this(root, width, height); }

    /** depthBuffer and antiAliasing are accepted and without effect. */
    public Scene(Parent root, double width, double height, boolean depthBuffer, SceneAntialiasing antiAliasing) { this(root, width, height); }

    /** The size is the least the scene takes on the page (a page cannot size the window), and the size of an in-page window. */
    public Scene(Parent root, double width, double height) {
        web_prefWidth = width;
        web_prefHeight = height;
        this.root.set(root);
        root.web_scene = this;
        this.root.addListener((o, was, now) -> {
            was.web_scene = null;
            now.web_scene = this;
            if (web_host != null) {
                Js.clearChildren(web_host);
                Dom.append(web_host, Live.create(now));
            }
        });
    }

    public void web_show(String elementId) {
        var el = HTMLDocument.current().getElementById(elementId);
        Live.mount(elementId, getRoot());
        attached(el);
    }

    private void attached(JSObject el) {
        if (web_host != null) return;
        web_host = el;
        if (fill != null) paint();
        if (cursor != null) point();
        web_follow(stylesheets);
        // on the html element: after the scene's own handlers (body), before the default and cancel buttons (document)
        Js.listen(Js.documentElement(), "keydown", false, this::accelerate);
        pending.forEach(action -> action.accept(Js.body()));
        pending = null;
    }

    /** The background: a Color; a gradient is refused. */
    public final void setFill(Paint value) {
        if (value != null && !(value instanceof Color)) throw new UnsupportedOperationException("a scene's fill is a Color here");
        fill = value;
        if (web_host != null) paint();
    }

    public final Paint getFill() { return fill; }

    private ObjectProperty<Cursor> cursor;

    public final ObjectProperty<Cursor> cursorProperty() {
        if (cursor == null) {
            cursor = new SimpleObjectProperty<>(this, "cursor");
            cursor.addListener(o -> point());

        }
        return cursor;
    }
    public final Cursor getCursor() { return cursor == null ? null : cursor.get(); }
    public final void setCursor(Cursor value) { cursorProperty().set(value); }
    private void point() { if (web_host != null) Dom.style(web_host, "cursor", getCursor() == null ? null : getCursor().web_css); }

    private void paint() { Dom.style(web_host, "background", fill instanceof Color c ? c.web_css() : null); }

    private Paint fill;

    /** As in JavaFX, an address that begins with a slash is a file among the app's classes; those lie beside the page. */
    private static String address(String sheet) { return sheet.startsWith("/") && sheet.indexOf('{') < 0 ? sheet.substring(1) : sheet; }
    private static void addSheet(String sheet) { Js.addSheet(address(sheet), sheet.indexOf('{') >= 0); }
    private static void removeSheet(String sheet) { Js.removeSheet(address(sheet)); }

    /** Keeps the page's style sheets in step with a list of URLs or CSS texts. */
    static void web_follow(ObservableList<String> sheets) {
        sheets.forEach(Scene::addSheet);
        sheets.addListener((ListChangeListener<String>) c -> {
            while (c.next()) {
                c.getRemoved().forEach(Scene::removeSheet);
                c.getAddedSubList().forEach(Scene::addSheet);
            }
        });
    }

    private void accelerate(JsEvent e) {
        if (accelerators.isEmpty()) return;
        var event = new KeyEvent(web_handlers(), e, KeyEvent.KEY_PRESSED);
        for (var entry : accelerators.entrySet()) if (entry.getKey().match(event)) {
            e.preventDefault();
            entry.getValue().run();
            return;
        }
    }

    /** Scene handlers listen on the body, so they also hear keys when nothing has the focus. */
    @Override
    public Handlers web_handlers() {
        if (handlers == null) handlers = new Handlers(this, null, action -> {
            if (pending == null) action.accept(Js.body());
            else pending.add(action);
        });
        return handlers;
    }

    @Override
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain tail) { return tail.prepend(new Dispatcher(web_handlers())); }

    public final ReadOnlyDoubleProperty widthProperty() { measure(); return width.getReadOnlyProperty(); }
    public final ReadOnlyDoubleProperty heightProperty() { measure(); return height.getReadOnlyProperty(); }
    public final double getWidth() { return width != null ? width.get() : web_host == null ? Math.max(0, web_prefWidth) : Js.rect(web_host).getWidth(); }
    public final double getHeight() { return height != null ? height.get() : web_host == null ? Math.max(0, web_prefHeight) : Js.rect(web_host).getHeight(); }

    private void measure() {
        if (width != null) return;
        width = new ReadOnlyDoubleWrapper(this, "width", getWidth());
        height = new ReadOnlyDoubleWrapper(this, "height", getHeight());
        web_handlers().element(body -> Js.observeSize(web_host, (w, h) -> {
            width.set(w);
            height.set(h);
        }));
    }

    public final ReadOnlyObjectProperty<Node> focusOwnerProperty() {
        if (focusOwner == null) {
            focusOwner = new ReadOnlyObjectWrapper<>(this, "focusOwner");
            web_handlers().element(body -> {
                focusOwner.set(focused());
                Js.listen(body, "focusin", false, e -> focusOwner.set(focused()));
                Js.listen(body, "focusout", false, e -> { if (e.getRelatedTarget() == null) focusOwner.set(null); });
            });
        }
        return focusOwner.getReadOnlyProperty();
    }

    private Node focused() {
        var active = Js.activeElement();
        var top = getRoot();
        return active != null && top.web_element != null && Js.contains(top.web_element, active) ? top.web_deepest(active) : null;
    }

    public final Node getFocusOwner() { return focusOwner != null ? focusOwner.get() : focused(); }
    public final ObjectProperty<Parent> rootProperty() { return root; }
    public final Parent getRoot() { return root.get(); }
    public final void setRoot(Parent value) { root.set(value); }
    public final ObservableList<String> getStylesheets() { return stylesheets; }
    /** The stage that shows it; null for a scene put into a page's element. */
    public final ReadOnlyObjectProperty<Window> windowProperty() { return web_window.getReadOnlyProperty(); }
    public final Window getWindow() { return web_window.get(); }
    public final ObservableMap<KeyCombination, Runnable> getAccelerators() { return accelerators; }
    public Node lookup(String selector) { return getRoot().lookup(selector); }
}
