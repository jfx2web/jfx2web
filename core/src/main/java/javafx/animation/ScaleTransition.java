package javafx.animation;

import javafx.scene.Node;

import javafx.util.Duration;

/** scaleX and scaleY. */
public final class ScaleTransition extends Transition {
    private double fromX = Double.NaN, toX = Double.NaN, byX, fromY = Double.NaN, toY = Double.NaN, byY;
    private double startX, endX, startY, endY;

    public ScaleTransition() { }
    public ScaleTransition(Duration duration) { setDuration(duration); }

    public ScaleTransition(Duration duration, Node node) {
        this(duration);
        setNode(node);
    }

    @Override
    protected void web_prepare(Node inherited) {
        super.web_prepare(inherited);
        startX = web_start(fromX, web_target.getScaleX());
        startY = web_start(fromY, web_target.getScaleY());
        endX = web_end(startX, toX, byX);
        endY = web_end(startY, toY, byY);
    }

    @Override
    protected void interpolate(double f) {
        web_target.setScaleX(startX + (endX - startX) * f);
        web_target.setScaleY(startY + (endY - startY) * f);
    }

    public double getFromX() { return fromX; }
    public void setFromX(double v) { fromX = v; }
    public double getToX() { return toX; }
    public void setToX(double v) { toX = v; }
    public double getByX() { return byX; }
    public void setByX(double v) { byX = v; }
    public double getFromY() { return fromY; }
    public void setFromY(double v) { fromY = v; }
    public double getToY() { return toY; }
    public void setToY(double v) { toY = v; }
    public double getByY() { return byY; }
    public void setByY(double v) { byY = v; }
}
