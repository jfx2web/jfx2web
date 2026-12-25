package javafx.stage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Rectangle2D;
import org.teavm.jso.JSBody;

/** The one screen of an app in a page: the browser's window, as large as it is when asked. */
public final class Screen {
    private static final Screen ONE = new Screen();

    private Screen() {}

    public static Screen getPrimary() { return ONE; }
    public static ObservableList<Screen> getScreens() { return FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(ONE)); }
    public static ObservableList<Screen> getScreensForRectangle(double x, double y, double width, double height) { return getScreens(); }
    public static ObservableList<Screen> getScreensForRectangle(Rectangle2D r) { return getScreens(); }

    public Rectangle2D getBounds() { return new Rectangle2D(0, 0, width(), height()); }
    public Rectangle2D getVisualBounds() { return getBounds(); }
    /** A CSS pixel is a 96th of an inch. */
    public double getDpi() { return 96; }
    public double getOutputScaleX() { return scale(); }
    public double getOutputScaleY() { return scale(); }

    @JSBody(script = "return innerWidth;")
    private static native double width();
    @JSBody(script = "return innerHeight;")
    private static native double height();
    @JSBody(script = "return devicePixelRatio;")
    private static native double scale();
}
