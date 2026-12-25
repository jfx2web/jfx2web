package javafx.stage;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.Scene;

/** What a stage and a popup share: whether it is showing, its place and size, and what it tells when it opens and closes. */
public abstract class Window {
    private static final ObservableList<Window> OPEN = FXCollections.observableArrayList();

    public final ReadOnlyBooleanWrapper web_showing = new ReadOnlyBooleanWrapper(this, "showing");
    public final DoubleProperty web_x = new SimpleDoubleProperty(this, "x", Double.NaN), web_y = new SimpleDoubleProperty(this, "y", Double.NaN);
    public final DoubleProperty web_width = new SimpleDoubleProperty(this, "width", Double.NaN), web_height = new SimpleDoubleProperty(this, "height", Double.NaN);
    public final DoubleProperty web_opacity = new SimpleDoubleProperty(this, "opacity", 1);
    private final ObjectProperty<EventHandler<WindowEvent>> onShowing = new SimpleObjectProperty<>(this, "onShowing"), onShown = new SimpleObjectProperty<>(this, "onShown"),
        onHiding = new SimpleObjectProperty<>(this, "onHiding"), onHidden = new SimpleObjectProperty<>(this, "onHidden"), onCloseRequest = new SimpleObjectProperty<>(this, "onCloseRequest");

    /** All that are showing, the first opened first. */
    public static ObservableList<Window> getWindows() { return FXCollections.unmodifiableObservableList(OPEN); }

    /** Shown or gone: the property, and the list of windows. */
    protected final void web_shows(boolean now) {
        if (now) OPEN.add(this); else OPEN.remove(this);
        web_showing.set(now);
    }

    /** Tells the handler of this kind; the answer says whether it consumed it. */
    protected final boolean web_tell(EventType<WindowEvent> type) {
        var to = type == WindowEvent.WINDOW_SHOWING ? onShowing : type == WindowEvent.WINDOW_SHOWN ? onShown : type == WindowEvent.WINDOW_HIDING ? onHiding : type == WindowEvent.WINDOW_HIDDEN ? onHidden : onCloseRequest;
        if (to.get() == null) return false;
        var event = new WindowEvent(this, type);
        to.get().handle(event);
        return event.isConsumed();
    }

    public abstract void hide();
    /** The scene of a stage; a popup has none here. */
    public Scene getScene() { return null; }

    public final ReadOnlyBooleanProperty showingProperty() { return web_showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return web_showing.get(); }
    public double getX() { return web_x.get(); }
    public double getY() { return web_y.get(); }
    public double getWidth() { return web_width.get(); }
    public double getHeight() { return web_height.get(); }
    public final void setX(double value) { web_x.set(value); }
    public final void setY(double value) { web_y.set(value); }
    public final void setWidth(double value) { web_width.set(value); }
    public final void setHeight(double value) { web_height.set(value); }
    /** A stage follows the user's resizing; the others say what was set. */
    public ReadOnlyDoubleProperty widthProperty() { return web_width; }
    public ReadOnlyDoubleProperty heightProperty() { return web_height; }
    public ReadOnlyDoubleProperty xProperty() { return web_x; }
    public ReadOnlyDoubleProperty yProperty() { return web_y; }
    public final DoubleProperty opacityProperty() { return web_opacity; }
    public final double getOpacity() { return web_opacity.get(); }
    public final void setOpacity(double value) { web_opacity.set(value); }
    public final ObjectProperty<EventHandler<WindowEvent>> onShowingProperty() { return onShowing; }
    public final EventHandler<WindowEvent> getOnShowing() { return onShowing.get(); }
    public final void setOnShowing(EventHandler<WindowEvent> value) { onShowing.set(value); }
    public final ObjectProperty<EventHandler<WindowEvent>> onShownProperty() { return onShown; }
    public final EventHandler<WindowEvent> getOnShown() { return onShown.get(); }
    public final void setOnShown(EventHandler<WindowEvent> value) { onShown.set(value); }
    public final ObjectProperty<EventHandler<WindowEvent>> onHidingProperty() { return onHiding; }
    public final EventHandler<WindowEvent> getOnHiding() { return onHiding.get(); }
    public final void setOnHiding(EventHandler<WindowEvent> value) { onHiding.set(value); }
    public final ObjectProperty<EventHandler<WindowEvent>> onHiddenProperty() { return onHidden; }
    public final EventHandler<WindowEvent> getOnHidden() { return onHidden.get(); }
    public final void setOnHidden(EventHandler<WindowEvent> value) { onHidden.set(value); }
    public final ObjectProperty<EventHandler<WindowEvent>> onCloseRequestProperty() { return onCloseRequest; }
    public final EventHandler<WindowEvent> getOnCloseRequest() { return onCloseRequest.get(); }
    public final void setOnCloseRequest(EventHandler<WindowEvent> value) { onCloseRequest.set(value); }
}
