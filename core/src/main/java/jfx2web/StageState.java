package jfx2web;

import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A stage's properties. The page's stage cannot be moved, sized, resized by the user, iconified or made translucent: on
 * it those are kept and without effect.
 */
public abstract class StageState extends Window {
    public final StringProperty web_title = new SimpleStringProperty(this, "title");
    public final BooleanProperty web_resizable = new SimpleBooleanProperty(this, "resizable", true);
    public final BooleanProperty web_fullScreen = new SimpleBooleanProperty(this, "fullScreen");
    public final BooleanProperty web_iconified = new SimpleBooleanProperty(this, "iconified");
    public final ObservableList<Image> web_icons = FXCollections.observableArrayList();
    public final StageStyle web_style;
    public Scene web_scene;
    public Modality web_modality = Modality.NONE;
    private Window owner;

    public StageState(StageStyle style) { this.web_style = style; }

    public final boolean web_decorated() { return web_style != StageStyle.UNDECORATED && web_style != StageStyle.TRANSPARENT; }

    @Override public final Scene getScene() { return web_scene; }
    public final StringProperty titleProperty() { return web_title; }
    public final String getTitle() { return web_title.get(); }
    public final void setTitle(String value) { web_title.set(value); }
    public final void initModality(Modality value) { web_modality = value; }
    public final Modality getModality() { return web_modality; }
    /** Kept: a window in the page is always above it. */
    public final void initOwner(Window value) { owner = value; }
    public final Window getOwner() { return owner; }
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
}
