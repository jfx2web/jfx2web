package javafx.scene.layout;

/** How a border's line is drawn: the four that the web has too. */
public final class BorderStrokeStyle {
    public static final BorderStrokeStyle NONE = new BorderStrokeStyle("none"), DOTTED = new BorderStrokeStyle("dotted"), DASHED = new BorderStrokeStyle("dashed"), SOLID = new BorderStrokeStyle("solid");
    final String css;

    private BorderStrokeStyle(String css) { this.css = css; }
}
