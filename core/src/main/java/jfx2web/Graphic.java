package jfx2web;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.InvalidationListener;
import javafx.beans.property.*;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A node that draws itself: shapes, text, images, the canvas. It takes the room its bounds need; in a plain Pane it sits
 * at its own coordinates plus layoutX and layoutY, in a layout pane where the pane puts it, as in JavaFX.
 */
public abstract class Graphic extends Node {
    /** Where the drawn bounds begin and how far they reach, in the node's own coordinates, as of the last drawing. */
    protected double web_originX, web_originY, web_spanX, web_spanY;
    /** The element to draw into; null until the node is shown. */
    protected JSObject web_host;
    /** Who else follows the geometry: a node this one clips. */
    private List<InvalidationListener> watchers;

    @Override public double web_originX() { return web_originX; }
    @Override public double web_originY() { return web_originY; }
    @Override public boolean web_drawsItself() { return true; }
    @Override public double web_measuredWidth() { return web_element == null ? 0 : web_spanX - web_originX; }
    @Override public double web_measuredHeight() { return web_element == null ? 0 : web_spanY - web_originY; }

    /** Draws the node into its host element and records its bounds. */
    protected abstract void web_draw();

    /** x, y, width and height in the node's own coordinates, shown or not. */
    protected abstract double[] web_box();

    /** After anything {@link #draw} depends on has changed; the properties made with {@link #number} and the like call it. */
    protected final void web_redraw() {
        if (watchers != null) for (var watcher : watchers) watcher.invalidated(null);
        if (web_host == null) return;
        web_draw();
        web_retransform();
        web_constrained();
    }

    /** Follows this node's geometry, as a node does that is clipped by it. */
    protected final void web_watch(InvalidationListener watcher, boolean on) {
        if (watchers == null) watchers = new ArrayList<>(1);
        if (on) watchers.add(watcher);
        else watchers.remove(watcher);
    }

    /** A property of this node whose change redraws it. */
    protected final DoubleProperty web_number(String name, double initial) {
        var p = new SimpleDoubleProperty(this, name, initial);
        p.addListener(o -> web_redraw());
        return p;
    }

    protected final <T> ObjectProperty<T> web_value(String name, T initial) {
        var p = new SimpleObjectProperty<T>(this, name, initial);
        p.addListener(o -> web_redraw());
        return p;
    }

    protected final BooleanProperty web_flag(String name, boolean initial) {
        var p = new SimpleBooleanProperty(this, name, initial);
        p.addListener(o -> web_redraw());
        return p;
    }

    protected final <T> ObservableList<T> web_list(ObservableList<T> list) {
        list.addListener((ListChangeListener<T>) c -> web_redraw());
        return list;
    }

    @Override protected String web_naturalDisplay() { return "block"; }

    @Override
    protected MutableElement_I<?> web_render() {
        return span(styleAttr("line-height:0"), Bind.element("graphic", el -> {
            web_host = el;
            web_redraw();
        }));
    }

    public Bounds getLayoutBounds() {
        var b = web_box();
        return new BoundingBox(b[0], b[1], b[2], b[3]);
    }

    /** Here the same as the layout bounds: effects and clips do not count. */
    @Override public Bounds getBoundsInLocal() { return getLayoutBounds(); }

    @Override public void relocate(double x, double y) {
        var b = web_box();
        setLayoutX(x - b[0]);
        setLayoutY(y - b[1]);
    }
}
