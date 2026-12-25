package javafx.scene.layout;

import java.util.List;
import javafx.scene.paint.Paint;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** What a region is painted with: fills, the first at the bottom. All have the round corners of the first, since the web's box has one set of them. */
public final class Background {
    public static final Background EMPTY = new Background();
    private final List<BackgroundFill> fills;

    public Background(BackgroundFill... fills) { this(List.of(fills)); }
    public Background(List<BackgroundFill> fills) { this.fills = List.copyOf(fills); }
    public static Background fill(Paint fill) { return new Background(new BackgroundFill(fill, null, null)); }

    public final List<BackgroundFill> getFills() { return fills; }
    public final boolean isEmpty() { return fills.isEmpty(); }

    void web_paint(JSObject el) {
        StringBuilder image = new StringBuilder(), at = new StringBuilder(), size = new StringBuilder();
        for (var i = fills.size() - 1; i >= 0; i--) {
            var f = fills.get(i);
            var css = f.fill.web_css();
            add(image, css.contains("gradient") ? css : "linear-gradient(" + css + "," + css + ")");
            add(at, f.insets.getLeft() + "px " + f.insets.getTop() + "px");
            add(size, "calc(100% - " + (f.insets.getLeft() + f.insets.getRight()) + "px) calc(100% - " + (f.insets.getTop() + f.insets.getBottom()) + "px)");
        }
        paint(el, fills.isEmpty() ? "none" : image.toString(), at.toString(), size.toString(), fills.isEmpty() ? null : fills.get(0).radii.web_css());
    }

    private static void add(StringBuilder to, String one) { to.append(to.isEmpty() ? "" : ", ").append(one); }

    /** Also takes away what a theme paints outside its layers. */
    @JSBody(params = {"el", "image", "at", "size", "radius"}, script = "var s = el.style; s.background = 'none'; s.boxShadow = 'none'; s.backgroundImage = image; s.backgroundPosition = at; s.backgroundSize = size; "
        + "s.backgroundRepeat = 'no-repeat'; s.backgroundOrigin = 'border-box'; s.backgroundClip = 'border-box'; if (radius) s.borderRadius = radius;")
    private static native void paint(JSObject el, String image, String at, String size, String radius);

    @JSBody(params = "el", script = "['background', 'boxShadow', 'borderRadius'].forEach(function (n) { el.style[n] = ''; });")
    static native void web_clear(JSObject el);
}
