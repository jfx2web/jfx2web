package jfx2web;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * Sizes and bounds as Java code asks for them: measured in the browser, and only when asked. A node that is not shown
 * yet has no size. A Region overrides what is resizable about it.
 */
public abstract class NodeLayout extends NodeBase {
    /** Set by resize: the parent no longer chooses the size. */
    public boolean web_sizedByJava;

    NodeLayout() { }

    /** Where the drawn bounds begin in the node's own coordinates (shapes and groups; 0 for the others). */
    public double web_originX() { return 0; }
    public double web_originY() { return 0; }

    /** Whether it draws itself at a size of its own, which no parent changes: shapes, texts, pictures. */
    public boolean web_drawsItself() { return false; }

    public double web_measuredWidth() {
        return web_element == null ? 0 : Layouts.width(web_element);
    }

    public double web_measuredHeight() {
        return web_element == null ? 0 : Layouts.height(web_element);
    }

    /** Without transforms, clip and effect. */
    public Bounds getLayoutBounds() { return new BoundingBox(web_originX(), web_originY(), web_measuredWidth(), web_measuredHeight()); }

    /** Here the same as the layout bounds: effects and clips do not count. */
    public Bounds getBoundsInLocal() { return getLayoutBounds(); }

    /** Where the node is in its parent, transforms included. */
    public Bounds getBoundsInParent() {
        var self = web_self();
        if (web_element == null) return new BoundingBox(self.getLayoutX() + web_originX(), self.getLayoutY() + web_originY(), 0, 0);
        var mine = Js.rect(web_element);
        var up = web_owner;
        if (up == null || up.web_element == null) return new BoundingBox(mine.getX(), mine.getY(), mine.getWidth(), mine.getHeight());
        var from = Js.rect(up.web_element);
        return new BoundingBox(mine.getX() - from.getX() + up.web_originX(), mine.getY() - from.getY() + up.web_originY(), mine.getWidth(), mine.getHeight());
    }

    public boolean isResizable() { return false; }

    /** Only a resizable node changes: a Region. */
    public void resize(double width, double height) { }

    /** Back to the preferred size. */
    public void autosize() { }

    public void relocate(double x, double y) {
        var self = web_self();
        var bounds = getLayoutBounds();
        self.setLayoutX(x - bounds.getMinX());
        self.setLayoutY(y - bounds.getMinY());
    }

    public void resizeRelocate(double x, double y, double width, double height) {
        resize(width, height);
        relocate(x, y);
    }

    public double prefWidth(double height) { return web_measuredWidth(); }
    public double prefHeight(double width) { return web_measuredHeight(); }
    public double minWidth(double height) { return prefWidth(height); }
    public double minHeight(double width) { return prefHeight(width); }
    public double maxWidth(double height) { return prefWidth(height); }
    public double maxHeight(double width) { return prefHeight(width); }

    /** Disabled itself or by a parent. */
    public final boolean isDisabled() {
        for (var n = web_self(); n != null; n = n.getParent()) if (n.isDisable()) return true;
        return false;
    }
}
