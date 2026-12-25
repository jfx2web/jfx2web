package javafx.scene;

import javafx.geometry.Point2D;
import javafx.geometry.Bounds;
import javafx.geometry.BoundingBox;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.BooleanProperty;
import javafx.scene.layout.Priority;
import jfx2web.Bind;
import jfx2web.Constraints;
import jfx2web.Dispatcher;
import jfx2web.Dom;
import jfx2web.Handlers;
import jfx2web.NodeDragEvents;
import jfx2web.NodeStates;

import java.util.HashSet;
import java.util.Set;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventDispatchChain;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;

/**
 * A node of the scene: JavaFX-style properties outside, a luvml element inside. The element is built once, when the
 * node is first shown, and its bindings keep it current: id, style classes, disable, visible (hidden but keeping its
 * room, as in JavaFX) and managed (false takes it out of the layout) on every node.
 */
public abstract class Node extends NodeStates implements NodeDragEvents {
    final StringProperty id = new SimpleStringProperty(this, "id");
    final BooleanProperty disable = new SimpleBooleanProperty(this, "disable", false);
    final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    final BooleanProperty managed = new SimpleBooleanProperty(this, "managed", true);
    public final ObjectProperty<Priority> web_grow = new SimpleObjectProperty<>(this, "grow");
    final ObservableList<String> styleClass = FXCollections.observableArrayList();
    private Handlers handlers;
    /** The parent that laid this node out, what it wants from that parent, and the CSS properties the parent set on it. */
    Parent container;
    public final Constraints web_at = new Constraints();
    public final Set<String> web_placed = new HashSet<>();
    /** Where a parent that places its children itself put this one last. */
    public double web_placedLeft, web_placedTop;
    private Frag_I<?> built;

    /** The luvml element of this node, built once. */
    protected abstract MutableElement_I<?> web_render();

    /** Whether a VBox stretches this node to its width, as JavaFX does with a node whose maximum width is unbounded (panes, text inputs, lists). */
    public boolean web_fillsWidth() { return false; }

    /** Whether an HBox stretches this node to its height (panes, text areas, lists). */
    public boolean web_fillsHeight() { return false; }

    /** The height JavaFX prefers for this kind of node whatever is in it, for a column that has to divide its height; -1 for none. */
    public double web_usualHeight() { return -1; }

    /** Whether the element has a width of its own (a preferred one, an input's), which a stretching parent has to overrule. */
    public boolean web_ownWidth() { return false; }
    public boolean web_ownHeight() { return false; }

    /** The CSS display of the element while it is managed; null for the element's own. */
    protected String web_naturalDisplay() { return null; }

    public final Frag_I<?> web_fragment() {
        if (built == null) {
            var classes = Bindings.createStringBinding(() -> styleClass.isEmpty() ? null : String.join(" ", styleClass), styleClass);
            var built0 = web_render();
            built = built0.addAttributes(Bind.attr("id", id), Bind.attr("class", classes), Bind.disabled(disable), Bind.pseudoClass("disabled", disable),
                Bind.style("visibility", visible.map(v -> v ? null : "hidden")),
                Bind.style("display", Bindings.createStringBinding(() -> managed.get() ? web_naturalDisplay() : "none", managed)),
                Bind.styleIfSet("flex-grow", web_grow.map(p -> p == Priority.ALWAYS ? "1" : null)),
                Bind.element("node", this::web_attached));
            web_decorate(built0);
        }
        return built;
    }

    /** Adds what a base class binds on every element of its kind (Region: padding and sizes). */
    protected void web_decorate(MutableElement_I<?> el) { }

    /** A layout constraint of this node changed: its parent lays it out again. */
    public void web_constrained() { if (container != null) container.web_relayout(this); }

    @Override
    public final Handlers web_handlers() {
        if (handlers == null) handlers = new Handlers(this, web_self(), this::web_whenShown);
        return handlers;
    }

    /** For {@link Event#fireEvent}: filters from the root down, then handlers from this node up. */
    @Override
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain tail) {
        for (Node n = web_self(); n != null; n = n.getParent()) if (n.web_handlers() != null) tail = tail.prepend(new Dispatcher(n.web_handlers()));
        return tail;
    }

    public final void fireEvent(Event event) { Event.fireEvent(this, event); }

    public void requestFocus() { if (web_element != null) Dom.focus(web_element); }

    public final StringProperty idProperty() { return id; }
    public final String getId() { return id.get(); }
    public final void setId(String value) { id.set(value); }
    public final BooleanProperty disableProperty() { return disable; }
    public final boolean isDisable() { return disable.get(); }
    public final void setDisable(boolean value) { disable.set(value); }
    public final BooleanProperty visibleProperty() { return visible; }
    public final boolean isVisible() { return visible.get(); }
    public final void setVisible(boolean value) { visible.set(value); }
    public final BooleanProperty managedProperty() { return managed; }
    public final boolean isManaged() { return managed.get(); }
    public final void setManaged(boolean value) { managed.set(value); }
    public final ObservableList<String> getStyleClass() { return styleClass; }

    private BooleanProperty pickOnBounds;
    private DoubleProperty viewOrder;

    /** Accepted and without effect: the browser finds what is under the mouse by its own rules. */
    public final BooleanProperty pickOnBoundsProperty() { return pickOnBounds == null ? pickOnBounds = new SimpleBooleanProperty(this, "pickOnBounds") : pickOnBounds; }
    public final boolean isPickOnBounds() { return pickOnBounds != null && pickOnBounds.get(); }
    public final void setPickOnBounds(boolean value) { pickOnBoundsProperty().set(value); }

    /** Among its siblings: a lower one is drawn above a higher one. */
    public final DoubleProperty viewOrderProperty() {
        if (viewOrder == null) {
            viewOrder = new SimpleDoubleProperty(this, "viewOrder");
            web_mirror(viewOrder, 0.0, (el, v) -> Dom.style(el, "z-index", String.valueOf(-Math.round(v.doubleValue()))));
        }
        return viewOrder;
    }
    public final double getViewOrder() { return viewOrder == null ? 0 : viewOrder.get(); }
    public final void setViewOrder(double value) { viewOrderProperty().set(value); }

    /** By the node's box: a round shape counts with its corners. */
    public boolean contains(double x, double y) { return getLayoutBounds().contains(x, y); }
    public boolean contains(Point2D p) { return contains(p.getX(), p.getY()); }
    public boolean intersects(double x, double y, double width, double height) { return getLayoutBounds().intersects(x, y, width, height); }
    public boolean intersects(Bounds b) { return getLayoutBounds().intersects(b); }

    public Bounds sceneToLocal(Bounds b) {
        var at = sceneToLocal(b.getMinX(), b.getMinY());
        return new BoundingBox(at.getX(), at.getY(), b.getWidth(), b.getHeight());
    }
    public Bounds screenToLocal(Bounds b) { return sceneToLocal(b); }
    public Point2D localToParent(double x, double y) { return new Point2D(x + parentX(), y + parentY()); }
    public Point2D localToParent(Point2D p) { return localToParent(p.getX(), p.getY()); }
    public Bounds localToParent(Bounds b) { return new BoundingBox(b.getMinX() + parentX(), b.getMinY() + parentY(), b.getWidth(), b.getHeight()); }
    public Point2D parentToLocal(double x, double y) { return new Point2D(x - parentX(), y - parentY()); }
    public Point2D parentToLocal(Point2D p) { return parentToLocal(p.getX(), p.getY()); }
    public Bounds parentToLocal(Bounds b) { return new BoundingBox(b.getMinX() - parentX(), b.getMinY() - parentY(), b.getWidth(), b.getHeight()); }
    private double parentX() { return getBoundsInParent().getMinX() - getLayoutBounds().getMinX(); }
    private double parentY() { return getBoundsInParent().getMinY() - getLayoutBounds().getMinY(); }
}
