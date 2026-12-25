package javafx.scene.text;

public enum TextAlignment {
    LEFT("left", "start"), CENTER("center", "middle"), RIGHT("right", "end"), JUSTIFY("justify", "start");

    /** The CSS text-align, and the svg text-anchor. */
    public final String web_css, web_anchor;

    TextAlignment(String css, String anchor) {
        this.web_css = css;
        this.web_anchor = anchor;
    }
}
