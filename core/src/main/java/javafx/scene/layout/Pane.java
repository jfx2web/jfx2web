package javafx.scene.layout;

import javafx.scene.Node;

import javafx.collections.ObservableList;
import luvx.mutable.MutableElement_I;

/** A parent whose children list is public, as in JavaFX's Pane. By itself it puts each child at its layoutX and layoutY. */
public class Pane extends Region {
    public Pane(Node... nodes) { web_children.addAll(nodes); }

    @Override public boolean web_fillsWidth() { return true; }
    @Override public boolean web_fillsHeight() { return true; }
    @Override public ObservableList<Node> getChildren() { return web_children; }

    /** The layout panes render their own element and place children their way; this class's own is a Region's. */
    @Override
    protected MutableElement_I<?> web_render() {
        getStyleClass().add("pane");
        return super.web_render();
    }
}
