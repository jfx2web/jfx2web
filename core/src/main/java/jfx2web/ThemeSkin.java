package jfx2web;

import java.util.function.Supplier;
import jfx2web.css.Rule;
import jfx2web.css.Sheet;
import org.teavm.jso.JSBody;

/** A theme of its own instead of modena: its sheet, over only that part of our rules that places the elements. */
final class ThemeSkin implements Skin {
    ThemeSkin(String address) {
        Dom.sheet(Sheet.plain(), true);
        load(address);
    }

    @Override public void add(Supplier<Rule[]> rules) { Dom.sheet(Sheet.sheet(rules.get()).structure(), false); }

    /** In a layer above the structure and below the page's own sheets. The page is not seen before the theme is there. */
    @JSBody(params = {"address"}, script = "var s = document.createElement('style'), html = document.documentElement; html.style.opacity = '0'; s.id = 'fx-theme'; "
        + "s.onload = s.onerror = function () { html.style.opacity = ''; }; "
        + "s.textContent = '@layer luvsfx, fx-theme; @import url(' + JSON.stringify(address) + ') layer(fx-theme);'; document.head.insertBefore(s, document.head.firstChild);")
    private static native void load(String address);

    @Override public void end() { remove(); }

    @JSBody(script = "var old = document.getElementById('fx-theme'); if (old) old.remove();")
    private static native void remove();
}
