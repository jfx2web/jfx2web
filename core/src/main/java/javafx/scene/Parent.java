package javafx.scene;

import jfx2web.Bind;
import jfx2web.Dom;
import jfx2web.Layouts;
import jfx2web.Live;
import jfx2web.ParentLayout;

import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import luvml.Frags;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A node with children. The DOM follows {@link #getChildren()}: adding, removing or reordering children after it is
 * shown moves only those elements. A subclass of its own places its children like a {@link Group}.
 */
public abstract class Parent extends ParentLayout {
    public final ObservableList<Node> web_children = FXCollections.observableArrayList();

    protected Parent() {
        web_children.addListener((ListChangeListener<Node>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) if (gone.web_owner == this) gone.web_owner = null;
                for (var child : c.getAddedSubList()) child.web_owner = this;
            }
        });
    }

    protected ObservableList<Node> getChildren() { return web_children; }

    public ObservableList<Node> getChildrenUnmodifiable() { return FXCollections.unmodifiableObservableList(web_children); }

    /**
     * CSS sheets (URLs or CSS text) added to the page once this node is shown. They are web CSS and are not limited to
     * this node: JavaFX's -fx- declarations in them have no effect.
     */
    public final ObservableList<String> getStylesheets() {
        if (stylesheets == null) {
            stylesheets = FXCollections.observableArrayList();
            web_whenShown(el -> Scene.web_follow(stylesheets));
        }
        return stylesheets;
    }

    private ObservableList<String> stylesheets;

    @Override
    protected MutableElement_I<?> web_render() {
        web_grouped = true;
        return span(styleAttr("display:block;position:relative"), web_childrenFragment());
    }

    @Override protected String web_naturalDisplay() { return "block"; }

    @Override
    public final List<Node> web_boxChildren() { return web_children; }

    /** Makes a node this one shows outside {@link #getChildren} its own, so that it has a parent and a scene; {@link #inside} has to list it too. */
    protected final void web_hold(Node node) { if (node != null) node.web_owner = this; }

    /** The end of {@link #hold}. */
    protected final void web_letGo(Node node) { if (node != null && node.web_owner == this) node.web_owner = null; }

    /** The nodes right below this one, for lookup and events: the children, and what a control shows besides (a graphic, the rows of a list). */
    public List<? extends Node> web_inside() { return web_children; }

    /** The children as they are now, plus the binding that keeps the element's children in step with the list. */
    protected final Frag_I<?> web_childrenFragment() {
        var now = Frags.frags();
        for (var child : web_children) now.____(child.web_fragment());
        now.____(Bind.element("children", this::follow));
        return now;
    }

    /** Lays one child out in this parent once its element exists, with {@link #set}. */
    protected void web_place(Node child) { if (web_grouped) web_absolutely(child); }

    /** After the children or a child's constraints changed, for a layout that depends on all of them (GridPane's tracks). */
    protected void web_arranged(JSObject box) { }

    /** One CSS property the parent gives a child; null takes back only what the parent set before. For {@link #place}. */
    public final void web_set(Node child, String property, String value) {
        if (child.web_element == null) return;
        if (value != null) child.web_placed.add(property);
        else if (!child.web_placed.remove(property)) return;
        Dom.style(child.web_element, property, value);
    }

    final void web_relayout(Node child) {
        adopt(child);
        if (web_childBox != null) web_arranged(web_childBox);
        requestLayout();
    }

    /** Places every child again, after something {@link #place} depends on has changed. */
    protected final void web_relayoutAll() {
        web_children.forEach(this::adopt);
        if (web_childBox != null) web_arranged(web_childBox);
        requestLayout();
    }

    /** Makes the list hold exactly these, in this order, without detaching the ones that stay where they are. */
    public static void web_sync(ObservableList<Node> list, List<? extends Node> want) {
        list.removeIf(n -> !want.contains(n));
        for (var i = 0; i < want.size(); i++) {
            var node = want.get(i);
            if (i < list.size() && list.get(i) == node) continue;
            list.remove(node);
            list.add(i, node);
        }
    }

    private void adopt(Node child) {
        if (child.container != this) unstyle(child);
        child.container = this;
        web_set(child, "margin", child.web_at.margin == null ? null : child.web_at.margin.css());
        web_place(child);
        if (web_grouped && child.web_element != null) Layouts.onSize(child.web_element, "owner", this::requestLayout);
    }

    private void release(Node child) {
        if (child.container != this || web_children.contains(child)) return;
        unstyle(child);
        child.container = null;
    }

    /** Takes back the CSS properties the last parent set on this child. */
    private static void unstyle(Node child) {
        for (var property : child.web_placed) Dom.style(child.web_element, property, null);
        child.web_placed.clear();
    }

    private void follow(JSObject el) {
        if (Dom.bound(el, "children")) return;
        Dom.markBound(el, "children");
        web_childBox = el;
        web_children.forEach(this::adopt);
        web_arranged(el);
        Layouts.onSize(el, "own", this::requestLayout);
        requestLayout();
        web_children.addListener((ListChangeListener<Node>) c -> {
            while (c.next()) {
                if (c.wasPermutated()) for (var child : web_children) Dom.append(el, child.web_element);
                for (var gone : c.getRemoved()) {
                    Dom.remove(gone.web_element);
                    release(gone);
                }
                if (c.wasAdded()) for (var i = c.getFrom(); i < c.getTo(); i++) {
                    Dom.insert(el, Live.create(web_children.get(i)), i);
                    adopt(web_children.get(i));
                }
            }
            web_arranged(el);
            requestLayout();
        });
    }
}
