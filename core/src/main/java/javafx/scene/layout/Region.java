package javafx.scene.layout;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.BooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Js;
import jfx2web.Layouts;
import jfx2web.RegionLayout;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import luvx.mutable.MutableElement_I;

/**
 * A parent with padding and min, preferred and maximum sizes, mapped to the CSS properties of the same meaning. The
 * browser lays it out; Java measures only what is asked for. A subclass of its own places its children like a
 * {@link Pane}, and can position them in {@link #layoutChildren}.
 */
public class Region extends RegionLayout {
    public static final double USE_COMPUTED_SIZE = -1;
    public static final double USE_PREF_SIZE = Double.NEGATIVE_INFINITY;

    /** Null until set, so that the stylesheet's padding holds. */
    final ObjectProperty<Insets> padding = new SimpleObjectProperty<>(this, "padding");
    final DoubleProperty minWidth = size("minWidth"), prefWidth = size("prefWidth"), maxWidth = size("maxWidth");
    final DoubleProperty minHeight = size("minHeight"), prefHeight = size("prefHeight"), maxHeight = size("maxHeight");

    private ReadOnlyDoubleWrapper width, height;

    public Region() {
        maxWidth.addListener((o, was, now) -> web_constrained());
        maxHeight.addListener((o, was, now) -> web_constrained());
    }

    private DoubleProperty size(String name) { return new SimpleDoubleProperty(this, name, USE_COMPUTED_SIZE); }

    @Override public boolean web_fillsWidth() { return maxWidth.get() == Double.MAX_VALUE || web_absolute && maxWidth.get() == USE_COMPUTED_SIZE; }
    @Override public boolean web_ownWidth() { return web_computedWidth || prefWidth.get() != USE_COMPUTED_SIZE; }
    @Override public boolean web_ownHeight() { return web_computedHeight || prefHeight.get() != USE_COMPUTED_SIZE; }
    @Override public boolean web_fillsHeight() { return maxHeight.get() == Double.MAX_VALUE || web_absolute && maxHeight.get() == USE_COMPUTED_SIZE; }

    @Override
    protected MutableElement_I<?> web_render() {
        web_absolute = true;
        return div(styleAttr("position:relative"), web_childrenFragment());
    }

    @Override protected String web_naturalDisplay() { return null; }

    @Override
    protected void web_place(Node child) { if (web_absolute) web_absolutely(child); }

    @Override
    protected void web_decorate(MutableElement_I<?> el) {
        el.addAttributes(Bind.styleIfSet("box-sizing", new SimpleStringProperty("border-box")),
            Bind.styleIfSet("padding", padding.map(Insets::css)),
            Bind.styleIfSet("width", css(prefWidth, prefWidth)), Bind.styleIfSet("height", css(prefHeight, prefHeight)),
            Bind.styleIfSet("min-width", css(minWidth, prefWidth)), Bind.styleIfSet("min-height", css(minHeight, prefHeight)),
            Bind.styleIfSet("max-width", css(maxWidth, prefWidth)), Bind.styleIfSet("max-height", css(maxHeight, prefHeight)));
    }

    private static javafx.beans.value.ObservableValue<String> css(DoubleProperty size, DoubleProperty pref) {
        return Bindings.createStringBinding(() -> {
            var v = size.get() == USE_PREF_SIZE ? pref.get() : size.get();
            if (v == USE_COMPUTED_SIZE || v == USE_PREF_SIZE) return null;
            if (v == Double.MAX_VALUE) return size == pref ? "100%" : null;
            return v + "px";
        }, size, pref);
    }

    /** The laid-out size, followed from the first time it is asked for (0 until then, and until shown). */
    public final ReadOnlyDoubleProperty widthProperty() { measure(); return width.getReadOnlyProperty(); }
    public final ReadOnlyDoubleProperty heightProperty() { measure(); return height.getReadOnlyProperty(); }
    public final double getWidth() { return web_element != null ? Layouts.width(web_element) : width != null ? width.get() : 0; }
    public final double getHeight() { return web_element != null ? Layouts.height(web_element) : height != null ? height.get() : 0; }

    private void measure() {
        if (width != null) return;
        width = new ReadOnlyDoubleWrapper(this, "width");
        height = new ReadOnlyDoubleWrapper(this, "height");
        web_whenShown(el -> Js.observeSize(el, (w, h) -> {
            width.set(w);
            height.set(h);
        }));
    }

    private ObjectProperty<Background> background;
    private ObjectProperty<Border> border;

    /** Instead of what the stylesheet paints; null gives that back. */
    public final ObjectProperty<Background> backgroundProperty() {
        if (background == null) {
            background = new SimpleObjectProperty<>(this, "background");
            web_mirror(background, null, (el, v) -> { if (v == null) Background.web_clear(el); else v.web_paint(el); });
        }
        return background;
    }
    public final Background getBackground() { return background == null ? null : background.get(); }
    public final void setBackground(Background value) { backgroundProperty().set(value); }

    /** Instead of the stylesheet's border; as in JavaFX it takes room inside the region. */
    public final ObjectProperty<Border> borderProperty() {
        if (border == null) {
            border = new SimpleObjectProperty<>(this, "border");
            web_mirror(border, null, (el, v) -> { if (v == null) Border.web_clear(el); else v.web_paint(el); });
        }
        return border;
    }
    public final Border getBorder() { return border == null ? null : border.get(); }
    public final void setBorder(Border value) { borderProperty().set(value); }

    public void setMinSize(double width, double height) { setMinWidth(width); setMinHeight(height); }
    public void setPrefSize(double width, double height) { setPrefWidth(width); setPrefHeight(height); }
    public void setMaxSize(double width, double height) { setMaxWidth(width); setMaxHeight(height); }

    public final ObjectProperty<Insets> paddingProperty() { return padding; }
    public final Insets getPadding() { return padding.get() == null ? Insets.EMPTY : padding.get(); }
    public final void setPadding(Insets value) { padding.set(value); }
    public final DoubleProperty minWidthProperty() { return minWidth; }
    public final double getMinWidth() { return minWidth.get(); }
    public final void setMinWidth(double value) { minWidth.set(value); }
    public final DoubleProperty prefWidthProperty() { return prefWidth; }
    public final double getPrefWidth() { return prefWidth.get(); }
    public final void setPrefWidth(double value) { prefWidth.set(value); }
    public final DoubleProperty maxWidthProperty() { return maxWidth; }
    public final double getMaxWidth() { return maxWidth.get(); }
    public final void setMaxWidth(double value) { maxWidth.set(value); }
    public final DoubleProperty minHeightProperty() { return minHeight; }
    public final double getMinHeight() { return minHeight.get(); }
    public final void setMinHeight(double value) { minHeight.set(value); }
    public final DoubleProperty prefHeightProperty() { return prefHeight; }
    public final double getPrefHeight() { return prefHeight.get(); }
    public final void setPrefHeight(double value) { prefHeight.set(value); }
    public final DoubleProperty maxHeightProperty() { return maxHeight; }
    public final double getMaxHeight() { return maxHeight.get(); }
    public final void setMaxHeight(double value) { maxHeight.set(value); }

    private BooleanProperty snapToPixel, cacheShape;

    /** Accepted and without effect: the browser puts boxes on whole pixels itself. */
    public final BooleanProperty snapToPixelProperty() { return snapToPixel == null ? snapToPixel = new SimpleBooleanProperty(this, "snapToPixel", true) : snapToPixel; }
    public final boolean isSnapToPixel() { return snapToPixel == null || snapToPixel.get(); }
    public final void setSnapToPixel(boolean value) { snapToPixelProperty().set(value); }
    /** Accepted and without effect. */
    public final BooleanProperty cacheShapeProperty() { return cacheShape == null ? cacheShape = new SimpleBooleanProperty(this, "cacheShape", true) : cacheShape; }
    public final boolean isCacheShape() { return cacheShape == null || cacheShape.get(); }
    public final void setCacheShape(boolean value) { cacheShapeProperty().set(value); }
    protected double snapSpace(double v) { return isSnapToPixel() ? Math.round(v) : v; }
    protected double snapSize(double v) { return isSnapToPixel() ? Math.ceil(v) : v; }
    protected double snapPosition(double v) { return isSnapToPixel() ? Math.round(v) : v; }
}
