package jfx2web.css;

/** A paint at part of its strength: the browser's scroll bars know no opacity. */
record Faded(Paint paint, String share) implements Paint {
    @Override public String fx() { return paint.fx(); }
    @Override public String web(Palette p) { return "color-mix(in srgb, " + paint.web(p) + " calc(" + share + " * 100%), transparent)"; }
}
