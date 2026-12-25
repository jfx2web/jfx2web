package javafx.scene.layout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import jfx2web.Bind;
import jfx2web.Cells;
import jfx2web.Dom;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children in a column, {@code spacing} pixels apart: a CSS flex column. */
public class VBox extends Pane {
    final DoubleProperty spacing = new SimpleDoubleProperty(this, "spacing", 0);
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.TOP_LEFT);
    final BooleanProperty fillWidth = new SimpleBooleanProperty(this, "fillWidth", true);

    public VBox(Node... children) { this(0, children); }

    public VBox(double spacing, Node... children) {
        this.spacing.set(spacing);
        getStyleClass().add("vbox");
        fillWidth.addListener((o, was, now) -> web_relayoutAll());
        getChildren().addAll(children);
    }

    public static void setVgrow(Node child, Priority value) { child.web_grow.set(value); }

    public static void setMargin(Node child, Insets value) {
        child.web_at.margin = value;
        child.web_constrained();
    }

    @Override protected String web_naturalDisplay() { return "flex"; }

    @Override
    protected void web_place(Node child) {
        var wide = fillWidth.get() && Cells.wide(child);
        web_set(child, "align-self", wide ? "stretch" : null);
        Cells.grow(this, child, wide, false);
        web_set(child, "flex-basis", child.web_usualHeight() < 0 ? null : Dom.px(child.web_usualHeight()));
        if (child instanceof Parent group && group.web_grouped) web_set(child, "margin-bottom", group.web_beyond() == 0 ? null : Dom.px(group.web_beyond() + (child.web_at.margin == null ? 0 : child.web_at.margin.getBottom())));
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(styleAttr("flex-direction:column"), Bind.style("gap", Bind.px(spacing)),
            Bind.style("justify-content", alignment.map(p -> p.web_vertical.equals("baseline") ? "flex-start" : p.web_vertical)),
            Bind.style("align-items", alignment.map(p -> p.web_horizontal)), web_childrenFragment());
    }

    public final BooleanProperty fillWidthProperty() { return fillWidth; }
    public final boolean isFillWidth() { return fillWidth.get(); }
    public final void setFillWidth(boolean value) { fillWidth.set(value); }
    public final DoubleProperty spacingProperty() { return spacing; }
    public final double getSpacing() { return spacing.get(); }
    public final void setSpacing(double value) { spacing.set(value); }
    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
