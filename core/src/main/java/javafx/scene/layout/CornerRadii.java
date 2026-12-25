package javafx.scene.layout;

/** How round the four corners are, in pixels or, as percent, in shares of the box (0 to 1). */
public class CornerRadii {
    public static final CornerRadii EMPTY = new CornerRadii(0);
    private final double topLeft, topRight, bottomRight, bottomLeft;
    private final boolean percent;

    public CornerRadii(double all) { this(all, false); }
    public CornerRadii(double all, boolean asPercent) { this(all, all, all, all, asPercent); }
    public CornerRadii(double topLeft, double topRight, double bottomRight, double bottomLeft, boolean asPercent) {
        if (topLeft < 0 || topRight < 0 || bottomRight < 0 || bottomLeft < 0) throw new IllegalArgumentException("No radii value may be < 0");
        this.topLeft = topLeft;
        this.topRight = topRight;
        this.bottomRight = bottomRight;
        this.bottomLeft = bottomLeft;
        percent = asPercent;
    }

    public final double getTopLeftHorizontalRadius() { return topLeft; }
    public final double getTopLeftVerticalRadius() { return topLeft; }
    public final double getTopRightHorizontalRadius() { return topRight; }
    public final double getTopRightVerticalRadius() { return topRight; }
    public final double getBottomRightHorizontalRadius() { return bottomRight; }
    public final double getBottomRightVerticalRadius() { return bottomRight; }
    public final double getBottomLeftHorizontalRadius() { return bottomLeft; }
    public final double getBottomLeftVerticalRadius() { return bottomLeft; }
    public final boolean isUniform() { return topLeft == topRight && topRight == bottomRight && bottomRight == bottomLeft; }

    String web_css() { return one(topLeft) + " " + one(topRight) + " " + one(bottomRight) + " " + one(bottomLeft); }
    private String one(double v) { return percent ? v * 100 + "%" : v + "px"; }
}
