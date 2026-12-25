package javafx.scene.text;

import jfx2web.FontStyle;

/** A font: family, size in pixels, weight and posture. The default family is modena's, Segoe UI. */
public final class Font {
    static final String DEFAULT = "System";
    public final String web_family;
    public final double web_size;
    public final FontWeight web_weight;
    public final FontPosture web_posture;

    private Font(String family, double size, FontWeight weight, FontPosture posture) {
        this.web_family = family == null || family.isEmpty() ? DEFAULT : family;
        this.web_size = size < 0 ? 12 : size;
        this.web_weight = weight == null ? FontWeight.NORMAL : weight;
        this.web_posture = posture == null ? FontPosture.REGULAR : posture;
    }

    public Font(double size) { this(DEFAULT, size, null, null); }

    /** A full name as JavaFX takes it: "Arial Bold Italic" is the family Arial, bold and italic. */
    public Font(String name, double size) { this(family(name), size, weight(name), posture(name)); }

    private static String family(String name) {
        if (name == null) return null;
        var n = name;
        if (n.endsWith(" Italic")) n = n.substring(0, n.length() - 7);
        if (n.endsWith(" Bold")) n = n.substring(0, n.length() - 5);
        if (n.endsWith(" Regular")) n = n.substring(0, n.length() - 8);
        return n;
    }

    private static FontWeight weight(String name) { return name != null && (name.endsWith(" Bold") || name.endsWith(" Bold Italic")) ? FontWeight.BOLD : null; }
    private static FontPosture posture(String name) { return name != null && name.endsWith(" Italic") ? FontPosture.ITALIC : null; }

    public static Font font(double size) { return new Font(size); }
    public static Font font(String family) { return new Font(family, -1.0, null, null); }
    public static Font font(String family, double size) { return new Font(family, size, null, null); }
    public static Font font(String family, FontWeight weight, double size) { return new Font(family, size, weight, null); }
    public static Font font(String family, FontPosture posture, double size) { return new Font(family, size, null, posture); }
    public static Font font(String family, FontWeight weight, FontPosture posture, double size) { return new Font(family, size, weight, posture); }
    public static Font getDefault() { return new Font(12); }

    /** A font file of the app's, by its address or its bytes. The answer has the family that is written in the file; null when it is no font. */
    public static Font loadFont(String url, double size) { return loaded(jfx2web.FontFiles.load(jfx2web.Resources.stream(Font.class, url.contains(":") || url.startsWith("/") ? url : "/" + url)), size); }
    public static Font loadFont(java.io.InputStream in, double size) { return loaded(jfx2web.FontFiles.load(in), size); }
    private static Font loaded(String family, double size) { return family == null ? null : new Font(family, size, null, null); }

    public double getSize() { return web_size; }
    public String getFamily() { return web_family; }
    public String getStyle() {
        var bold = web_weight.web_weight >= 600;
        return web_posture == FontPosture.ITALIC ? bold ? "Bold Italic" : "Italic" : bold ? "Bold" : "Regular";
    }
    public String getName() {
        var style = getStyle();
        return style.equals("Regular") ? web_family : web_family + " " + style;
    }

    /** The CSS family list: JavaFX's logical names, else the family with the default font behind it. */
    private String families() {
        var system = "\"Segoe UI\", system-ui, sans-serif";
        return switch (web_family.toLowerCase()) {
            case "system" -> system;
            case "monospaced" -> "\"Courier New\", monospace";
            case "serif" -> "\"Times New Roman\", serif";
            case "sansserif" -> "Arial, sans-serif";
            default -> "\"" + web_family + "\", " + system;
        };
    }

    /** As the CSS shorthand, which the canvas takes too. */
    public String web_css() { return (web_posture == FontPosture.ITALIC ? "italic " : "") + web_weight.web_weight + " " + web_size + "px " + families(); }

    /** This font with the -fx-font declarations of a JavaFX style; null if the style has none. */
    public Font web_styled(String style) { return FontStyle.of(style, this); }

    @Override public boolean equals(Object o) { return o instanceof Font f && f.web_css().equals(web_css()); }
    @Override public int hashCode() { return web_css().hashCode(); }
}
