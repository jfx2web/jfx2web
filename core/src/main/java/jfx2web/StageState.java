package jfx2web;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;

/**
 * A stage's properties. The page's stage cannot be moved, sized, resized by the user, iconified or made translucent: on
 * it those are kept and without effect.
 */
public abstract class StageState {
    public final StringProperty web_title = new SimpleStringProperty(this, "title");
    public final ReadOnlyBooleanWrapper web_showing = new ReadOnlyBooleanWrapper(this, "showing");
    public final DoubleProperty web_x = new SimpleDoubleProperty(this, "x", Double.NaN), web_y = new SimpleDoubleProperty(this, "y", Double.NaN);
    public final DoubleProperty web_width = new SimpleDoubleProperty(this, "width", Double.NaN), web_height = new SimpleDoubleProperty(this, "height", Double.NaN);
    public final DoubleProperty web_opacity = new SimpleDoubleProperty(this, "opacity", 1);
    public final BooleanProperty web_resizable = new SimpleBooleanProperty(this, "resizable", true);
    public final BooleanProperty web_fullScreen = new SimpleBooleanProperty(this, "fullScreen");
    public final BooleanProperty web_iconified = new SimpleBooleanProperty(this, "iconified");
    public final ObservableList<Image> web_icons = FXCollections.observableArrayList();
    public final StageStyle web_style;
    public Scene web_scene;
    public Modality web_modality = Modality.NONE;
    private StageState owner;
    public EventHandler<WindowEvent> web_onShown, web_onHiding, web_onHidden, web_onCloseRequest;

    public StageState(StageStyle style) { this.web_style = style; }

    public final boolean web_decorated() { return web_style != StageStyle.UNDECORATED && web_style != StageStyle.TRANSPARENT; }

    public final Scene getScene() { return web_scene; }
    public final ReadOnlyBooleanProperty showingProperty() { return web_showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return web_showing.get(); }
    public final StringProperty titleProperty() { return web_title; }
    public final String getTitle() { return web_title.get(); }
    public final void setTitle(String value) { web_title.set(value); }
    public final void initModality(Modality value) { web_modality = value; }
    /** Kept: a window in the page is always above it. */
    public final void initOwner(StageState value) { owner = value; }
    public final void setX(double value) { web_x.set(value); }
    public final void setY(double value) { web_y.set(value); }
    public final void setWidth(double value) { web_width.set(value); }
    public final void setHeight(double value) { web_height.set(value); }
    public final DoubleProperty opacityProperty() { return web_opacity; }
    public final double getOpacity() { return web_opacity.get(); }
    public final void setOpacity(double value) { web_opacity.set(value); }
    public final BooleanProperty resizableProperty() { return web_resizable; }
    public final boolean isResizable() { return web_resizable.get(); }
    public final void setResizable(boolean value) { web_resizable.set(value); }
    /** The browser allows it only from a click or key press. */
    public final void setFullScreen(boolean value) { web_fullScreen.set(value); }
    public final boolean isFullScreen() { return web_fullScreen.get(); }
    public final ReadOnlyBooleanProperty fullScreenProperty() { return web_fullScreen; }
    public final void setIconified(boolean value) { web_iconified.set(value); }
    public final boolean isIconified() { return web_iconified.get(); }
    /** The first is the page's icon; a window in the page shows none. */
    public final ObservableList<Image> getIcons() { return web_icons; }
    public final void setOnShown(EventHandler<WindowEvent> h) { web_onShown = h; }
    public final void setOnHiding(EventHandler<WindowEvent> h) { web_onHiding = h; }
    public final void setOnHidden(EventHandler<WindowEvent> h) { web_onHidden = h; }
    public final void setOnCloseRequest(EventHandler<WindowEvent> h) { web_onCloseRequest = h; }
}
