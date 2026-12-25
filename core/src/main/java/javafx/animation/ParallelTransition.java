package javafx.animation;

import javafx.scene.Node;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Its animations at the same time. */
public class ParallelTransition extends Transition {
    final ObservableList<Animation> children = FXCollections.observableArrayList();

    public ParallelTransition(Animation... animations) { children.addAll(animations); }

    public ParallelTransition(Node node, Animation... animations) {
        this(animations);
        setNode(node);
    }

    public final ObservableList<Animation> getChildren() { return children; }

    @Override
    double web_cycle() {
        var longest = 0.0;
        for (var child : children) longest = Math.max(longest, child.web_length());
        return longest;
    }

    @Override protected void interpolate(double fraction) { }

    @Override
    void web_reset() {
        super.web_reset();
        children.forEach(Animation::web_reset);
    }

    @Override
    void web_frame(double from, double to) {
        for (var child : children) web_part(child, 0, from, to);
    }

    /** Gives a child its share of a step, if the step touches the child's time, which begins at {@code offset}. */
    final void web_part(Animation child, double offset, double from, double to) {
        var length = child.web_length();
        var a = from - offset;
        var b = to - offset;
        var touches = b >= a ? b > 0 && a < length || length == 0 && a <= 0 && b >= 0 : a > 0 && b < length;
        if (!touches) return;
        child.web_enter(web_target);
        child.web_step(Math.max(0, Math.min(length, a)), Math.max(0, Math.min(length, b)));
    }
}
