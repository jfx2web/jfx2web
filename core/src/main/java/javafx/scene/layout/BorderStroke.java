package javafx.scene.layout;

import javafx.geometry.Insets;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/** One line around a region: its paint, style, corners and widths, for all sides or for each. */
public class BorderStroke {
    public static final BorderWidths THIN = new BorderWidths(1), MEDIUM = new BorderWidths(3), THICK = new BorderWidths(5), DEFAULT_WIDTHS = THIN;
    final Paint[] paints;
    final BorderStrokeStyle[] styles;
    final CornerRadii radii;
    final BorderWidths widths;
    private final Insets insets;

    public BorderStroke(Paint stroke, BorderStrokeStyle style, CornerRadii radii, BorderWidths widths) { this(stroke, style, radii, widths, null); }
    public BorderStroke(Paint stroke, BorderStrokeStyle style, CornerRadii radii, BorderWidths widths, Insets insets) { this(stroke, stroke, stroke, stroke, style, style, style, style, radii, widths, insets); }
    public BorderStroke(Paint top, Paint right, Paint bottom, Paint left, BorderStrokeStyle topStyle, BorderStrokeStyle rightStyle, BorderStrokeStyle bottomStyle, BorderStrokeStyle leftStyle, CornerRadii radii, BorderWidths widths, Insets insets) {
        paints = new Paint[] {top == null ? Color.BLACK : top, right == null ? top : right, bottom == null ? top : bottom, left == null ? right : left};
        styles = new BorderStrokeStyle[] {topStyle == null ? BorderStrokeStyle.NONE : topStyle, rightStyle == null ? topStyle : rightStyle, bottomStyle == null ? topStyle : bottomStyle, leftStyle == null ? rightStyle : leftStyle};
        this.radii = radii == null ? CornerRadii.EMPTY : radii;
        this.widths = widths == null ? DEFAULT_WIDTHS : widths;
        this.insets = insets == null ? Insets.EMPTY : insets;
    }

    public final Paint getTopStroke() { return paints[0]; }
    public final Paint getRightStroke() { return paints[1]; }
    public final Paint getBottomStroke() { return paints[2]; }
    public final Paint getLeftStroke() { return paints[3]; }
    public final CornerRadii getRadii() { return radii; }
    public final BorderWidths getWidths() { return widths; }
    public final Insets getInsets() { return insets; }
}
