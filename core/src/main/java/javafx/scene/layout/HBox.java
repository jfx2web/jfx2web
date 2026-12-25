package javafx.scene.layout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Cells;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children in a row, {@code spacing} pixels apart: a CSS flex row. */
public class HBox extends Pane {
    final DoubleProperty spacing = new SimpleDoubleProperty(this, "spacing", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);
    final BooleanProperty fillHeight = new SimpleBooleanProperty(this, "fillHeight", true);

    public HBox(Node... children) { this(0, children); }

    public HBox(double spacing, Node... children) {
        this.spacing.set(spacing);
        getStyleClass().add("hbox");
        fillHeight.addListener((o, was, now) -> web_relayoutAll());
        getChildren().addAll(children);
    }

    public static void setHgrow(Node child, Priority value) { child.web_grow.set(value); }

    public static void setMargin(Node child, Insets value) {
        child.web_at.margin = value;
        child.web_constrained();
    }

    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected void web_place(Node child) {
        var high = fillHeight.get() && Cells.high(child);
        web_set(child, "align-self", high ? "stretch" : null);
        Cells.grow(this, child, false, high);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(styleAttr("flex-direction:row"), Bind.style("gap", Bind.px(spacing)),
            Bind.style("align-items", alignment.map(p -> p.web_vertical)), Bind.style("justify-content", alignment.map(p -> p.web_horizontal)),
            web_childrenFragment());
    }

    public final BooleanProperty fillHeightProperty() { return fillHeight; }
    public final boolean isFillHeight() { return fillHeight.get(); }
    public final void setFillHeight(boolean value) { fillHeight.set(value); }
    public final DoubleProperty spacingProperty() { return spacing; }
    public final double getSpacing() { return spacing.get(); }
    public final void setSpacing(double value) { spacing.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
