package jfx2web.css;

import static jfx2web.css.Fx.only_web;

import java.util.List;

/** The declarations that draw pictures and shadows. */
final class FxImages {
    private FxImages() {}

    static Decl images(String value) { return only_web("background-image", FxDecls.upended(value)); }

    /** A region's graphic is the image before its text. */
    static void graphic(String value, List<Decl> out) { out.add(new Before(value)); }

    record Before(String image) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-graphic", image); }
        @Override public void web(Out out, Palette p) { out.part("::before", "content", image); }
    }

    /** -fx-shape: stretched over the region, or with -fx-scale-shape: false in its own size in the middle. */
    static void shape(String value, List<Decl> out) {
        var path = value.replace("\"", "").strip();
        var bounds = PathBounds.of(path);
        double width = bounds[2] - bounds[0], height = bounds[3] - bounds[1];
        out.add(Fx.shape(path, bounds[0], bounds[1], width, height));
        out.add(only_web("--fx-shape-width", Num.px(width)));
        out.add(only_web("--fx-shape-height", Num.px(height)));
        out.add(only_web("mask-size", "var(--fx-shape-scale, 100% 100%)"));
    }

    /** dropshadow(blur-type, colour, radius, spread, x, y) and innershadow(...), the two effects stylesheets use. */
    static void effect(String value, List<Decl> out) {
        var lower = value.strip().toLowerCase();
        if (lower.equals("null") || lower.equals("none")) { out.add(only_web("filter", "none")); return; }
        var a = FxValues.arguments(value);
        var colour = FxValues.paint(a.get(1)).web(Palette.MODENA);
        var radius = FxValues.number(a.get(2));
        var shadow = Num.px(FxValues.number(a.get(4))) + " " + Num.px(FxValues.number(a.get(5))) + " " + Num.px(radius) + " ";
        if (lower.startsWith("dropshadow")) out.add(only_web("filter", "drop-shadow(" + shadow + colour + ")"));
        else if (lower.startsWith("innershadow")) out.add(only_web("box-shadow", "inset " + shadow + colour));
        else throw new IllegalArgumentException("an effect is dropshadow or innershadow: " + value);
    }
}
