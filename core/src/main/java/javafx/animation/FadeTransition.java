package javafx.animation;

import javafx.scene.Node;

import javafx.util.Duration;

/** Opacity from one value to another. */
public final class FadeTransition extends Transition {
    private double fromValue = Double.NaN, toValue = Double.NaN, byValue;
    private double start, end;

    public FadeTransition() { }
    public FadeTransition(Duration duration) { setDuration(duration); }

    public FadeTransition(Duration duration, Node node) {
        this(duration);
        setNode(node);
    }

    @Override
    protected void web_prepare(Node inherited) {
        super.web_prepare(inherited);
        start = web_start(fromValue, web_target.getOpacity());
        end = web_end(start, toValue, byValue);
    }

    @Override protected void interpolate(double f) { web_target.setOpacity(Math.max(0, Math.min(1, start + (end - start) * f))); }

    public double getFromValue() { return fromValue; }
    public void setFromValue(double v) { fromValue = v; }
    public double getToValue() { return toValue; }
    public void setToValue(double v) { toValue = v; }
    public double getByValue() { return byValue; }
    public void setByValue(double v) { byValue = v; }
}
