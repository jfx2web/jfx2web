package javafx.geometry;

/** Vertical place of a child in its cell. */
public enum VPos {
    TOP("flex-start"), CENTER("center"), BOTTOM("flex-end"), BASELINE("baseline");

    public final String web_css;

    VPos(String css) { this.web_css = css; }
}
