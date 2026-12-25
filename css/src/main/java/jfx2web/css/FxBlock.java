package jfx2web.css;

import static jfx2web.css.FxValues.*;

import java.util.Map;

/** What declarations of one block mean only together: read before each is translated by itself. */
final class FxBlock {
    private FxBlock() {}

    static void settle(Map<String, String> block, String selector) {
        // JavaFX binds the font of a control's text to the control: a sheet does not change it there
        if (selector != null && (selector.endsWith("> .text") || selector.endsWith("> .percentage"))) block.keySet().removeIf(name -> name.startsWith("-fx-font"));
        // a control's text and a cell's: JavaFX has the baseline in the middle, and the side is that of the text
        var place = block.get("-fx-alignment");
        if (place != null && selector != null && (selector.endsWith(".label") || selector.endsWith("cell") || selector.endsWith(".text-field"))) {
            place = place.toUpperCase().replace("BASELINE", "CENTER");
            block.put("-fx-alignment", place.equals("CENTER_CENTER") ? "CENTER" : place);
            block.put("text-align", place.endsWith("LEFT") ? "left" : place.endsWith("RIGHT") ? "right" : "center");
        }
        rounded(block, selector);
        if (selector != null && selector.endsWith(".picker-color-rect") && block.containsKey("-fx-stroke"))
            block.put("box-shadow", "inset 0 0 0 1px " + paint(block.remove("-fx-stroke")).web(Palette.MODENA));
        // drawn as text on the web
        if (selector != null && (selector.endsWith(".percentage") || selector.endsWith("> .text")) && block.containsKey("-fx-fill"))
            block.put("-fx-text-fill", block.remove("-fx-fill"));
        // the busy ring: every dot is drawn in the box of the whole ring, 52 across, so that it falls into its place
        if (selector != null && selector.contains(".progress-indicator") && selector.contains(".segment") && block.containsKey("-fx-shape"))
            block.put("mask-image", Svg.url(block.remove("-fx-shape").replace("\"", "").strip(), -0.036, 0.5, 52, 52, null));
        // a shape in its own size takes no room in JavaFX, where the region has no padding
        if ("false".equals(block.get("-fx-scale-shape")) && !block.containsKey("-fx-padding") && selector != null && selector.indexOf(':') < 0)
            block.put("margin", "calc(var(--fx-shape-height) / -2) calc(var(--fx-shape-width) / -2)");
        images(block);
        borderImage(block);
    }

    /**
     * A region without children whose visible layer begins inside it, under a transparent one: a slider's track, a page's dot. A layer
     * inside the element has square corners on the web, so the element itself is cut to it.
     */
    private static void rounded(Map<String, String> block, String selector) {
        if (selector == null || !selector.endsWith(".bullet-button") && !(selector.contains(".slider") && (selector.endsWith(".track") || selector.endsWith(".progress")))) return;
        var radius = block.get("-fx-background-radius");
        if (radius != null) for (var each : split(radius, ',')) if (!each.equals("0")) { block.put("--fx-clip-radius", lengths(each)); break; }
        var insets = block.get("-fx-background-insets");
        if (insets == null) return;
        var layers = split(insets, ',');
        if (layers.size() > 1 && layers.get(0).equals("0")) block.put("clip-path", "inset(" + lengths(layers.get(1)) + " round var(--fx-clip-radius, 0px))");
    }

    /** An image keeps its size unless one is given, and a plain colour lies under it. */
    private static void images(Map<String, String> block) {
        var image = block.get("-fx-background-image");
        if (image == null || image.equalsIgnoreCase("null")) return;
        block.putIfAbsent("-fx-background-size", "auto");
        var colours = block.get("-fx-background-color");
        if (colours == null || split(colours, ',').size() > 1 || colours.contains("gradient") || colours.equalsIgnoreCase("null")) return;
        block.remove("-fx-background-color");
        block.put("background-color", paint(colours).web(Palette.MODENA));
    }

    /** JavaFX takes a negative padding back from the room of a border image; CSS has no negative padding, so its border gets narrower. */
    private static void borderImage(Map<String, String> block) {
        String width = block.get("-fx-border-image-width"), padding = block.get("-fx-padding");
        if (width == null || padding == null || !padding.contains("-")) return;
        Box image = box(width), inner = box(padding);
        block.put("-fx-padding", px(Math.max(0, inner.top()), Math.max(0, inner.right()), Math.max(0, inner.bottom()), Math.max(0, inner.left())));
        block.put("border-width", px(image.top() + Math.min(0, inner.top()), image.right() + Math.min(0, inner.right()),
            image.bottom() + Math.min(0, inner.bottom()), image.left() + Math.min(0, inner.left())));
    }

    private static String px(double top, double right, double bottom, double left) {
        return Num.px(top) + " " + Num.px(right) + " " + Num.px(bottom) + " " + Num.px(left);
    }
}
