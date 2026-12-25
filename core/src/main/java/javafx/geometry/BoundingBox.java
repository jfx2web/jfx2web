package javafx.geometry;

/** The one kind of {@link Bounds}. A box of negative width or height is empty and meets nothing. */
public class BoundingBox extends Bounds {
    public BoundingBox(double minX, double minY, double width, double height) { this(minX, minY, 0, width, height, 0); }
    public BoundingBox(double minX, double minY, double minZ, double width, double height, double depth) { super(minX, minY, minZ, width, height, depth); }

    @Override public boolean isEmpty() { return getWidth() < 0 || getHeight() < 0; }
    @Override public boolean contains(Point2D p) { return p != null && contains(p.getX(), p.getY()); }
    @Override public boolean contains(double x, double y) { return contains(x, y, 0, 0); }
    @Override public boolean contains(Bounds b) { return b != null && !b.isEmpty() && contains(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()); }
    @Override public boolean contains(double x, double y, double w, double h) { return !isEmpty() && w >= 0 && h >= 0 && x >= getMinX() && y >= getMinY() && x + w <= getMaxX() && y + h <= getMaxY(); }
    @Override public boolean intersects(Bounds b) { return b != null && !b.isEmpty() && intersects(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()); }
    @Override public boolean intersects(double x, double y, double w, double h) { return !isEmpty() && w >= 0 && h >= 0 && x + w >= getMinX() && y + h >= getMinY() && x <= getMaxX() && y <= getMaxY(); }

    @Override public boolean equals(Object other) {
        return other instanceof BoundingBox b && b.getMinX() == getMinX() && b.getMinY() == getMinY() && b.getWidth() == getWidth() && b.getHeight() == getHeight();
    }
    @Override public int hashCode() { return ((Double.hashCode(getMinX()) * 31 + Double.hashCode(getMinY())) * 31 + Double.hashCode(getWidth())) * 31 + Double.hashCode(getHeight()); }
    @Override public String toString() { return "BoundingBox [minX:" + getMinX() + ", minY:" + getMinY() + ", minZ:0.0, width:" + getWidth() + ", height:" + getHeight() + ", depth:0.0, maxX:" + getMaxX() + ", maxY:" + getMaxY() + ", maxZ:0.0]"; }
}
