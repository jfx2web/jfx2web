package javafx.scene.layout;

/** How wide the four sides of a border are, in pixels. */
public final class BorderWidths {
    public static final BorderWidths DEFAULT = new BorderWidths(1), EMPTY = new BorderWidths(0), FULL = new BorderWidths(1);
    final double top, right, bottom, left;

    public BorderWidths(double all) { this(all, all, all, all); }
    public BorderWidths(double top, double right, double bottom, double left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    public final double getTop() { return top; }
    public final double getRight() { return right; }
    public final double getBottom() { return bottom; }
    public final double getLeft() { return left; }
}
