package javafx.scene.layout;

import javafx.scene.Node;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/**
 * Children held at distances from the edges: absolute positions from the anchors. The pane takes no size from its
 * children (give it one, or a parent that stretches it).
 */
public class AnchorPane extends Pane {
    public AnchorPane(Node... children) {
        getStyleClass().add("anchor-pane");
        getChildren().addAll(children);
    }

    public static void setTopAnchor(Node child, Double value) { child.web_at.top = value; child.web_constrained(); }
    public static void setRightAnchor(Node child, Double value) { child.web_at.right = value; child.web_constrained(); }
    public static void setBottomAnchor(Node child, Double value) { child.web_at.bottom = value; child.web_constrained(); }
    public static void setLeftAnchor(Node child, Double value) { child.web_at.left = value; child.web_constrained(); }

    @Override
    protected void web_place(Node child) {
        var at = child.web_at;
        web_set(child, "position", "absolute");
        web_set(child, "top", px(at.top));
        web_set(child, "right", px(at.right));
        web_set(child, "bottom", px(at.bottom));
        web_set(child, "left", px(at.left));
        // inputs and buttons do not stretch between two edges by themselves
        web_set(child, "width", at.left != null && at.right != null ? "calc(100% - " + (at.left + at.right) + "px)" : null);
        web_set(child, "height", at.top != null && at.bottom != null ? "calc(100% - " + (at.top + at.bottom) + "px)" : null);
        web_set(child, "box-sizing", "border-box");
    }

    private static String px(Double value) { return value == null ? null : value + "px"; }

    @Override
    protected MutableElement_I<?> web_render() { return div(styleAttr("position:relative"), web_childrenFragment()); }
}
