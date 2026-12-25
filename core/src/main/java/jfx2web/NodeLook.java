package jfx2web;

import javafx.scene.Cursor;
import javafx.scene.effect.Effect;
import javafx.scene.transform.Transform;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import org.teavm.jso.JSObject;

/** Opacity, transforms, style, effect, cursor and user data. Each property is made when it is first asked for. */
public abstract class NodeLook extends NodeMore {
    private DoubleProperty opacity, rotate, scaleX, scaleY, translateX, translateY;
    DoubleProperty layoutX, layoutY;
    private StringProperty style;
    private ObjectProperty<Effect> effect;
    private ObjectProperty<Cursor> cursor;
    private ObservableMap<Object, Object> properties;
    private Object userData;

    NodeLook() { }

    /** JavaFX's list of transforms, applied in order, live. */
    private Transforms transforms;

    public final javafx.collections.ObservableList<Transform> getTransforms() {
        if (transforms == null) transforms = new Transforms(web_self());
        return transforms.list;
    }

    /** {@link #getTransforms} as one matrix, in this node's own coordinates; rotate, scale and translate are not in it. */
    public final Matrix web_transformMatrix() {
        var all = Matrix.IDENTITY;
        if (transforms != null) for (var each : transforms.list) all = all.times(each.web_matrix());
        return all;
    }

    public final void web_retransform() { if (transforms != null) transforms.apply(); }

    private DoubleProperty number(String name, double initial) { return new SimpleDoubleProperty(this, name, initial); }

    public final DoubleProperty opacityProperty() {
        if (opacity == null) {
            opacity = number("opacity", 1);
            web_mirror(opacity, 1.0, (el, v) -> Dom.style(el, "opacity", String.valueOf(v.doubleValue())));
        }
        return opacity;
    }

    public final DoubleProperty rotateProperty() {
        if (rotate == null) {
            rotate = number("rotate", 0);
            web_mirror(rotate, 0.0, (el, v) -> transform(el, "rotate", v.doubleValue() + "deg"));
        }
        return rotate;
    }

    public final DoubleProperty scaleXProperty() {
        if (scaleX == null) scaleX = scale("scaleX");
        return scaleX;
    }

    public final DoubleProperty scaleYProperty() {
        if (scaleY == null) scaleY = scale("scaleY");
        return scaleY;
    }

    private DoubleProperty scale(String name) {
        var p = number(name, 1);
        web_mirror(p, 1.0, (el, v) -> transform(el, "scale", getScaleX() + " " + getScaleY()));
        return p;
    }

    public final DoubleProperty translateXProperty() {
        if (translateX == null) translateX = translate("translateX");
        return translateX;
    }

    public final DoubleProperty translateYProperty() {
        if (translateY == null) translateY = translate("translateY");
        return translateY;
    }

    private DoubleProperty translate(String name) {
        var p = number(name, 0);
        web_mirror(p, 0.0, (el, v) -> transform(el, "translate", Dom.px(getTranslateX()) + " " + Dom.px(getTranslateY())));
        return p;
    }

    /** CSS applies translate, rotate and scale in JavaFX's order, about the centre; an inline element cannot be transformed. */
    private static void transform(JSObject el, String property, String value) {
        Js.blockIfInline(el);
        Dom.style(el, property, value);
    }

    /** layoutX and layoutY place a child of a plain {@link Pane}; layout panes decide the place themselves, as in JavaFX. */
    public final DoubleProperty layoutXProperty() {
        if (layoutX == null) layoutX = layout("layoutX");
        return layoutX;
    }

    public final DoubleProperty layoutYProperty() {
        if (layoutY == null) layoutY = layout("layoutY");
        return layoutY;
    }

    private DoubleProperty layout(String name) {
        var p = number(name, 0);
        p.addListener((o, was, now) -> web_self().web_constrained());
        return p;
    }

    /** Whether this node's own -fx-base also changes its colours under the mouse and pressed, as a button's does. */
    protected boolean web_baseChangesStates() { return false; }

    /** JavaFX CSS declarations or web CSS; see {@link FxStyle}. */
    /** The style changed: for what a stylesheet cannot reach. */
    protected void web_styled(String style) { }

    public final StringProperty styleProperty() {
        if (style == null) {
            style = new SimpleStringProperty(this, "style", "");
            style.addListener((o, was, now) -> web_styled(now));
            web_mirror(style, "", (el, v) -> Js.inlineStyle(el, FxStyle.css(el, v, web_baseChangesStates())));
        }
        return style;
    }

    public final ObjectProperty<Effect> effectProperty() {
        if (effect == null) {
            effect = new SimpleObjectProperty<>(this, "effect");
            web_mirror(effect.flatMap(e -> e.web_css), null, (el, v) -> Js.effect(el, v));
        }
        return effect;
    }

    public final ObjectProperty<Cursor> cursorProperty() {
        if (cursor == null) {
            cursor = new SimpleObjectProperty<>(this, "cursor");
            web_mirror(cursor, null, (el, v) -> Dom.style(el, "cursor", v == null ? null : v.web_css));
        }
        return cursor;
    }

    public final ObservableMap<Object, Object> getProperties() {
        if (properties == null) properties = FXCollections.observableHashMap();
        return properties;
    }

    public boolean hasProperties() { return properties != null && !properties.isEmpty(); }
    public Object getUserData() { return userData; }
    public void setUserData(Object value) { userData = value; }

    public final double getOpacity() { return opacity == null ? 1 : opacity.get(); }
    public final void setOpacity(double v) { opacityProperty().set(v); }
    public final double getRotate() { return rotate == null ? 0 : rotate.get(); }
    public final void setRotate(double v) { rotateProperty().set(v); }
    public final double getScaleX() { return scaleX == null ? 1 : scaleX.get(); }
    public final void setScaleX(double v) { scaleXProperty().set(v); }
    public final double getScaleY() { return scaleY == null ? 1 : scaleY.get(); }
    public final void setScaleY(double v) { scaleYProperty().set(v); }
    public final double getTranslateX() { return translateX == null ? 0 : translateX.get(); }
    public final void setTranslateX(double v) { translateXProperty().set(v); }
    public final double getTranslateY() { return translateY == null ? 0 : translateY.get(); }
    public final void setTranslateY(double v) { translateYProperty().set(v); }
    public final double getLayoutX() { return layoutX == null ? 0 : layoutX.get(); }
    public final void setLayoutX(double v) { layoutXProperty().set(v); }
    public final double getLayoutY() { return layoutY == null ? 0 : layoutY.get(); }
    public final void setLayoutY(double v) { layoutYProperty().set(v); }
    public final String getStyle() { return style == null ? "" : style.get(); }
    public final void setStyle(String v) { styleProperty().set(v); }
    public final Effect getEffect() { return effect == null ? null : effect.get(); }
    public final void setEffect(Effect v) { effectProperty().set(v); }
    public final Cursor getCursor() { return cursor == null ? null : cursor.get(); }
    public final void setCursor(Cursor v) { cursorProperty().set(v); }
}
