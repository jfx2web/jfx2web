package javafx.scene.layout;

import java.util.List;
import javafx.scene.paint.Paint;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The lines around a region. The web's box has one border: of several strokes the last, the uppermost, is drawn, in one colour per side. */
public final class Border {
    public static final Border EMPTY = new Border();
    private final List<BorderStroke> strokes;

    public Border(BorderStroke... strokes) { this(List.of(strokes)); }
    public Border(List<BorderStroke> strokes) { this.strokes = List.copyOf(strokes); }
    public static Border stroke(Paint stroke) { return new Border(new BorderStroke(stroke, BorderStrokeStyle.SOLID, null, null)); }

    public final List<BorderStroke> getStrokes() { return strokes; }
    public final boolean isEmpty() { return strokes.isEmpty(); }

    void web_paint(JSObject el) {
        if (strokes.isEmpty()) { paint(el, "none", "", "", ""); return; }
        var s = strokes.get(strokes.size() - 1);
        StringBuilder style = new StringBuilder(), colour = new StringBuilder();
        for (var i = 0; i < 4; i++) {
            style.append(s.styles[i].css).append(' ');
            colour.append(s.paints[i].web_css()).append(' ');
        }
        paint(el, style.toString(), colour.toString(), s.widths.top + "px " + s.widths.right + "px " + s.widths.bottom + "px " + s.widths.left + "px", s.radii.web_css());
    }

    @JSBody(params = {"el", "style", "colour", "widths", "radius"}, script = "var s = el.style; s.borderStyle = style; s.borderColor = colour; s.borderWidth = widths; if (radius) s.borderRadius = radius;")
    private static native void paint(JSObject el, String style, String colour, String widths, String radius);

    @JSBody(params = "el", script = "['borderStyle', 'borderColor', 'borderWidth', 'borderRadius'].forEach(function (n) { el.style[n] = ''; });")
    static native void web_clear(JSObject el);
}
