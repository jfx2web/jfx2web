package javafx.geometry;

/** Horizontal place of a child in its cell. */
public enum HPos {
    LEFT("flex-start"), CENTER("center"), RIGHT("flex-end");

    public final String web_css;

    HPos(String css) { this.web_css = css; }
}
