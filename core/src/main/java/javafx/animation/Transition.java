package javafx.animation;

import javafx.scene.Node;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;

/** An animation given by the fraction done, eased by its interpolator (EASE_BOTH, as in JavaFX). */
public abstract class Transition extends Animation {
    final ObjectProperty<Duration> duration = new SimpleObjectProperty<>(this, "duration", Duration.millis(400));
    final ObjectProperty<Interpolator> interpolator = new SimpleObjectProperty<>(this, "interpolator", Interpolator.EASE_BOTH);
    final ObjectProperty<Node> node = new SimpleObjectProperty<>(this, "node");
    /** The node this run moves: its own, or the one of the transition it is part of. */
    protected Node web_target;

    protected abstract void interpolate(double fraction);

    @Override double web_cycle() { return duration.get().toMillis(); }

    @Override protected void web_prepare(Node inherited) { web_target = node.get() != null ? node.get() : inherited; }

    @Override
    void web_frame(double from, double to) {
        var d = web_cycle();
        interpolate(interpolator.get().curve(d <= 0 ? 1 : to / d));
    }

    static double web_start(double from, double current) { return Double.isNaN(from) ? current : from; }

    static double web_end(double start, double to, double by) { return Double.isNaN(to) ? start + by : to; }

    public final ObjectProperty<Duration> durationProperty() { return duration; }
    public final Duration getDuration() { return duration.get(); }
    public final void setDuration(Duration v) { duration.set(v); }
    public final ObjectProperty<Interpolator> interpolatorProperty() { return interpolator; }
    public final Interpolator getInterpolator() { return interpolator.get(); }
    public final void setInterpolator(Interpolator v) { interpolator.set(v); }
    public final ObjectProperty<Node> nodeProperty() { return node; }
    public final Node getNode() { return node.get(); }
    public final void setNode(Node v) { node.set(v); }
}
