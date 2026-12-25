package jfx2web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.teavm.jso.JSBody;
import org.teavm.jso.typedarrays.Int8Array;

/** A font file given to the page under the names that are written in it, as JavaFX does. */
public final class FontFiles {
    private FontFiles() {}

    /** The family; null when this is not a font. */
    public static String load(InputStream in) {
        byte[] b;
        try { b = in == null ? null : in.readAllBytes(); } catch (IOException unreadable) { return null; }
        if (b == null || b.length < 12) return null;
        String family = null, full = null, style = "";
        for (var i = 0; i < two(b, 4); i++) {
            var table = 12 + i * 16;
            if (table + 16 > b.length || b[table] != 'n' || b[table + 1] != 'a' || b[table + 2] != 'm' || b[table + 3] != 'e') continue;
            int at = four(b, table + 8), texts = at + two(b, at + 4);
            for (var n = 0; n < two(b, at + 2); n++) {
                int each = at + 6 + n * 12, platform = two(b, each), id = two(b, each + 6), from = texts + two(b, each + 10);
                if (id != 1 && id != 2 && id != 4 || from + two(b, each + 8) > b.length) continue;
                var text = new String(b, from, two(b, each + 8), platform == 1 ? StandardCharsets.ISO_8859_1 : StandardCharsets.UTF_16BE);
                if (id == 1 && family == null) family = text;
                if (id == 2 && style.isEmpty()) style = text;
                if (id == 4 && full == null) full = text;
            }
        }
        if (family == null) return null;
        var bytes = Int8Array.copyFromJavaArray(b);
        add(family, bytes, style.contains("Bold") ? "700" : "400", style.contains("Italic") ? "italic" : "normal");
        // a stylesheet may ask for the full name, "Clear Sans Bold"
        if (full != null && !full.equals(family)) add(full, bytes, "1 1000", "normal");
        return family;
    }

    private static int two(byte[] b, int at) { return (b[at] & 255) << 8 | b[at + 1] & 255; }
    private static int four(byte[] b, int at) { return two(b, at) << 16 | two(b, at + 2); }

    @JSBody(params = {"family", "bytes", "weight", "style"}, script = "var face = new FontFace(family, bytes, {weight: weight, style: style}); document.fonts.add(face); face.load();")
    private static native void add(String family, Int8Array bytes, String weight, String style);
}
