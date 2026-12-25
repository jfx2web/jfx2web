package javafx.stage;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/** A window without a frame that belongs to what it was opened from. */
public abstract class PopupWindow extends Window {
    private final BooleanProperty autoHide = new SimpleBooleanProperty(this, "autoHide");

    /** A press outside closes it. */
    public final BooleanProperty autoHideProperty() { return autoHide; }
    public final boolean isAutoHide() { return autoHide.get(); }
    public final void setAutoHide(boolean value) { autoHide.set(value); }
}
