package javafx.geometry;

/** A box in CSS pixels. Depth is always 0 here: a page is flat. */
public abstract class Bounds {
    private final double minX, minY, width, height;

    protected Bounds(double minX, double minY, double minZ, double width, double height, double depth) {
        this.minX = minX;
        this.minY = minY;
        this.width = width;
        this.height = height;
    }

    public final double getMinX() { return minX; }
    public final double getMinY() { return minY; }
    public final double getMinZ() { return 0; }
    public final double getWidth() { return width; }
    public final double getHeight() { return height; }
    public final double getDepth() { return 0; }
    public final double getMaxX() { return minX + width; }
    public final double getMaxY() { return minY + height; }
    public final double getMaxZ() { return 0; }
    public final double getCenterX() { return minX + width / 2; }
    public final double getCenterY() { return minY + height / 2; }
    public final double getCenterZ() { return 0; }
    public abstract boolean isEmpty();
    public abstract boolean contains(Point2D p);
    public abstract boolean contains(double x, double y);
    public abstract boolean contains(Bounds b);
    public abstract boolean contains(double x, double y, double w, double h);
    public abstract boolean intersects(Bounds b);
    public abstract boolean intersects(double x, double y, double w, double h);
}
