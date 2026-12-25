package javafx.scene.layout;

/** What the constraints of a grid's columns and rows share. */
public abstract class ConstraintsBase {
    /** As a minimum or maximum: the preferred size. */
    public static final double CONSTRAIN_TO_PREF = Double.NEGATIVE_INFINITY;
    Runnable changed = () -> {};

    ConstraintsBase() {}
}
