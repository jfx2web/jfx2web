package jfx2web;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import jfx2web.css.Palette;
import jfx2web.css.Rule;

/**
 * JavaFX's modena look, for the controls a page uses: {@code Theme.modena()} once, before or after the scene is shown.
 * {@code Theme.modena("#3a3f44")} draws everything from another base colour, as -fx-base does, and may be called again to
 * change it. A page that never calls it carries no theme and styles the controls with its own CSS; with it, the page's
 * own rules still win.
 */
public final class Theme {
    private static final Map<String, Supplier<Rule[]>> USED = new LinkedHashMap<>();
    private static Skin skin;

    private Theme() {}

    /** CSS a component cannot do without, theme or not, such as its animation: added once per name, before the page's own sheets, which win over it. */
    public static void always(String name, String css) { Js.sheetOnce(name, css); }

    static Palette palette() { return skin instanceof SheetSkin s ? s.palette : Palette.MODENA; }

    public static void modena() { use(Palette.MODENA); }
    public static void modena(String base) { use(Palette.of(base, "#0096c9", "#039ed3")); }

    public static void use(Palette palette) { use(() -> new SheetSkin(palette)); }

    /** Another theme instead of modena, by the address of its stylesheet, converted to web CSS by the build: what {@code Application.setUserAgentStylesheet} does. */
    public static void sheet(String address) { use(() -> new ThemeSkin(address)); }

    /** The one before goes first: both kinds put their sheets in the page as they are made. */
    private static void use(Supplier<Skin> next) {
        if (skin != null) skin.end();
        skin = next.get();
        for (var rules : USED.values()) skin.add(rules);
    }

    /**
     * The themed look of a component, named in its constructor: {@code Theme.needs("rating", RatingCss::rules)}. It is drawn only
     * in a page that uses a theme, once, and is in the bundle only when the component is. The name is unique in the page.
     */
    public static void needs(String module, Supplier<Rule[]> rules) {
        if (USED.putIfAbsent(module, rules) == null && skin != null) skin.add(rules);
    }
}
