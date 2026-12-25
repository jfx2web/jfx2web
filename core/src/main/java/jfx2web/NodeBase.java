package jfx2web;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import org.teavm.jso.JSObject;

/** Where a node is: its element, its parent and scene, and what waits for the element. Nothing here is made before it is used. */
public abstract class NodeBase {
    public JSObject web_element;
    /** The parent whose children list holds this node, shown or not. */
    public Parent web_owner;
    public Scene web_scene;
    /** What to do once the element exists. */
    List<Consumer<JSObject>> pending;
    /** JavaFX listens weakly: what follows a property is kept here. */
    private List<Object> kept;

    /** Set when the page's first event handler is added. */
    static Bubble bubble;

    NodeBase() { }

    /** An action of this node: to the handlers added here and further up, then to its own onAction. */
    protected final void web_act(EventHandler<ActionEvent> onAction) {
        if (web_self().isDisable()) return;
        var event = new ActionEvent(this, null);
        if (bubble != null) bubble.fire(web_self(), event);
        if (onAction != null) onAction.handle(event);
    }

    public final Node web_self() { return (Node) this; }

    public final void web_attached(JSObject el) {
        web_element = el;
        if (pending == null) return;
        var now = pending;
        pending = null;
        for (var action : now) action.accept(el);
    }

    /** The live element of this node; null until the node is first shown. */
    public final JSObject web_element() { return web_element; }

    /** After this node's size has changed, on the next frame, so that the action may change sizes itself. One action a node. */
    protected final void web_whenResized(Runnable action) { web_whenShown(el -> Layouts.onSize(el, "resized", action::run)); }

    /** Runs the action with the element: now, or as soon as the node is shown. For what no binding does, such as handing the element to a JavaScript library. */
    public final void web_whenShown(Consumer<JSObject> action) {
        if (web_element != null) { action.accept(web_element); return; }
        if (pending == null) pending = new ArrayList<>(2);
        pending.add(action);
    }

    /** Writes the value on the element now (unless it is still {@code unset}) and on every change. */
    protected final <T> void web_mirror(ObservableValue<T> value, T unset, BiConsumer<JSObject, T> write) {
        if (kept == null) kept = new ArrayList<>(2);
        kept.add(value);
        web_whenShown(el -> {
            var now = value.getValue();
            if (!Objects.equals(now, unset)) write.accept(el, now);
        });
        value.addListener((o, was, now) -> { if (web_element != null) write.accept(web_element, now); });
    }

    public final Parent getParent() { return web_owner; }

    public final Scene getScene() {
        var n = web_self();
        while (n.web_owner != null) n = n.web_owner;
        return n.web_scene;
    }

    /** The first node below this one (or this one) matching {@code .styleClass} or {@code #id}. Other selectors are refused. */
    public Node lookup(String selector) {
        var all = lookupAll(selector);
        return all.isEmpty() ? null : all.iterator().next();
    }

    public Set<Node> lookupAll(String selector) {
        var found = new LinkedHashSet<Node>();
        if (selector.length() < 2 || (selector.charAt(0) != '.' && selector.charAt(0) != '#') || selector.indexOf(' ') >= 0)
            throw new IllegalArgumentException("lookup takes one .styleClass or #id here: " + selector);
        collect(web_self(), selector.charAt(0) == '#', selector.substring(1), found);
        return found;
    }

    private static void collect(Node n, boolean byId, String name, Set<Node> into) {
        if (byId ? name.equals(n.getId()) : n.getStyleClass().contains(name)) into.add(n);
        if (n instanceof Parent p) for (var child : p.web_inside()) collect(child, byId, name, into);
    }

    /** The deepest node at or below this one whose element holds the DOM target. */
    public final Node web_deepest(JSObject target) {
        var n = web_self();
        for (var down = true; down;) {
            down = false;
            if (n instanceof Parent p) for (var child : p.web_inside()) if (child.web_element != null && Js.contains(child.web_element, target)) {
                n = child;
                down = true;
                break;
            }
        }
        return n;
    }

    public void toFront() { reorder(true); }
    public void toBack() { reorder(false); }

    private void reorder(boolean front) {
        if (web_owner == null) return;
        var list = web_owner.web_children;
        var node = web_self();
        if (list.get(front ? list.size() - 1 : 0) == node) return;
        var focused = Js.activeElement();
        list.remove(node);
        if (front) list.add(node);
        else list.add(0, node);
        Js.refocus(focused);
    }

    public Point2D localToScene(double x, double y) {
        if (web_element == null) return new Point2D(x, y);
        var r = Js.rect(web_element);
        return new Point2D(r.getX() + x, r.getY() + y);
    }

    public Point2D localToScene(Point2D p) { return localToScene(p.getX(), p.getY()); }
    public Point2D sceneToLocal(Point2D p) { return sceneToLocal(p.getX(), p.getY()); }
    public Bounds localToScene(Bounds b) {
        var at = localToScene(b.getMinX(), b.getMinY());
        return new BoundingBox(at.getX(), at.getY(), b.getWidth(), b.getHeight());
    }

    /** The screen of an app in a page is the browser's window. */
    public Point2D localToScreen(double x, double y) { return localToScene(x, y); }
    public Point2D localToScreen(Point2D p) { return localToScene(p); }
    public Bounds localToScreen(Bounds b) { return localToScene(b); }
    public Point2D screenToLocal(double x, double y) { return sceneToLocal(x, y); }
    public Point2D screenToLocal(Point2D p) { return sceneToLocal(p); }

    public Point2D sceneToLocal(double x, double y) {
        if (web_element == null) return new Point2D(x, y);
        var r = Js.rect(web_element);
        return new Point2D(x - r.getX(), y - r.getY());
    }
}
