package javafx.scene.layout;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import jfx2web.Cells;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import luvx.mutable.MutableElement_I;

/** Children on top of each other, later ones above: a CSS grid with every child in its one cell. */
public class StackPane extends Pane {
    final ObjectProperty<Pos> alignment = new SimpleObjectProperty<>(this, "alignment", Pos.CENTER);

    public StackPane(Node... children) {
        getStyleClass().add("stack-pane");
        alignment.addListener((o, was, now) -> web_relayoutAll());
        getChildren().addAll(children);
    }

    public static void setAlignment(Node child, Pos value) {
        child.web_at.alignment = value;
        child.web_constrained();
    }

    public static void setMargin(Node child, Insets value) {
        child.web_at.margin = value;
        child.web_constrained();
    }

    @Override protected String web_naturalDisplay() { return "grid"; }

    @Override
    protected void web_place(Node child) {
        var pos = child.web_at.alignment != null ? child.web_at.alignment : alignment.get();
        web_set(child, "grid-area", "1 / 1");
        // an effect or opacity lifts an element over its later neighbours unless each is a layer of its own
        web_set(child, "z-index", "0");
        Cells.align(this, child, pos.web_horizontal, pos.web_vertical);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(styleAttr("grid-template-columns:minmax(0,1fr);grid-template-rows:minmax(0,1fr)"), web_childrenFragment());
    }

    public final ObjectProperty<Pos> alignmentProperty() { return alignment; }
    public final Pos getAlignment() { return alignment.get(); }
    public final void setAlignment(Pos value) { alignment.set(value); }
}
