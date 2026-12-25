package jfx2web;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Region;

import java.util.List;
import org.teavm.jso.JSObject;

/**
 * Layout done in Java, for a node that asks for it: a group's size from its children, and a subclass's own
 * {@link #layoutChildren} and computed sizes. It runs after the node is shown, when its size or its children change.
 * The browser lays everything else out, so for the library's own panes these methods do nothing and measure nothing.
 */
public abstract class ParentLayout extends Node {
    /** What the computed sizes answer while asking whether a subclass has its own. */
    public static final double web_PROBE = -123456.25;

    public JSObject web_childBox;
    /** A group: the children are at their own coordinates, and the size is what they cover. */
    public boolean web_grouped;
    /** The children are at their layoutX and layoutY (a Pane, a Region). */
    public boolean web_absolute;
    /** Where a group's bounds begin. */
    private double groupX, groupY, groupWidth, groupHeight;
    /** A subclass's computeMaxWidth and computeMaxHeight, where it has them. */
    public double web_limitWidth = Double.MAX_VALUE, web_limitHeight = Double.MAX_VALUE;
    public boolean web_probing;
    /** Its size is what computePrefWidth and computePrefHeight say. */
    public boolean web_computedWidth, web_computedHeight;
    private boolean requested, laying, autoSize = true;

    public ParentLayout() { }

    public abstract List<Node> web_boxChildren();

    /** JavaFX's hook: positions and sizes the children. The browser has already done the usual layout, so this does nothing. */
    protected void layoutChildren() { }

    /** Lays out again after the current event. */
    public void requestLayout() {
        if (web_childBox == null || requested || laying) return;
        requested = true;
        Layouts.soon(() -> { if (requested) layout(); });
    }

    /** Lays out now, if shown. */
    public final void layout() {
        requested = false;
        if (web_childBox == null || laying) return;
        laying = true;
        try {
            if (web_grouped) fit();
            layoutChildren();
            if (web_element != null && (Object) this instanceof Region region) computedSize(region);
            if (web_absolute && web_element != null) reach();
        } finally {
            laying = false;
        }
    }

    public final void setAutoSizeChildren(boolean value) { autoSize = value; requestLayout(); }
    public final boolean isAutoSizeChildren() { return autoSize; }

    final protected void web_absolutely(Node child) {
        var parent = (Parent) (Object) this;
        double left = child.getLayoutX() + child.web_originX() - groupX, top = child.getLayoutY() + child.web_originY() - groupY;
        // laid out again, most children are where they were
        if (left != child.web_placedLeft || top != child.web_placedTop || !child.web_placed.contains("position")) {
            parent.web_set(child, "position", "absolute");
            parent.web_set(child, "left", Dom.px(left));
            parent.web_set(child, "top", Dom.px(top));
            if (child.web_element != null) {
                child.web_placedLeft = left;
                child.web_placedTop = top;
            }
        }
        // an absolute element in a narrow box would wrap its text; JavaFX gives a child its preferred width
        if (!autoSize || child.web_sizedByJava || child.web_drawsItself()) return;
        if (!((Object) child instanceof Region r)) {
            // a group has set its own size
            if (!((Object) child instanceof Parent)) parent.web_set(child, "width", "max-content");
            return;
        }
        if (r.getPrefWidth() == Region.USE_COMPUTED_SIZE) parent.web_set(child, "width", "max-content");
        // "100%" would be of this box, which may have no size of its own
        if (r.getMaxWidth() == Region.USE_COMPUTED_SIZE) parent.web_set(child, "max-width", "none");
    }

    /** The union of the visible children's bounds, translations, scales and rotations included. */
    private void fit() {
        double left = Double.MAX_VALUE, top = Double.MAX_VALUE, right = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var child : web_boxChildren()) {
            if (child.web_element == null || !child.isVisible() || !child.isManaged()) continue;
            double w = child.web_measuredWidth(), h = child.web_measuredHeight();
            var turn = Math.toRadians(child.getRotate());
            double ox = child.web_originX(), oy = child.web_originY();
            if (child.getClip() != null) {
                // only what the clip leaves counts
                var clip = child.getClip();
                var cut = clip.getLayoutBounds();
                double cx = clip.getLayoutX() + clip.getTranslateX() + cut.getMinX(), cy = clip.getLayoutY() + clip.getTranslateY() + cut.getMinY();
                double x1 = Math.min(ox + w, cx + cut.getWidth()), y1 = Math.min(oy + h, cy + cut.getHeight());
                ox = Math.max(ox, cx);
                oy = Math.max(oy, cy);
                w = Math.max(0, x1 - ox);
                h = Math.max(0, y1 - oy);
            }
            if (child.getEffect() != null) h += child.getEffect().web_below(h);
            double sw = w * Math.abs(child.getScaleX()), sh = h * Math.abs(child.getScaleY());
            var wide = sw * Math.abs(Math.cos(turn)) + sh * Math.abs(Math.sin(turn));
            var high = sw * Math.abs(Math.sin(turn)) + sh * Math.abs(Math.cos(turn));
            var x = child.getLayoutX() + ox + child.getTranslateX() + (w - wide) / 2;
            var y = child.getLayoutY() + oy + child.getTranslateY() + (h - high) / 2;
            left = Math.min(left, x);
            top = Math.min(top, y);
            right = Math.max(right, x + wide);
            bottom = Math.max(bottom, y + high);
        }
        if (right < left) left = top = right = bottom = 0;
        var moved = left != groupX || top != groupY || right - left != groupWidth || bottom - top != groupHeight;
        groupX = left;
        groupY = top;
        groupWidth = right - left;
        groupHeight = bottom - top;
        for (var child : web_boxChildren()) web_absolutely(child);
        if (!moved) return;
        Dom.style(web_childBox, "width", Dom.px(groupWidth));
        Dom.style(web_childBox, "height", Dom.px(groupHeight));
        web_self().web_retransform();
        web_constrained();
    }

    /**
     * What a column gives a group more (or less, below 0) than the height it covers. JavaFX asks a group's children for their
     * preferred heights, from the group's own origin and without their effects and transforms, and lets the rest hang over.
     */
    public final double web_beyond() {
        double top = 0, bottom = 0;
        for (var child : web_boxChildren()) {
            if (child.web_element == null || !child.isManaged()) continue;
            var y = child.getLayoutBounds().getMinY() + child.getLayoutY();
            top = Math.min(top, y);
            bottom = Math.max(bottom, y + child.prefHeight(-1));
        }
        return bottom - top - groupHeight;
    }

    @Override public double web_originX() { return web_grouped ? groupX : 0; }
    @Override public double web_originY() { return web_grouped ? groupY : 0; }

    @Override
    public Bounds getLayoutBounds() {
        if (!web_grouped) return super.getLayoutBounds();
        layout();
        return new BoundingBox(groupX, groupY, groupWidth, groupHeight);
    }

    /** JavaFX's preferred size of a plain pane reaches its furthest child: kept as its least size. */
    private void reach() {
        double width = 0, height = 0;
        for (var child : web_boxChildren()) {
            if (child.web_element == null || !child.web_placed.contains("position") || !child.isManaged() || child.web_sizedByJava) continue;
            width = Math.max(width, child.getLayoutX() + child.web_originX() + child.web_measuredWidth());
            height = Math.max(height, child.getLayoutY() + child.web_originY() + child.web_measuredHeight());
        }
        if (!((Object) this instanceof Region r)) return;
        if (width > 0 && open(r.getMinWidth(), r.getPrefWidth()) && !web_sizedByJava) Dom.style(web_element, "min-width", Dom.px(width));
        if (height > 0 && open(r.getMinHeight(), r.getPrefHeight()) && !web_sizedByJava) Dom.style(web_element, "min-height", Dom.px(height));
    }

    /** Whether the content decides: no preferred size, and no least size but the preferred one. */
    private static boolean open(double min, double pref) { return pref == Region.USE_COMPUTED_SIZE && (min == Region.USE_COMPUTED_SIZE || min == Region.USE_PREF_SIZE); }

    /** A subclass's computePrefWidth and computePrefHeight, where it has them, give the element its size. */
    private void computedSize(Region region) {
        if (web_sizedByJava) return;
        web_probing = true;
        var width = computePrefWidth(-1);
        var height = computePrefHeight(-1);
        var most = region.computeMaxWidth(-1);
        var highest = region.computeMaxHeight(-1);
        web_probing = false;
        if (most != web_PROBE) most = region.computeMaxWidth(-1);
        if (highest != web_PROBE) highest = region.computeMaxHeight(-1);
        limits(most == web_PROBE || most < 0 ? Double.MAX_VALUE : most, highest == web_PROBE || highest < 0 ? Double.MAX_VALUE : highest);
        if (width != web_PROBE != web_computedWidth || height != web_PROBE != web_computedHeight) {
            web_computedWidth = width != web_PROBE;
            web_computedHeight = height != web_PROBE;
            web_constrained();
        }
        if (width != web_PROBE && region.getPrefWidth() == Region.USE_COMPUTED_SIZE) Dom.style(web_element, "width", computePrefWidth(-1) + "px");
        if (height != web_PROBE && region.getPrefHeight() == Region.USE_COMPUTED_SIZE) Dom.style(web_element, "height", computePrefHeight(-1) + "px");
    }

    private void limits(double width, double height) {
        if (width == web_limitWidth && height == web_limitHeight) return;
        web_limitWidth = width;
        web_limitHeight = height;
        web_constrained();
    }

    protected double computePrefWidth(double height) { return web_probing ? web_PROBE : contentWidth(); }
    protected double computePrefHeight(double width) { return web_probing ? web_PROBE : contentHeight(); }
    protected double computeMinWidth(double height) { return 0; }
    protected double computeMinHeight(double width) { return 0; }

    private double contentWidth() {
        if (web_grouped) return getLayoutBounds().getWidth();
        if (web_element == null) return 0;
        if (!web_absolute) return Layouts.natural(web_element, "width");
        double width = 0;
        for (var child : web_boxChildren()) if (child.isManaged()) width = Math.max(width, child.getLayoutX() + child.web_originX() + child.prefWidth(-1));
        return width;
    }

    private double contentHeight() {
        if (web_grouped) return getLayoutBounds().getHeight();
        if (web_element == null) return 0;
        if (!web_absolute) return Layouts.natural(web_element, "height");
        double height = 0;
        for (var child : web_boxChildren()) if (child.isManaged()) height = Math.max(height, child.getLayoutY() + child.web_originY() + child.prefHeight(-1));
        return height;
    }
}
