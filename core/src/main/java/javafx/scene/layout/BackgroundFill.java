package javafx.scene.layout;

import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/** One layer of a {@link Background}. */
public final class BackgroundFill {
    final Paint fill;
    final CornerRadii radii;
    final Insets insets;

    public BackgroundFill(Paint fill, CornerRadii radii, Insets insets) {
        this.fill = fill == null ? Color.TRANSPARENT : fill;
        this.radii = radii == null ? CornerRadii.EMPTY : radii;
        this.insets = insets == null ? Insets.EMPTY : insets;
    }

    public final Paint getFill() { return fill; }
    public final CornerRadii getRadii() { return radii; }
    public final Insets getInsets() { return insets; }
}
